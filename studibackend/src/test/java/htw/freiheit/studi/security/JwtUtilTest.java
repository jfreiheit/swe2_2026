package htw.freiheit.studi.security;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JwtUtilTest {

    private static final String SECRET = "ein-test-secret-mit-mindestens-32-zeichen";

    private final JwtUtil jwtUtil = new JwtUtil(SECRET, 60_000);

    @Test
    void generateToken_ShouldContainUsernameAndRole() {
        String token = jwtUtil.generateToken("anna", "ADMIN");

        Claims claims = jwtUtil.getClaims(token);
        assertThat(claims.getSubject()).isEqualTo("anna");
        assertThat(claims.get(JwtUtil.ROLE_CLAIM, String.class)).isEqualTo("ADMIN");
        assertThat(claims.getExpiration()).isAfter(claims.getIssuedAt());
    }

    @Test
    void validateToken_WithManipulatedToken_ShouldReturnFalse() {
        String token = jwtUtil.generateToken("anna", "USER");
        String manipulated = token.substring(0, token.length() - 2) + "xx";

        assertThat(jwtUtil.validateToken(token)).isTrue();
        assertThat(jwtUtil.validateToken(manipulated)).isFalse();
        assertThat(jwtUtil.validateToken("kein-jwt")).isFalse();
    }

    @Test
    void validateToken_WithOtherSecret_ShouldReturnFalse() {
        JwtUtil other = new JwtUtil("ein-ganz-anderes-secret-mit-32-zeichen!", 60_000);

        assertThat(jwtUtil.validateToken(other.generateToken("anna", "ADMIN"))).isFalse();
    }

    @Test
    void validateToken_WithExpiredToken_ShouldReturnFalse() {
        JwtUtil expiring = new JwtUtil(SECRET, -1_000);

        assertThat(jwtUtil.validateToken(expiring.generateToken("anna", "USER"))).isFalse();
    }
}
