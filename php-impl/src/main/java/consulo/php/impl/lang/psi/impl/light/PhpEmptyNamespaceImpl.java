package consulo.php.impl.lang.psi.impl.light;

import com.jetbrains.php.codeInsight.controlFlow.PhpControlFlow;
import com.jetbrains.php.lang.PhpLanguage;
import com.jetbrains.php.lang.documentation.phpdoc.psi.PhpDocComment;
import com.jetbrains.php.lang.psi.elements.GroupStatement;
import com.jetbrains.php.lang.psi.elements.PhpNamespace;
import com.jetbrains.php.lang.psi.elements.PhpPsiElement;
import com.jetbrains.php.lang.psi.resolve.types.PhpType;
import com.jetbrains.php.lang.psi.stubs.PhpNamespaceStub;
import consulo.annotation.access.RequiredReadAction;
import consulo.annotation.access.RequiredWriteAction;
import consulo.language.ast.ASTNode;
import consulo.language.impl.psi.LightElement;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiManager;
import consulo.language.psi.stub.IStubElementType;
import consulo.language.util.IncorrectOperationException;
import consulo.php.impl.codeInsight.controlFlow.PhpControlFlowBuilder;
import consulo.project.Project;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

import java.util.function.Predicate;

/**
 * @author VISTALL
 * @since 2019-05-02
 */
public class PhpEmptyNamespaceImpl extends LightElement implements PhpNamespace {
    private final String myName;

    public PhpEmptyNamespaceImpl(Project project, String name) {
        super(PsiManager.getInstance(project), PhpLanguage.INSTANCE);
        myName = name;
    }

    @Override
    public String toString() {
        return getClass() + ":" + myName;
    }

    @Nullable
    @Override
    public GroupStatement getStatements() {
        return null;
    }

    @Override
    public boolean isBraced() {
        return false;
    }

    @Override
    public IStubElementType getElementType() {
        return null;
    }

    @Override
    public PhpNamespaceStub getStub() {
        return null;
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
    public void processDocs(Predicate<PhpDocComment> processor) {
    }

    @Nonnull
    @Override
    public String getNamespaceName() {
        return myName;
    }

    @Override
    @RequiredReadAction
    public String getName() {
        return myName;
    }

    @Override
    public boolean isDeprecated() {
        return false;
    }

    @Override
    public boolean isInternal() {
        return false;
    }

    @Nullable
    @Override
    @RequiredReadAction
    public PsiElement getNameIdentifier() {
        return null;
    }

    @Override
    @RequiredWriteAction
    public PsiElement setName(@Nonnull String name) throws IncorrectOperationException {
        return null;
    }

    @Nonnull
    @Override
    public PhpType getType() {
        return PhpType.EMPTY;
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

    @Nonnull
    @Override
    @RequiredReadAction
    public PhpControlFlow getControlFlow() {
        return PhpControlFlowBuilder.getControlFlow(this);
    }
}
