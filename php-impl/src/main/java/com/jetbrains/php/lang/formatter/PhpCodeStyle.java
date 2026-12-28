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
package com.jetbrains.php.lang.formatter;

import com.jetbrains.php.refactoring.PhpNamingStyle;
import consulo.language.codeStyle.property.CodeStyleChoice;
import consulo.language.codeStyle.property.CodeStyleProperty;
import consulo.language.codeStyle.property.CodeStylePropertyGroup;
import consulo.php.localize.PhpLocalize;

import java.util.List;

/**
 * The options of PHP which the other languages do not have.
 *
 * @author VISTALL
 * @since 2026-12-28
 */
public final class PhpCodeStyle {
    public static final CodeStylePropertyGroup GROUP = CodeStylePropertyGroup.create("PhpCodeStyleSettings");

    private static final List<CodeStyleChoice<PhpNamingStyle>> NAMING_STYLES = List.of(
        new CodeStyleChoice<>(PhpNamingStyle.CAMEL_CASE, "camel_case", PhpLocalize.codeStyleNamingCamelCase(), List.of("CAMEL_CASE")),
        new CodeStyleChoice<>(PhpNamingStyle.SNAKE_CASE, "snake_case", PhpLocalize.codeStyleNamingSnakeCase(), List.of("SNAKE_CASE"))
    );

    /**
     * Of generated names, also in the plugins of the frameworks.
     */
    public static final CodeStyleProperty<PhpNamingStyle> VARIABLE_NAMING_STYLE = GROUP.choice("VARIABLE_NAMING_STYLE", NAMING_STYLES)
        .title(PhpLocalize.codeStyleNamingVariable())
        .section(PhpLocalize.codeStyleNamingSection())
        .build();

    private PhpCodeStyle() {
    }
}
