package consulo.php.impl.lang.psi.impl;

import com.jetbrains.php.lang.documentation.phpdoc.psi.PhpDocComment;
import com.jetbrains.php.lang.psi.elements.ConstantReference;
import com.jetbrains.php.lang.psi.elements.PhpNamedElement;
import com.jetbrains.php.lang.psi.resolve.types.PhpType;
import consulo.annotation.access.RequiredReadAction;
import consulo.annotation.access.RequiredWriteAction;
import consulo.language.ast.ASTNode;
import consulo.language.psi.PsiElement;
import consulo.language.util.IncorrectOperationException;
import consulo.php.impl.lang.psi.PhpPsiElementFactory;
import consulo.php.impl.lang.psi.resolve.types.PhpTypeInference;
import consulo.php.lang.lexer.PhpTokenTypes;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

/**
 * @author jay
 * @since 2008-06-04
 */
public abstract class PhpNamedElementImpl extends PhpElementImpl implements PhpNamedElement {
    public PhpNamedElementImpl(ASTNode node) {
        super(node);
    }

    @Override
    @RequiredWriteAction
    public PsiElement setName(@Nonnull String name) throws IncorrectOperationException {
        PsiElement nameIdentifier = getNameIdentifier();
        //noinspection ConstantConditions
        if (nameIdentifier != null && !getName().equals(name)) {
            final ConstantReference constantReference = PhpPsiElementFactory.createConstantReference(getProject(), name);
            nameIdentifier.replace(constantReference.getNameIdentifier());
        }
        return this;
    }

    @Nullable
    @Override
    @RequiredReadAction
    public PsiElement getNameIdentifier() {
        return findChildByType(PhpTokenTypes.IDENTIFIER);
    }

    @Nonnull
    @Override
    @RequiredReadAction
    public String getName() {
        PsiElement nameNode = getNameIdentifier();
        if (nameNode != null) {
            return nameNode.getText();
        }
        return null;
    }

    @RequiredReadAction
    @Override
    public int getTextOffset() {
        PsiElement nameNode = getNameIdentifier();
        if (nameNode != null) {
            return nameNode.getNode().getStartOffset();
        }
        return super.getTextOffset();
    }

    @Override
    public PhpDocComment getDocComment() {
        if (getPrevPsiSibling() instanceof PhpDocComment docComment) {
            return docComment;
        }
        return null;
    }

    @Nonnull
    @Override
    @RequiredReadAction
    public PhpType getType() {
        return PhpTypeInference.getType(this);
    }
}
