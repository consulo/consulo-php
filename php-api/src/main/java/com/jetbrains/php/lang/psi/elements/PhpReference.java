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
package com.jetbrains.php.lang.psi.elements;

import com.jetbrains.php.lang.psi.resolve.types.PhpType;
import consulo.annotation.access.RequiredReadAction;
import consulo.language.ast.ASTNode;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiPolyVariantReference;
import consulo.language.psi.ResolveResult;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Predicate;

public interface PhpReference extends PhpExpression, PhpTypedElement, PsiPolyVariantReference {
    Predicate<PsiElement> INSTANCEOF = e -> e instanceof PhpReference;

    @Nullable
    @Override
    String getName();

    @Nullable
    default CharSequence getNameCS() {
        String name = getName();
        if (name == null) {
            return null;
        }

        if (!name.isEmpty() && name.charAt(0) == '$') {
            return name.substring(1, name.length());
        }
        return name;
    }

    @Nullable
    ASTNode getNameNode();

    /**
     * Find targets in local file
     *
     * @return targets
     */
    @Nonnull
    @RequiredReadAction
    default Collection<? extends PhpNamedElement> resolveLocal() {
        List<PhpNamedElement> result = new ArrayList<>();
        for (ResolveResult resolveResult : multiResolve(false)) {
            if (resolveResult.getElement() instanceof PhpNamedElement namedElement) {
                result.add(namedElement);
            }
        }
        return result;
    }

    @Nonnull
    default PhpType resolveLocalType() {
        return getType();
    }

    /**
     * Find targets in all files
     *
     * @param incompleteCode called from code completion
     * @return targets
     */
    @Nonnull
    @RequiredReadAction
    default Collection<? extends PhpNamedElement> resolveGlobal(boolean incompleteCode) {
        return resolveLocal();
    }

    @Nonnull
    String getSignature();

    /**
     * @return computed namespace
     */
    @Nonnull
    default String getNamespaceName() {
        return "";
    }

    /**
     * @return namespace explicitly written in current reference
     */
    @Nonnull
    default String getImmediateNamespaceName() {
        return "";
    }

    /**
     * @return true if reference locally defined as absolute - starts with \ or is always absolute by context
     */
    default boolean isAbsolute() {
        return false;
    }

    /**
     * @return fully qualified name of the referenced element when known without the index, null otherwise
     */
    @Nullable
    default String getFQN() {
        return null;
    }
}
