package org.nit.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.nit.entities.RefreshToken;
import org.nit.entities.UserInfo;
import org.nit.model.UserInfoDto;
import org.nit.request.JwtResponseDTO;
import org.nit.response.RefreshTokenRequestDTO;
import org.nit.service.JwtService;
import org.nit.service.RefreshTokenService;
import org.nit.service.UserDetailsServiceImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthAndTokenControllerTest {

    @Mock
    private JwtService jwtService;
    @Mock
    private RefreshTokenService refreshTokenService;
    @Mock
    private UserDetailsServiceImpl userDetailsService;
    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthController authController;

    @InjectMocks
    private TokenController tokenController;

    @Test
    void signup_returns400_whenUserAlreadyExists() {
        UserInfoDto dto = new UserInfoDto();
        dto.setUsername("nitish");
        when(userDetailsService.signupUser(dto)).thenReturn(false);

        ResponseEntity<?> res = authController.signup(dto);
        assertEquals(HttpStatus.BAD_REQUEST, res.getStatusCode());
        assertEquals("Already Exist", res.getBody());
    }

    @Test
    void signup_returnsTokens_whenNewUserCreated() {
        UserInfoDto dto = new UserInfoDto();
        dto.setUsername("nitish");
        when(userDetailsService.signupUser(dto)).thenReturn(true);
        when(refreshTokenService.createRefreshToken("nitish"))
                .thenReturn(RefreshToken.builder().token("ref-123").build());
        when(jwtService.GenerateToken("nitish")).thenReturn("jwt-123");

        ResponseEntity<?> res = authController.signup(dto);
        assertEquals(HttpStatus.OK, res.getStatusCode());
        JwtResponseDTO body = (JwtResponseDTO) res.getBody();
        assertNotNull(body);
        assertEquals("jwt-123", body.getAccessToken());
        assertEquals("ref-123", body.getToken());
    }

    @Test
    void refreshToken_rotatesRefreshToken_andIssuesNewJwt() {
        UserInfo user = new UserInfo("u1", "nitish", "hash", null);
        RefreshToken existing = RefreshToken.builder()
                .token("old-ref")
                .expiryDate(Instant.now().plusSeconds(300))
                .userInfo(user)
                .build();
        RefreshToken rotated = RefreshToken.builder().token("new-ref").build();

        when(refreshTokenService.findByToken("old-ref")).thenReturn(Optional.of(existing));
        when(refreshTokenService.verifyExpiration(existing)).thenReturn(existing);
        when(jwtService.GenerateToken("nitish")).thenReturn("new-jwt");
        when(refreshTokenService.createRefreshToken("nitish")).thenReturn(rotated);

        RefreshTokenRequestDTO req = new RefreshTokenRequestDTO();
        req.setToken("old-ref");

        ResponseEntity<?> res = tokenController.refreshToken(req);
        assertEquals(HttpStatus.OK, res.getStatusCode());
        JwtResponseDTO body = (JwtResponseDTO) res.getBody();
        assertNotNull(body);
        assertEquals("new-jwt", body.getAccessToken());
        assertEquals("new-ref", body.getToken());
    }
}
