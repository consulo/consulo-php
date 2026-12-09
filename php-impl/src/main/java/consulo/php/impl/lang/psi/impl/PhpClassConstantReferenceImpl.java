package consulo.php.impl.lang.psi.impl;

import consulo.language.psi.PsiElement;
import com.jetbrains.php.lang.psi.elements.PhpModifier;
import com.jetbrains.php.lang.psi.elements.PhpExpression;
import consulo.php.impl.lang.psi.resolve.types.PhpTypeInference;
import consulo.application.util.function.CommonProcessors;
import consulo.language.ast.ASTNode;
import consulo.language.ast.TokenSet;
import consulo.language.psi.*;
import consulo.util.collection.ContainerUtil;
import consulo.document.util.TextRange;
import consulo.language.psi.resolve.ResolveCache;
import consulo.language.psi.util.PsiTreeUtil;
import consulo.language.util.IncorrectOperationException;
import com.jetbrains.php.lang.psi.elements.*;
import com.jetbrains.php.lang.psi.resolve.types.PhpType;
import consulo.annotation.access.RequiredReadAction;
import consulo.annotation.access.RequiredWriteAction;
import consulo.php.impl.completion.PhpVariantsUtil;
import consulo.php.impl.completion.UsageContext;
import consulo.php.lang.lexer.PhpTokenTypes;
import consulo.php.impl.lang.psi.visitors.PhpElementVisitor;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * @author jay
 * @since 2008-06-18
 */
public class PhpClassConstantReferenceImpl extends PhpElementImpl implements ClassConstantReference {
    private static final class OurResolver implements ResolveCache.PolyVariantResolver<PhpClassConstantReferenceImpl> {
        private static final OurResolver INSTANCE = new OurResolver();

        @Nonnull
        @Override
        @RequiredReadAction
        public ResolveResult[] resolve(@Nonnull PhpClassConstantReferenceImpl constantReference, boolean incompleteCode) {
            List<ResolveResult> results = new ArrayList<>();
            constantReference.process(element -> {
                results.add(new PsiElementResolveResult(element, true));
                return true;
            }, constantReference.getName());
            return ContainerUtil.toArray(results, ResolveResult.ARRAY_FACTORY);
        }
    }

    private static final TokenSet ourNameTokens = TokenSet.create(PhpTokenTypes.IDENTIFIER, PhpTokenTypes.kwCLASS);

    public PhpClassConstantReferenceImpl(ASTNode node) {
        super(node);
    }

    @Override
    public void accept(@Nonnull PhpElementVisitor visitor) {
        visitor.visitClassConstantReference(this);
    }

    @Override
    @RequiredReadAction
    @Nullable
    public PsiElement getNameIdentifier() {
        return findChildByType(ourNameTokens);
    }

    @RequiredReadAction
    public boolean canReadName() {
        return getNameIdentifier() != null;
    }

    @Override
    @Nonnull
    @RequiredReadAction
    public String getName() {
        return getNameIdentifier().getText();
    }

    @Override
    public PsiReference getReference() {
        return this;
    }

    @RequiredReadAction
    @Override
    @Nonnull
    public ResolveResult[] multiResolve(boolean incompleteCode) {
        return ResolveCache.getInstance(getProject()).resolveWithCaching(this, OurResolver.INSTANCE, true, incompleteCode);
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
            PsiElement element = getNameIdentifier();
            int startOffset = element.getStartOffsetInParent();
            return new TextRange(startOffset, startOffset + element.getTextLength());
        }
        return getTextRange();
    }

    @Override
    @Nullable
    @RequiredReadAction
    public PsiElement resolve() {
        ResolveResult[] results = multiResolve(false);
        if (results.length == 1) {
            return results[0].getElement();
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
    public String getCanonicalText() {
        return getText();
    }

    @Override
    @RequiredWriteAction
    public PsiElement handleElementRename(String newElementName) throws IncorrectOperationException {
        return null;
    }

    @Override
    @RequiredWriteAction
    public PsiElement bindToElement(@Nonnull PsiElement element) throws IncorrectOperationException {
        return null;
    }

    @Override
    @RequiredReadAction
    public boolean isReferenceTo(PsiElement element) {
        return getManager().areElementsEquivalent(resolve(), element);
    }

    @RequiredReadAction
    private void process(@Nonnull Predicate<PhpNamedElement> processor, @Nullable String name) {
        final ClassReference classReference = PhpMemberReferences.staticClassReference(this);
        if (classReference != null) {
            final PsiElement psiElement = classReference.resolve();
            if (psiElement instanceof PhpClass) {
                processClass(name, (PhpClass) psiElement, processor);
            }
        }
    }

    private boolean processClass(@Nullable String name, @Nonnull PhpClass phpClass, @Nonnull Predicate<PhpNamedElement> processor) {
        for (Function method : phpClass.getOwnMethods()) {
            if (name != null) {
                if (Objects.equals(name, method.getName()) && !processor.test(method)) {
                    return false;
                }
            }
            else {
                if (!processor.test(method)) {
                    return false;
                }
            }
        }

        for (Field field : phpClass.getOwnFields()) {
            if (name != null) {
                if (Objects.equals(name, field.getName()) && !processor.test(field)) {
                    return false;
                }
            }
            else {
                if (!processor.test(field)) {
                    return false;
                }
            }
        }

        PhpClass superClass = phpClass.getSuperClass();
        if (superClass != null) {
            if (!processClass(name, superClass, processor)) {
                return false;
            }
        }

        PhpClass[] implementedInterfaces = phpClass.getImplementedInterfaces();
        for (PhpClass implementedInterface : implementedInterfaces) {
            if (!processClass(name, implementedInterface, processor)) {
                return false;
            }
        }
        return true;
    }

    @Nonnull
    @Override
    @RequiredReadAction
    public Object[] getVariants() {
        CommonProcessors.CollectProcessor<PhpNamedElement> elements = new CommonProcessors.CollectProcessor<>();

        final UsageContext context = new UsageContext();
        final PhpClass contextClass = PsiTreeUtil.getParentOfType(this, PhpClass.class);

        context.setClassForAccessFilter(contextClass);

        context.setCallingObjectClass(contextClass);

        process(phpNamedElement -> {
            if (phpNamedElement instanceof PhpElementWithModifier elemWithModifier) {
                PhpModifier modifier = elemWithModifier.getModifier();
                if (modifier.isStatic()) {
                    return elements.test(phpNamedElement);
                }
            }
            return true;
        }, null);

        return PhpVariantsUtil.getLookupItems(elements.getResults(), context);
    }

    @RequiredReadAction
    @Override
    public boolean isSoft() {
        PsiElement nameIdentifier = getNameIdentifier();
        if (PsiUtilCore.getElementType(nameIdentifier) == PhpTokenTypes.kwCLASS) {
            return true;
        }
        return false;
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
    public ASTNode getNameNode() {
        PsiElement nameIdentifier = getNameIdentifier();
        return nameIdentifier == null ? null : nameIdentifier.getNode();
    }
}
