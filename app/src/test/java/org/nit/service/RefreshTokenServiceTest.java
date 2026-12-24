package org.nit.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.nit.entities.RefreshToken;
import org.nit.entities.UserInfo;
import org.nit.repository.RefreshTokenRepository;
import org.nit.repository.UserRepository;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RefreshTokenServiceTest {

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private RefreshTokenService refreshTokenService;

    @Test
    void createRefreshToken_createsNewTokenWhenNoneExists() {
        UserInfo user = new UserInfo("u1", "nitish", "hash", null);
        when(userRepository.findByUsername("nitish")).thenReturn(user);
        when(refreshTokenRepository.findByUserInfo(user)).thenReturn(Optional.empty());
        when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(inv -> inv.getArgument(0));

        RefreshToken result = refreshTokenService.createRefreshToken("nitish");

        assertNotNull(result.getToken());
        assertEquals(user, result.getUserInfo());
        assertTrue(result.getExpiryDate().isAfter(Instant.now()));
    }

    @Test
    void createRefreshToken_rotatesExistingToken() {
        UserInfo user = new UserInfo("u1", "nitish", "hash", null);
        RefreshToken existing = RefreshToken.builder()
                .id(1)
                .userInfo(user)
                .token("old-token")
                .expiryDate(Instant.now().plusSeconds(60))
                .build();

        when(userRepository.findByUsername("nitish")).thenReturn(user);
        when(refreshTokenRepository.findByUserInfo(user)).thenReturn(Optional.of(existing));
        when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(inv -> inv.getArgument(0));

        RefreshToken rotated = refreshTokenService.createRefreshToken("nitish");

        assertNotEquals("old-token", rotated.getToken());
        verify(refreshTokenRepository).save(existing);
    }

    @Test
    void verifyExpiration_returnsValidToken_andDeletesExpiredToken() {
        RefreshToken valid = RefreshToken.builder()
                .token("valid")
                .expiryDate(Instant.now().plusSeconds(300))
                .build();
        assertEquals(valid, refreshTokenService.verifyExpiration(valid));

        RefreshToken expired = RefreshToken.builder()
                .token("expired")
                .expiryDate(Instant.now().minusSeconds(10))
                .build();
        assertThrows(RuntimeException.class, () -> refreshTokenService.verifyExpiration(expired));
        verify(refreshTokenRepository).delete(expired);
    }
}
