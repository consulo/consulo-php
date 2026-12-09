package consulo.php.impl.lang.psi.impl;

import com.jetbrains.php.lang.documentation.phpdoc.psi.PhpDocComment;
import com.jetbrains.php.lang.psi.elements.*;
import com.jetbrains.php.lang.psi.resolve.types.PhpType;
import consulo.annotation.access.RequiredReadAction;
import consulo.annotation.access.RequiredWriteAction;
import consulo.document.util.TextRange;
import consulo.language.ast.ASTNode;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiElementResolveResult;
import consulo.language.psi.PsiReference;
import consulo.language.psi.ResolveResult;
import consulo.language.psi.resolve.PsiScopeProcessor;
import consulo.language.psi.resolve.ResolveCache;
import consulo.language.psi.resolve.ResolveState;
import consulo.language.psi.util.PsiTreeUtil;
import consulo.language.util.IncorrectOperationException;
import consulo.php.impl.lang.psi.PhpAssignmentExpression;
import consulo.php.impl.lang.psi.PhpGlobal;
import consulo.php.impl.lang.psi.PhpPsiElementFactory;
import consulo.php.impl.lang.psi.PhpSelfAssignmentExpression;
import consulo.php.impl.lang.psi.impl.light.PhpLightConstant;
import consulo.php.impl.lang.psi.resolve.PhpResolveProcessor;
import consulo.php.impl.lang.psi.resolve.PhpResolveResult;
import consulo.php.impl.lang.psi.resolve.PhpVariantsProcessor;
import consulo.php.impl.lang.psi.resolve.ResolveUtil;
import consulo.php.impl.lang.psi.resolve.types.PhpTypeInference;
import consulo.php.impl.lang.psi.visitors.PhpElementVisitor;
import consulo.php.lang.lexer.PhpTokenTypes;
import consulo.util.collection.ArrayUtil;
import consulo.util.lang.StringUtil;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Predicate;

/**
 * @author jay
 * @since 2008-04-03
 */
public class PhpVariableReferenceImpl extends PhpNamedElementImpl implements Variable, PhpReferenceWithCompletion {
    private static class OurResolver implements ResolveCache.PolyVariantResolver<PhpVariableReferenceImpl> {
        private static final OurResolver INSTANCE = new OurResolver();

        @Nonnull
        @Override
        @RequiredReadAction
        public ResolveResult[] resolve(@Nonnull PhpVariableReferenceImpl reference, boolean b) {
            if (Variable.SUPERGLOBALS.contains(reference.getNameCS())) {
                return new ResolveResult[]{new PhpResolveResult(new PhpLightConstant(
                    reference.getProject(),
                    reference.getName(),
                    PhpType.STRING
                ))};
            }

            String name = reference.getName();
            if (Variable.$THIS.equals(name)) {
                PhpClass phpClass = PsiTreeUtil.getParentOfType(reference, PhpClass.class);
                if (phpClass != null) {
                    return new ResolveResult[]{new PsiElementResolveResult(phpClass, true)};
                }
                return ResolveResult.EMPTY_ARRAY;
            }

            PhpResolveProcessor processor = new PhpResolveProcessor(
                reference,
                name,
                PhpResolveProcessor.ElementKind.PARAMETER,
                PhpResolveProcessor.ElementKind.VARIABLE
            );
            ResolveUtil.treeWalkUp(reference, processor);
            Collection<PsiElement> declarations = processor.getResult();

            List<ResolveResult> result = new ArrayList<>(declarations.size());
            for (final PsiElement element : declarations) {
                // the reference itself is its declaration only when there is no other
                if (declarations.size() > 1 && element == reference) {
                    continue;
                }
                result.add(new PsiElementResolveResult(element, true));
            }

            return result.toArray(new ResolveResult[result.size()]);
        }
    }

    public PhpVariableReferenceImpl(ASTNode node) {
        super(node);
    }

    @Nullable
    @Override
    public ASTNode getNameNode() {
        return null;
    }

    @Override
    public void processDocs(Predicate<PhpDocComment> processor) {
    }

    @Nonnull
    @Override
    public String getNamespaceName() {
        return "";
    }

    @Override
    public boolean isDeprecated() {
        return false;
    }

    @Override
    public boolean isInternal() {
        return false;
    }

    @Override
    @RequiredReadAction
    public PsiElement getNameIdentifier() {
        return findChildByType(PhpTokenTypes.VARIABLE);
    }

    /**
     * Name without the {@code $}, like PhpStorm: {@code $foo} is {@code foo}
     */
    @Override
    @RequiredReadAction
    public String getName() {
        PsiElement nameIdentifier = getNameIdentifier();
        return nameIdentifier == null ? null : StringUtil.trimStart(nameIdentifier.getText(), "$");
    }

    @Override
    @RequiredWriteAction
    public PsiElement setName(@Nonnull String name) throws IncorrectOperationException {
        PsiElement nameIdentifier = getNameIdentifier();
        //noinspection ConstantConditions
        if (canReadName() && !getName().equals(name)) {
            final Variable variable = PhpPsiElementFactory.createVariable(getProject(), name);
            nameIdentifier.replace(variable.getNameIdentifier());
        }
        return this;
    }

    @Override
    public void accept(@Nonnull PhpElementVisitor visitor) {
        visitor.visitVariableReference(this);
    }

    @Override
    @RequiredReadAction
    public boolean processDeclarations(
        @Nonnull PsiScopeProcessor processor,
        @Nonnull ResolveState resolveState,
        PsiElement psiElement,
        @Nonnull PsiElement psiElement1
    ) {
        if (!isDeclaration()) {
            return true;
        }

        return super.processDeclarations(processor, resolveState, psiElement, psiElement1);
    }

    @Override
    @RequiredReadAction
    public boolean isDeclaration() {
        // an element written to declares the array: $var['a']['b'] = ...
        PsiElement target = this;
        while (target.getParent() instanceof ArrayAccessExpression arrayAccess && arrayAccess.getValue() == target) {
            target = arrayAccess;
        }
        if (target.getParent() instanceof PhpAssignmentExpression assignment && !(target.getParent() instanceof PhpSelfAssignmentExpression)) {
            return assignment.getVariable() == target;
        }
        if (getParent() instanceof PhpForeachStatement foreach) {
            return foreach.getKey() == this || foreach.getValue() == this;
        }
        if (getParent() instanceof Catch ctch) {
            return ctch.getException() == this;
        }
        if (getParent() instanceof PhpGlobal global) {
            return ArrayUtil.find(global.getVariables(), this) > -1;
        }
        return false;
    }

    /**
     * This method determines if variable is actually variable variable ($$a for instance),
     * or just plain $a variable
     *
     * @return true if variable's name is set and readable, false otherwise
     */
    @Override
    @RequiredReadAction
    public boolean canReadName() {
        return getNode().getChildren(null).length == 1 && getNode().getFirstChildNode().getElementType() == PhpTokenTypes.VARIABLE;
    }

    @Override
    @RequiredReadAction
    public PsiReference getReference() {
        if (canReadName()) {
            return this;
        }
        return null;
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
        return new TextRange(0, getTextLength());
    }

    @Override
    @Nullable
    @RequiredReadAction
    public PsiElement resolve() {
        // the first declaration of the variable in its scope, a declaration without an earlier one is its own
        PsiElement first = isDeclaration() ? this : null;
        for (ResolveResult result : multiResolve(false)) {
            PsiElement element = result.getElement();
            if (element != null && (first == null || element.getTextOffset() < first.getTextOffset())) {
                first = element;
            }
        }
        return first;
    }

    @Override
    @Nonnull
    @RequiredReadAction
    public ResolveResult[] multiResolve(boolean incompleteCode) {
        return ResolveCache.getInstance(getProject()).resolveWithCaching(this, OurResolver.INSTANCE, true, incompleteCode);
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
    public PhpType getInferredType() {
        PhpType type = getType();
        if (type != PhpType.EMPTY) {
            return type;
        }

        if (isDeclaration()
            && getParent() instanceof PhpAssignmentExpression assignment
            && assignment.getVariable() == this
            && assignment.getValue() instanceof PhpTypedElement typedElem) {
            return typedElem.getType();
        }
        return PhpType.EMPTY;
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
    @RequiredReadAction
    public void processForCompletion(@RequiredReadAction Predicate<PhpNamedElement> processor) {
        PhpVariantsProcessor variantsProcessor = new PhpVariantsProcessor(this);
        ResolveUtil.treeWalkUp(this, variantsProcessor);
        for (PhpNamedElement element : variantsProcessor.getVariants()) {
            processor.test(element);
        }
    }

    @Nonnull
    @Override
    @RequiredReadAction
    public String getCanonicalText() {
        return getName();
    }

    @Override
    @RequiredWriteAction
    public PsiElement handleElementRename(String s) throws IncorrectOperationException {
        return setName(s);
    }

    @Override
    @RequiredWriteAction
    public PsiElement bindToElement(@Nonnull PsiElement psiElement) throws IncorrectOperationException {
        return null;
    }

    @Override
    @RequiredReadAction
    public boolean isReferenceTo(PsiElement psiElement) {
        return getManager().areElementsEquivalent(resolve(), psiElement);
    }

    @Nonnull
    @Override
    @RequiredReadAction
    public String getSignature() {
        return PhpTypeInference.getSignature(this);
    }
}
