package consulo.php.impl.lang.psi.impl;

import consulo.language.psi.PsiWhiteSpace;
import com.jetbrains.php.lang.documentation.phpdoc.psi.PhpDocComment;
import com.jetbrains.php.lang.psi.elements.ConstantReference;
import com.jetbrains.php.lang.psi.elements.PhpNamedElement;
import com.jetbrains.php.lang.psi.resolve.types.PhpType;
import com.jetbrains.php.lang.psi.stubs.PhpNamedStub;
import consulo.annotation.access.RequiredReadAction;
import consulo.annotation.access.RequiredWriteAction;
import consulo.language.ast.ASTNode;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiNameIdentifierOwner;
import consulo.language.psi.stub.IStubElementType;
import consulo.language.util.IncorrectOperationException;
import consulo.php.impl.lang.psi.PhpPsiElementFactory;
import consulo.php.lang.lexer.PhpTokenTypes;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

import java.util.function.Predicate;

/**
 * @author VISTALL
 * @since 2013-07-16
 */
public abstract class PhpStubbedNamedElementImpl<T extends PhpNamedStub<?>> extends PhpStubbedElementImpl<T>
    implements PsiNameIdentifierOwner, PhpNamedElement {
    public PhpStubbedNamedElementImpl(@Nonnull T stub, @Nonnull IStubElementType nodeType) {
        super(stub, nodeType);
    }

    public PhpStubbedNamedElementImpl(@Nonnull ASTNode node) {
        super(node);
    }

    @Override
    @RequiredReadAction
    public PhpDocComment getDocComment() {
        PsiElement anchor = this;
        while (true) {
            PsiElement element = anchor.getPrevSibling();
            while (element instanceof PsiWhiteSpace) {
                element = element.getPrevSibling();
            }
            if (element instanceof PhpDocComment docComment) {
                return docComment;
            }
            // the comments before the first statement of a block are outside of the block node: namespace A { /** */ class B {} }
            PsiElement parent = anchor.getParent();
            if (element == null && parent instanceof com.jetbrains.php.lang.psi.elements.GroupStatement) {
                anchor = parent;
                continue;
            }
            return null;
        }
    }

    @Override
    public void processDocs(Predicate<PhpDocComment> processor) {
    }

    @Override
    @RequiredReadAction
    public int getTextOffset() {
        PsiElement nameIdentifier = getNameIdentifier();
        return nameIdentifier != null ? nameIdentifier.getTextOffset() : super.getTextOffset();
    }

    @Override
    public boolean isDeprecated() {
        return false;
    }

    @Override
    public boolean isInternal() {
        T stub = getStub();
        if (stub != null) {
            return stub.isInternal();
        }

        // TODO [VISTALL] is internal impl
        return false;
    }

    @Nullable
    @Override
    public ASTNode getNameNode() {
        return null;
    }

    @Nonnull
    @Override
    @RequiredReadAction
    public String getName() {
        T stub = getStub();
        if (stub != null) {
            return stub.getName();
        }

        PsiElement nameIdentifier = getNameIdentifier();
        return nameIdentifier == null ? "" : nameIdentifier.getText();
    }

    @Override
    @Nonnull
    public PhpType getType() {
        return PhpType.EMPTY;
    }

    @Override
    @RequiredWriteAction
    public PsiElement setName(@Nonnull String s) throws IncorrectOperationException {
        PsiElement nameIdentifier = getNameIdentifier();
        if (nameIdentifier != null && !getName().equals(s)) {
            final ConstantReference constantReference = PhpPsiElementFactory.createConstantReference(getProject(), s);
            nameIdentifier.replace(constantReference.getNameIdentifier());
        }
        return null;
    }

    @Nullable
    @Override
    @RequiredReadAction
    public PsiElement getNameIdentifier() {
        return findChildByType(PhpTokenTypes.IDENTIFIER);
    }
}
