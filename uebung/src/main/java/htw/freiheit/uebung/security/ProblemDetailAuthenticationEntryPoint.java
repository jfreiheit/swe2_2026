package htw.freiheit.uebung.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;

/**
 * Antwortet auf fehlende oder falsche Anmeldedaten mit Problem Details statt mit der
 * Fehlerseite von Spring Boot. Spring Security ruft den Entry Point in der Filterkette auf,
 * also bevor ein Controller oder der GlobalExceptionHandler beteiligt ist.
 */
public class ProblemDetailAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final JsonMapper jsonMapper;

    public ProblemDetailAuthenticationEntryPoint(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED,
                "Für diese Anfrage ist eine Anmeldung erforderlich");
        problem.setTitle("Nicht angemeldet");
        problem.setInstance(URI.create(request.getRequestURI()));

        // Pflicht bei 401: sagt dem Client, welches Anmeldeverfahren erwartet wird
        response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Basic realm=\"uebung\"");
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        jsonMapper.writeValue(response.getWriter(), problem);
    }
}
