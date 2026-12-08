package com.foodgravity.customer.service.impl;

import java.io.IOException;
import java.security.GeneralSecurityException;

import org.springframework.stereotype.Service;

import com.foodgravity.customer.service.GoogleTokenService;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GoogleTokenServiceImpl implements GoogleTokenService {

    private final GoogleIdTokenVerifier googleIdTokenVerifier;

    @Override
    public GoogleIdToken.Payload verifyToken(String idToken) {

        try {
            GoogleIdToken token = googleIdTokenVerifier.verify(idToken);

            if (token == null) {
                throw new IllegalArgumentException("Invalid Google ID token.");
            }

            GoogleIdToken.Payload payload = token.getPayload();

            if (!Boolean.TRUE.equals(payload.getEmailVerified())) {
                throw new IllegalArgumentException("Google email is not verified.");
            }

            return payload;

        } catch (IOException | GeneralSecurityException e) {
            throw new IllegalStateException(
                    "Unable to verify Google ID token.", e);
        }
    }
}