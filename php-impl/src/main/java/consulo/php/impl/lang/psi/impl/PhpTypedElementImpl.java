package consulo.php.impl.lang.psi.impl;

import consulo.annotation.access.RequiredReadAction;
import consulo.php.impl.lang.psi.resolve.types.PhpTypeInference;
import jakarta.annotation.Nonnull;

import com.jetbrains.php.lang.psi.elements.PhpTypedElement;
import com.jetbrains.php.lang.psi.resolve.types.PhpType;
import consulo.language.ast.ASTNode;
import consulo.php.impl.lang.psi.visitors.PhpElementVisitor;

/**
 * @author jay
 * @since 2008-06-18
 */
public class PhpTypedElementImpl extends PhpElementImpl implements PhpTypedElement {
    public PhpTypedElementImpl(ASTNode node) {
        super(node);
    }

    @Override
    public void accept(@Nonnull PhpElementVisitor visitor) {
        visitor.visitPhpElement(this);
    }

    @Nonnull
    @Override
    @RequiredReadAction
    public PhpType getType() {
        return PhpTypeInference.getType(this);
    }
}
