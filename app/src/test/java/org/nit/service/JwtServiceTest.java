package org.nit.service;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final String TEST_SECRET = "cef0a42aeab48d424a82c39bd6ddb0b8788e3ef68a6fbabde2561e57c8d28d7e";
    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secret", TEST_SECRET);
    }

    @Test
    void generateToken_setsSubjectAndValidatesForMatchingUser() {
        String token = jwtService.GenerateToken("nitish");
        assertNotNull(token);
        assertEquals("nitish", jwtService.extractUsername(token));

        UserDetails matchingUser = new User("nitish", "pass", Collections.emptyList());
        UserDetails otherUser = new User("other", "pass", Collections.emptyList());

        assertTrue(jwtService.validateToken(token, matchingUser));
        assertFalse(jwtService.validateToken(token, otherUser));
    }

    @Test
    void extractUsername_throwsExpiredJwtException_whenTokenExpired() {
        String expiredToken = Jwts.builder()
                .setSubject("nitish")
                .setIssuedAt(new Date(System.currentTimeMillis() - 120_000))
                .setExpiration(new Date(System.currentTimeMillis() - 60_000))
                .signWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(TEST_SECRET)), SignatureAlgorithm.HS256)
                .compact();

        assertThrows(ExpiredJwtException.class, () -> jwtService.extractUsername(expiredToken));
    }
}
