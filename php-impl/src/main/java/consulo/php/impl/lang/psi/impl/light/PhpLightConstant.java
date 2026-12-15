package consulo.php.impl.lang.psi.impl.light;

import consulo.navigation.NavigateOptions;
import com.jetbrains.php.lang.PhpLangUtil;

import consulo.language.ast.ASTNode;
import consulo.project.Project;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiManager;
import consulo.language.impl.psi.LightElement;
import com.jetbrains.php.lang.PhpLanguage;
import com.jetbrains.php.lang.documentation.phpdoc.psi.PhpDocComment;
import com.jetbrains.php.lang.psi.elements.Constant;
import com.jetbrains.php.lang.psi.elements.PhpPsiElement;
import com.jetbrains.php.lang.psi.resolve.types.PhpType;
import consulo.annotation.access.RequiredReadAction;
import consulo.annotation.access.RequiredWriteAction;
import consulo.language.util.IncorrectOperationException;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

import java.util.function.Predicate;

/**
 * @author VISTALL
 * @since 2019-04-15
 */
public class PhpLightConstant extends LightElement implements Constant {
    private final String myName;
    private final PhpType myPhpType;

    public PhpLightConstant(Project project, String name, PhpType phpType) {
        super(PsiManager.getInstance(project), PhpLanguage.INSTANCE);
        myName = name;
        myPhpType = phpType;
    }

    @Nullable
    @Override
    public PsiElement getValue() {
        return null;
    }

    @Override
    @RequiredReadAction
    public NavigateOptions calcNavigateOptions() {
        return NavigateOptions.of(super.calcNavigateOptions().canNavigate(), true);
    }

    @Nullable
    @Override
    public String getValuePresentation() {
        return null;
    }

    @Override
    public boolean isCaseSensitive() {
        return false;
    }

    @Nullable
    @Override
    public ASTNode getNameNode() {
        return null;
    }

    @Nullable
    @Override
    public PhpDocComment getDocComment() {
        return null;
    }

    @Override
    @RequiredReadAction
    public String getName() {
        return myName;
    }

    @Override
    public void processDocs(Predicate<PhpDocComment> processor) {
    }

    @Nonnull
    @Override
    public String getNamespaceName() {
        return PhpLangUtil.GLOBAL_NAMESPACE_NAME;
    }

    @Override
    public boolean isDeprecated() {
        return false;
    }

    @Override
    public boolean isInternal() {
        return false;
    }

    @RequiredReadAction
    @Nullable
    @Override
    public PsiElement getNameIdentifier() {
        return null;
    }

    @Override
    @RequiredWriteAction
    public PsiElement setName(@Nonnull String name) throws IncorrectOperationException {
        return null;
    }

    @Override
    public boolean isEquivalentTo(PsiElement another) {
        if (another instanceof PhpLightConstant lightConst) {
            if (getNameCS().equals(lightConst.getNameCS())) {
                return true;
            }
        }
        return super.isEquivalentTo(another);
    }

    @Override
    @RequiredReadAction
    public String toString() {
        return getClass() + ":" + getName();
    }

    @Nonnull
    @Override
    public PhpType getType() {
        return myPhpType;
    }

    @Override
    public PhpPsiElement getFirstPsiChild() {
        return null;
    }

    @Override
    public PhpPsiElement getNextPsiSibling() {
        return null;
    }

    @Override
    public PhpPsiElement getPrevPsiSibling() {
        return null;
    }

    @Override
    public boolean isWriteAccess() {
        return false;
    }
}
