package com.jetbrains.php.lang.psi.elements;

import consulo.annotation.access.RequiredReadAction;
import consulo.language.psi.PsiElement;
import consulo.util.collection.ArrayFactory;
import jakarta.annotation.Nullable;

import java.util.function.Predicate;

/**
 * @author jay
 * @since 2008-05-05
 */
public interface Field extends PhpClassMember, RWAccess, PhpAttributesOwner {
    Field[] EMPTY = new Field[0];
    ArrayFactory<Field> ARRAY_FACTORY = count -> count > 0 ? new Field[count] : EMPTY;
    Predicate<PsiElement> INSTANCEOF = use -> use instanceof Field;

    boolean isConstant();

    boolean isStatic();

    @Nullable
    PsiElement getDefaultValue();

    @Nullable
    String getDefaultValuePresentation();

    /**
     * @return the written type of the property (shared by its property list), null without a type and for constants without one
     */
    @org.jspecify.annotations.Nullable
    @RequiredReadAction
    PhpTypeDeclaration getTypeDeclaration();
}
