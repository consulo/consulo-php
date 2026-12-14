package com.jetbrains.php.lang.psi.elements;

import com.jetbrains.php.lang.psi.resolve.types.PhpType;
import consulo.language.psi.PsiElement;
import jakarta.annotation.Nonnull;

import java.util.Set;
import java.util.function.Predicate;

/**
 * @author jay
 * @since 2008-04-03
 */
public interface Variable extends PhpNamedElement, PhpReference {
    String THIS = "this";
    /**
     * Name of {@code $this}: variable and parameter names are without the {@code $}
     */
    String $THIS = "this";

    Set<String> SUPERGLOBALS = Set.of(
        "GLOBALS",
        "_COOKIE",
        "_ENV",
        //"HTTP_ENV_VARS",
        "_FILES",
        //"HTTP_POST_FILES",
        "_GET",
        //"HTTP_GET_VARS",
        "_POST",
        //"HTTP_POST_VARS",
        "_REQUEST",
        "_SERVER",
        //"HTTP_SERVER_VARS",
        "_SESSION",
        //"HTTP_SESSION_VARS",
        //"argc",
        //"argv",
        //"HTTP_RAW_POST_DATA",
        "http_response_header",
        "php_errormsg"
    );
    Predicate<PsiElement> INSTANCEOF = use -> use instanceof Variable;

    boolean canReadName();

    boolean isDeclaration();

    // both PhpNamedElement and PhpReference declare these

    @Override
    String getName();

    @Nonnull
    @Override
    PhpType getType();

    @Nonnull
    @Override
    default CharSequence getNameCS() {
        return PhpNamedElement.super.getNameCS();
    }

    @Nonnull
    @Override
    String getNamespaceName();

    @Override
    default String getFQN() {
        return PhpNamedElement.super.getFQN();
    }
}
