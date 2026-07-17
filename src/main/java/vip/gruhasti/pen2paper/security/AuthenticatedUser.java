package vip.gruhasti.pen2paper.security;

/**
 * Extra identity claims from the SSO-issued JWT (email, firstName) that don't belong in the
 * Spring Security principal. Stashed on {@code Authentication.getDetails()} by
 * {@link JwtAuthFilter} since this app has no local User model to look these up from.
 */
public record AuthenticatedUser(String email, String firstName) {}
