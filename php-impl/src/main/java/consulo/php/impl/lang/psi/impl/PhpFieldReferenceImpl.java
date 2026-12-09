package consulo.php.impl.lang.psi.impl;

import com.jetbrains.php.PhpClassHierarchyUtils;
import com.jetbrains.php.lang.psi.elements.*;
import com.jetbrains.php.lang.psi.resolve.types.PhpType;
import consulo.annotation.access.RequiredReadAction;
import consulo.annotation.access.RequiredWriteAction;
import consulo.application.util.function.CommonProcessors;
import consulo.document.util.TextRange;
import consulo.language.ast.ASTNode;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiElementResolveResult;
import consulo.language.psi.PsiReference;
import consulo.language.psi.ResolveResult;
import consulo.language.util.IncorrectOperationException;
import consulo.php.impl.lang.psi.PhpClassLookup;
import consulo.php.impl.lang.psi.PhpPsiElementFactory;
import consulo.php.impl.lang.psi.resolve.types.PhpTypeInference;
import consulo.php.impl.lang.psi.visitors.PhpElementVisitor;
import consulo.php.lang.lexer.PhpTokenTypes;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

import java.util.Collection;
import java.util.function.Predicate;

/**
 * @author jay
 * @since 2008-05-15
 */
public class PhpFieldReferenceImpl extends PhpTypedElementImpl implements FieldReference, PhpReferenceWithCompletion {
    public PhpFieldReferenceImpl(ASTNode node) {
        super(node);
    }

    @Override
    public void accept(@Nonnull PhpElementVisitor visitor) {
        visitor.visitFieldReference(this);
    }

    @Override
    @RequiredReadAction
    public PsiElement getNameIdentifier() {
        if (PhpMemberReferences.staticClassReference(this) != null) {
            return findChildByType(PhpTokenTypes.VARIABLE);
        }
        if (getObjectReference() != null) {
            return findChildByType(PhpTokenTypes.IDENTIFIER);
        }
        return null;
    }

    @Override
    @RequiredReadAction
    public boolean canReadName() {
        return getNameIdentifier() != null;
    }

    @Override
    @RequiredReadAction
    public String getFieldName() {
        if (canReadName()) {
            String name = getNameIdentifier().getText();
            if (PhpMemberReferences.staticClassReference(this) != null) {
                name = name.substring(1);
            }
            return name;
        }
        return null;
    }

    @Nonnull
    @Override
    @RequiredReadAction
    public PhpType getType() {
        return PhpTypeInference.getType(this);
    }

    @Nonnull
    @Override
    @RequiredReadAction
    public PhpType getDeclaredType() {
        if (resolve() instanceof PhpTypedElement typedElem) {
            return typedElem.getDeclaredType();
        }
        return PhpType.EMPTY;
    }


    @Override
    public PsiElement getObjectReference() {
        PsiElement object = getFirstPsiChild();
        if (object instanceof FieldReference || object instanceof Variable || object instanceof MethodReference) {
            return object;
        }
        return null;
    }

    @Override
    @Nullable
    public PsiReference getReference() {
        return this;
    }

    @Override
    @RequiredReadAction
    public PsiElement getElement() {
        return this;
    }

    @Nonnull
    @Override
    @RequiredReadAction
    public TextRange getRangeInElement() {
        if (canReadName()) {
            PsiElement nameNode = getNameIdentifier();
            int startOffset = nameNode.getStartOffsetInParent();
            return new TextRange(startOffset, startOffset + nameNode.getTextLength());
        }
        return TextRange.EMPTY_RANGE;
    }

    @Override
    @Nullable
    @RequiredReadAction
    public PsiElement resolve() {
        CommonProcessors.FindFirstProcessor<PhpNamedElement> processor = new CommonProcessors.FindFirstProcessor<>();
        processElements(processor, getFieldName());
        return processor.getFoundValue();
    }

    @Override
    @RequiredReadAction
    public void processForCompletion(@RequiredReadAction @Nonnull Predicate<PhpNamedElement> elementProcessor) {
        processElements(elementProcessor, null);
    }

    @RequiredReadAction
    private boolean processElements(Predicate<PhpNamedElement> processor, @Nullable String fieldName) {
        Collection<PhpClass> classes = PhpClassLookup.findQualifierClasses(this);
        if (classes != null) {
            for (PhpClass targetClass : classes) {
                if (fieldName != null) {
                    Field field = targetClass.findFieldByName(fieldName, true);
                    if (field != null && !processor.test(field)) {
                        return false;
                    }
                }
                else {
                    PhpClassHierarchyUtils.processFields(
                        targetClass,
                        targetClass,
                        (field, subClass, baseClass) -> processor.test(field),
                        false
                    );

                    for (Method method : targetClass.getMethods()) {
                        if (!processor.test(method)) {
                            return false;
                        }
                    }
                }
            }
        }

        return true;
    }

    /**
     * Returns the name of the reference target element which does not depend on import statements
     * and other context (for example, the full-qualified name of the class if the reference targets
     * a Java class).
     *
     * @return the canonical text of the reference.
     */
    @Nonnull
    @Override
    @RequiredReadAction
    public String getCanonicalText() {
        // the field name, without the $ of a static field
        String name = getName();
        return name == null ? "" : name;
    }

    @Override
    @RequiredWriteAction
    public PsiElement handleElementRename(String name) throws IncorrectOperationException {
        PsiElement nameIdentifier = getNameIdentifier();
        //noinspection ConstantConditions
        if (nameIdentifier != null && !getFieldName().equals(name)) {
            final ConstantReference constantReference = PhpPsiElementFactory.createConstantReference(getProject(), name);
            nameIdentifier.replace(constantReference.getNameIdentifier());
        }
        return this;
    }

    /**
     * Changes the reference so that it starts to point to the specified element. This is called,
     * for example, by the "Create Class from New" quickfix, to bind the (invalid) reference on
     * which the quickfix was called to the newly created class.
     *
     * @param element the element which should become the target of the reference.
     * @return the new underlying element of the reference.
     * @throws IncorrectOperationException if the rebind cannot be handled for some reason.
     */
    @Override
    @RequiredWriteAction
    public PsiElement bindToElement(@Nonnull PsiElement element) throws IncorrectOperationException {
        return null;
    }

    /**
     * Checks if the reference targets the specified element.
     *
     * @param element the element to check target for.
     * @return true if the reference targets that element, false otherwise.
     */
    @RequiredReadAction
    @Override
    public boolean isReferenceTo(PsiElement element) {
        return getManager().areElementsEquivalent(resolve(), element);
    }

    @Nonnull
    @Override
    @RequiredReadAction
    public String getSignature() {
        return PhpTypeInference.getSignature(this);
    }

    @Nullable
    @Override
    @RequiredReadAction
    public PhpExpression getClassReference() {
        return PhpMemberReferences.qualifier(this);
    }

    @Override
    @RequiredReadAction
    public PhpModifier.State getReferenceType() {
        return PhpMemberReferences.referenceType(this);
    }

    @Nullable
    @Override
    @RequiredReadAction
    public String getName() {
        return getFieldName();
    }

    @Nullable
    @Override
    @RequiredReadAction
    public ASTNode getNameNode() {
        PsiElement nameIdentifier = getNameIdentifier();
        return nameIdentifier == null ? null : nameIdentifier.getNode();
    }

    @Nonnull
    @Override
    @RequiredReadAction
    public ResolveResult[] multiResolve(boolean incompleteCode) {
        PsiElement resolved = resolve();
        return resolved == null ? ResolveResult.EMPTY_ARRAY : new ResolveResult[]{new PsiElementResolveResult(resolved)};
    }
}
