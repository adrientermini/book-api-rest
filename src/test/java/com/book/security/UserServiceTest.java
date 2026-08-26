package com.book.security;


import io.quarkus.security.identity.SecurityIdentity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.security.Principal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @InjectMocks
    UserService userService;

    @Mock
    SecurityIdentity securityIdentity;

    private static final String UNKNOWN_USER = "Unknown user";

    @Test
    @DisplayName("getUsername - Should return principal name when not anonymous")
    void getUsername_NotNull() {
        // Given
        Principal principal = mock(Principal.class);
        String name = "test";

        given(securityIdentity.isAnonymous()).willReturn(false);
        given(securityIdentity.getPrincipal()).willReturn(principal);
        given(principal.getName()).willReturn(name);

        // When
        String result = userService.getUsername();

        // Then
        assertEquals(name, result);
    }

    @Test
    @DisplayName("getUsername - Should return Unknown user when name is blank")
    void getUsername_BlankName() {
        // Given
        Principal principal = mock(Principal.class);

        given(securityIdentity.isAnonymous()).willReturn(false);
        given(securityIdentity.getPrincipal()).willReturn(principal);
        given(principal.getName()).willReturn("");

        // When
        String result = userService.getUsername();

        // Then
        assertEquals(UNKNOWN_USER, result);
    }

    @Test
    @DisplayName("getUsername - Should return Unknown user when securityIdentity is null")
    void getUsername_NullSecurityIdentity() {
        // Given
        userService.securityIdentity = null;

        // When
        String result = userService.getUsername();

        // Then
        assertEquals(UNKNOWN_USER, result);
    }

    @Test
    @DisplayName("getUsername - Should return Unknown user when securityIdentity is anonymous")
    void getUsername_AnonymousSecurityIdentity() {
        // Given
        given(securityIdentity.isAnonymous()).willReturn(true);

        // When
        String result = userService.getUsername();

        // Then
        assertEquals(UNKNOWN_USER, result);
    }
}
