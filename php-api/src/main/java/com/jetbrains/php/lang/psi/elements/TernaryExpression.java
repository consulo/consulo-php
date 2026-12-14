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
package com.jetbrains.php.lang.psi.elements;

import consulo.language.psi.PsiElement;
import org.jspecify.annotations.Nullable;

import java.util.function.Predicate;

/**
 * {@code condition ? trueVariant : falseVariant}, and the short {@code condition ?: falseVariant}
 *
 * @author VISTALL
 * @since 2026-10-26
 */
public interface TernaryExpression extends PhpExpression {
    Predicate<PsiElement> INSTANCEOF = e -> e instanceof TernaryExpression;

    @Nullable
    PhpPsiElement getCondition();

    /**
     * @return the value when the condition holds, the condition itself for {@code ?:}
     */
    @Nullable
    PhpPsiElement getTrueVariant();

    @Nullable
    PhpPsiElement getFalseVariant();

    /**
     * @return true for {@code ?:}
     */
    boolean isShort();
}
