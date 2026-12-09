package consulo.php.impl.lang.psi.impl;

import com.jetbrains.php.lang.psi.elements.PhpNamedElement;
import consulo.annotation.access.RequiredReadAction;
import consulo.php.impl.completion.ClassUsageContext;
import consulo.php.impl.completion.UsageContext;
import jakarta.annotation.Nonnull;

import java.util.function.Predicate;

/**
 * @author VISTALL
 * @since 2019-04-14
 */
public interface PhpReferenceWithCompletion {
    @RequiredReadAction
    void processForCompletion(@RequiredReadAction @Nonnull Predicate<PhpNamedElement> elementProcessor);

    default UsageContext createUsageContext() {
        return new UsageContext();
    }

    default ClassUsageContext createClassUsageContext() {
        return new ClassUsageContext();
    }
}
