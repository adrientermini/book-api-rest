package com.book.security;

import io.quarkus.security.identity.SecurityIdentity;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import org.apache.commons.lang3.StringUtils;

@RequestScoped
public class UserService {

    private static final String UNKNOWN_USER = "Unknown user";

    @Inject
    SecurityIdentity securityIdentity;

    public String getUsername() {
        if (securityIdentity == null || securityIdentity.isAnonymous()) {
            return UNKNOWN_USER;
        }

        return StringUtils.defaultIfBlank(securityIdentity.getPrincipal().getName(), UNKNOWN_USER);
    }
}
