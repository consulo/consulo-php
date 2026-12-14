// Copyright 2000-2018 JetBrains s.r.o.
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
// http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.
package com.jetbrains.php.lang.psi;

import com.jetbrains.php.codeInsight.PhpScopeHolder;
import com.jetbrains.php.lang.psi.elements.PhpNamedElement;
import com.jetbrains.php.lang.psi.elements.PhpPsiElement;
import consulo.application.util.Queryable;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.util.collection.MultiMap;
import jakarta.annotation.Nonnull;

import java.util.function.Predicate;

public interface PhpFile extends PsiFile, Queryable, PhpPsiElement, PhpScopeHolder {
    Predicate<PsiElement> INSTANCEOF = e -> e instanceof PhpFile;

    @Nonnull
    MultiMap<String, PhpNamedElement> getTopLevelDefs();

    String getMainNamespaceName();
}
