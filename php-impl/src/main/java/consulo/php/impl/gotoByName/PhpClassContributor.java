package consulo.php.impl.gotoByName;

import com.jetbrains.php.lang.psi.elements.PhpClass;
import consulo.annotation.component.ExtensionImpl;
import consulo.content.scope.SearchScope;
import consulo.ide.navigation.GotoClassOrTypeContributor;
import consulo.language.psi.search.FindSymbolParameters;
import consulo.language.psi.stub.FileBasedIndex;
import consulo.language.psi.stub.IdFilter;
import consulo.language.psi.stub.StubIndex;
import consulo.navigation.NavigationItem;
import consulo.php.impl.index.PhpIndexKeys;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

import java.util.function.Predicate;

/**
 * @author jay
 * @since 2008-05-30
 */
@ExtensionImpl
public class PhpClassContributor implements GotoClassOrTypeContributor {
    @Override
    public void processNames(@Nonnull Predicate<String> processor, @Nonnull SearchScope searchScope, @Nullable IdFilter idFilter) {
        FileBasedIndex.getInstance().processAllKeys(PhpIndexKeys.FULL_FQ_CLASSES, processor, searchScope, idFilter);
    }

    @Override
    public void processElementsWithName(
        @Nonnull String s,
        @Nonnull Predicate<NavigationItem> processor,
        @Nonnull FindSymbolParameters findSymbolParameters
    ) {
        StubIndex.getInstance().processElements(
            PhpIndexKeys.FULL_FQ_CLASSES,
            s,
            findSymbolParameters.getProject(),
            findSymbolParameters.getSearchScope(),
            findSymbolParameters.getIdFilter(),
            PhpClass.class,
            processor
        );
    }
}
