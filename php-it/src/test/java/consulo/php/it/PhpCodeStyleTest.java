/*
 * Copyright 2013-2026 consulo.io
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package consulo.php.it;

import com.jetbrains.php.lang.PhpLanguage;
import com.jetbrains.php.lang.formatter.PhpCodeStyle;
import com.jetbrains.php.refactoring.PhpNamingStyle;
import consulo.application.ReadAction;
import consulo.it.AllowLogError;
import consulo.it.CodeInsightTestFixture;
import consulo.it.HeadlessProjectExtension;
import consulo.language.codeStyle.CodeStyle;
import consulo.language.codeStyle.CodeStyleSettings;
import consulo.language.codeStyle.CodeStyleSettingsManager;
import consulo.language.codeStyle.internal.state.CodeStyleSchemeState;
import consulo.language.codeStyle.internal.state.CodeStyleXml;
import consulo.language.codeStyle.property.CodeStyleValues;
import consulo.language.codeStyle.property.StandardCodeStyle;
import consulo.language.psi.PsiFile;
import consulo.util.jdom.JDOMUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.StringReader;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The code style of PHP and its saved state.
 *
 * @author VISTALL
 * @since 2026-12-28
 */
@ExtendWith(HeadlessProjectExtension.class)
// the XML plugin looks up its standard schemas with a leading '/' through a class loader, which fails on a plain classpath
@AllowLogError("consulo.xml.impl.internal.ExternalResource")
public class PhpCodeStyleTest {
    /**
     * As the versions before the properties have written it.
     */
    private static final String OLD_XML = """
        <value version="173">
          <PhpCodeStyleSettings>
            <option name="VARIABLE_NAMING_STYLE" value="SNAKE_CASE" />
          </PhpCodeStyleSettings>
        </value>
        """;

    @Test
    public void oldSettingsAreRead() throws Exception {
        CodeStyleSettings settings = new CodeStyleSettings();
        settings.loadState(CodeStyleXml.readScheme(JDOMUtil.load(new StringReader(OLD_XML))));
        assertThat(settings.getValues(PhpLanguage.INSTANCE).get(PhpCodeStyle.VARIABLE_NAMING_STYLE)).isEqualTo(PhpNamingStyle.SNAKE_CASE);

        CodeStyleSchemeState state = settings.getState();
        assertThat(state.xml).as("nothing is left as xml").isNull();
        assertThat(state.getGroup("PhpCodeStyleSettings")).containsEntry("VARIABLE_NAMING_STYLE", "snake_case");
        CodeStyleSettings again = new CodeStyleSettings();
        again.loadState(state);
        assertThat(again.getValues(PhpLanguage.INSTANCE).isSame(settings.getValues(PhpLanguage.INSTANCE))).isTrue();
    }

    @Test
    public void nothingIsWrittenForDefaults() {
        CodeStyleSettings settings = new CodeStyleSettings();
        assertThat(settings.getValues(PhpLanguage.INSTANCE).get(PhpCodeStyle.VARIABLE_NAMING_STYLE)).isEqualTo(PhpNamingStyle.CAMEL_CASE);
        CodeStyleSchemeState state = settings.getState();
        assertThat(state.getGroup("PhpCodeStyleSettings")).isNull();
        assertThat(state.getLanguage("PHP")).isNull();
    }

    @Test
    public void filesHaveTheIndentsOfTheLanguage(CodeInsightTestFixture fixture) throws Exception {
        PsiFile file = fixture.configureByText("HomeController.php", "<?php\nclass HomeController {}\n");
        CodeStyleSettings settings = new CodeStyleSettings();
        CodeStyleValues values = settings.getValues(PhpLanguage.INSTANCE);
        values.set(StandardCodeStyle.INDENT_SIZE, 2);
        CodeStyleSettingsManager manager = CodeStyleSettingsManager.getInstance(fixture.getProject());
        manager.setTemporarySettings(settings);
        try {
            assertThat(ReadAction.compute(() -> CodeStyle.getIndentOptions(file)).INDENT_SIZE).isEqualTo(2);
        }
        finally {
            manager.dropTemporarySettings();
        }
    }
}
