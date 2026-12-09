package consulo.php.impl.lang.psi.impl;

import com.jetbrains.php.PhpIndex;
import com.jetbrains.php.lang.psi.elements.Function;
import com.jetbrains.php.lang.psi.elements.FunctionReference;
import com.jetbrains.php.lang.psi.elements.ParameterList;
import com.jetbrains.php.lang.psi.elements.PhpNamedElement;
import com.jetbrains.php.lang.psi.resolve.types.PhpType;
import consulo.annotation.access.RequiredReadAction;
import consulo.annotation.access.RequiredWriteAction;
import consulo.application.progress.ProgressManager;
import consulo.document.util.TextRange;
import consulo.language.ast.ASTNode;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiReference;
import consulo.language.psi.ResolveResult;
import consulo.language.psi.resolve.PsiScopeProcessor;
import consulo.language.psi.resolve.ResolveState;
import consulo.language.psi.scope.GlobalSearchScope;
import consulo.language.psi.util.PsiTreeUtil;
import consulo.language.util.IncorrectOperationException;
import consulo.php.impl.index.PhpFunctionByNameIndex;
import consulo.php.impl.lang.psi.resolve.PhpResolveResult;
import consulo.php.impl.lang.psi.resolve.types.PhpTypeInference;
import consulo.php.impl.lang.psi.visitors.PhpElementVisitor;
import consulo.php.lang.lexer.PhpTokenTypes;
import consulo.project.Project;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

import java.util.Collection;
import java.util.Collections;
import java.util.function.Predicate;

/**
 * @author jay
 * @since 2008-05-15
 */
public class PhpFunctionReferenceImpl extends PhpElementImpl implements FunctionReference, PhpReferenceWithCompletion {
    public PhpFunctionReferenceImpl(ASTNode node) {
        super(node);
    }

    @Override
    public void accept(@Nonnull PhpElementVisitor visitor) {
        visitor.visitFunctionReference(this);
    }

    @Override
    @RequiredReadAction
    public boolean processDeclarations(
        @Nonnull PsiScopeProcessor processor,
        @Nonnull ResolveState state,
        PsiElement lastParent,
        @Nonnull PsiElement source
    ) {
        ParameterList parameterList = getParameterList();
        if (lastParent != parameterList) {
            if (parameterList != null && !parameterList.processDeclarations(processor, state, null, source)) {
                return false;
            }
        }
        return super.processDeclarations(processor, state, lastParent, source);
    }

    @Override
    public PsiReference getReference() {
        return this;
    }

    @Override
    @RequiredReadAction
    public PsiElement getElement() {
        return this;
    }

    @Override
    @RequiredReadAction
    public ASTNode getNameNode() {
        return getNode().findChildByType(PhpTokenTypes.IDENTIFIER);
    }

    @Nonnull
    @Override
    public Collection<? extends PhpNamedElement> resolveLocal() {
        return Collections.emptyList();
    }

    @Nonnull
    @Override
    public PhpType resolveLocalType() {
        return PhpType.EMPTY;
    }

    @Nonnull
    @Override
    public Collection<? extends PhpNamedElement> resolveGlobal(boolean incompleteCode) {
        return Collections.emptyList();
    }

    @Nonnull
    @Override
    @RequiredReadAction
    public String getSignature() {
        return PhpTypeInference.getSignature(this);
    }

    @Nonnull
    @Override
    public String getNamespaceName() {
        return "";
    }

    @Nonnull
    @Override
    public String getImmediateNamespaceName() {
        return "";
    }

    @Override
    @RequiredReadAction
    public boolean isAbsolute() {
        return findChildByType(PhpTokenTypes.SLASH) != null;
    }

    @Nullable
    @Override
    public String getFQN() {
        return null;
    }

    @Override
    @RequiredReadAction
    public String getName() {
        ASTNode node = getNameNode();
        if (node == null) {
            return null;
        }
        return node.getText();
    }

    @Override
    @RequiredReadAction
    public ParameterList getParameterList() {
        return PsiTreeUtil.getChildOfType(this, ParameterList.class);
    }

    @Nonnull
    @Override
    @RequiredReadAction
    public PsiElement[] getParameters() {
        ParameterList parameterList = getParameterList();
        return parameterList == null ? PsiElement.EMPTY_ARRAY : parameterList.getParameters();
    }

    @Nonnull
    @Override
    @RequiredReadAction
    public TextRange getRangeInElement() {
        ASTNode nameNode = getNameNode();
        if (nameNode == null) {
            return TextRange.EMPTY_RANGE;
        }
        int startOffset = nameNode.getPsi().getStartOffsetInParent();
        return new TextRange(startOffset, startOffset + nameNode.getTextLength());
    }

    /**
     * Returns the element which is the target of the reference.
     *
     * @return the target element, or null if it was not possible to resolve the reference to a valid target.
     */
    @RequiredReadAction
    @Override
    @Nullable
    public PsiElement resolve() {
        ResolveResult[] results = multiResolve(false);
        if (results.length == 1) {
            return results[0].getElement();
        }
        return null;
    }

    @RequiredReadAction
    @Override
    @Nonnull
    public ResolveResult[] multiResolve(boolean incompleteCode) {
        PhpIndex index = PhpIndex.getInstance(getProject());
        Collection<Function> functions = index.getFunctionsByName(getName());
        return functions.stream().map(PhpResolveResult::new).toArray(ResolveResult[]::new);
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
        return getText();
    }

    /**
     * Called when the reference target element has been renamed, in order to change the reference
     * text according to the new name.
     *
     * @param newElementName the new name of the target element.
     * @return the new underlying element of the reference.
     * @throws IncorrectOperationException if the rename cannot be handled for some reason.
     */
    @Override
    @RequiredWriteAction
    public PsiElement handleElementRename(String newElementName) throws IncorrectOperationException {
        return null;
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
    @Override
    @RequiredReadAction
    public boolean isReferenceTo(PsiElement element) {
        return getManager().areElementsEquivalent(resolve(), element);
    }

    @Override
    @RequiredReadAction
    public void processForCompletion(@Nonnull @RequiredReadAction Predicate<PhpNamedElement> elementProcessor) {
        Project project = getProject();
        Collection<String> keys = PhpFunctionByNameIndex.INSTANCE.getAllKeys(project);
        GlobalSearchScope scope = GlobalSearchScope.allScope(project);
        for (String key : keys) {
            ProgressManager.checkCanceled();
            Collection<Function> functions = PhpFunctionByNameIndex.INSTANCE.get(key, project, scope);
            for (Function function : functions) {
                if (!elementProcessor.test(function)) {
                    return;
                }
            }
        }
    }

    /**
     * Returns false if the underlying element is guaranteed to be a reference, or true
     * if the underlying element is a possible reference which should not be reported as
     * an error if it fails to resolve. For example, a text in an XML file which looks
     * like a full-qualified Java class name is a soft reference.
     *
     * @return true if the reference is soft, false otherwise.
     */
    @RequiredReadAction
    @Override
    public boolean isSoft() {
        return false;
    }
}
