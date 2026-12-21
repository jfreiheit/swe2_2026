package htw.freiheit.uebung.config;

import htw.freiheit.uebung.security.ApiKeyFilter;
import htw.freiheit.uebung.security.ProblemDetailAuthenticationEntryPoint;
import htw.freiheit.uebung.security.RequestLoggingFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class SecurityConfig {

    private final String apiKey;

    public SecurityConfig(@Value("${app.api-key}") String apiKey) {
        this.apiKey = apiKey;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, JsonMapper jsonMapper) throws Exception {
        // HttpSecurity ist ein Builder: Die Methoden sammeln die Konfiguration, build() erzeugt die Kette.
        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/user", "/login").permitAll()
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html", "/error").permitAll()
                        // Health Check für Docker und Monitoring; alle übrigen Actuator-Endpunkte nur angemeldet
                        .requestMatchers("/actuator/health").permitAll()
                        // ohne Anmeldung, aber der ApiKeyFilter verlangt einen API-Key
                        .requestMatchers(HttpMethod.POST, "/role").permitAll()
                        .anyRequest().authenticated())
                // Zusatz: 401-Antworten von Spring Security ebenfalls als Problem Details
                .httpBasic(basic -> basic
                        .authenticationEntryPoint(new ProblemDetailAuthenticationEntryPoint(jsonMapper)))
                // eigene Glieder der Kette; die Filter sind bewusst keine @Component,
                // sonst würde Spring Boot sie zusätzlich als normale Servlet-Filter registrieren
                .addFilterBefore(new RequestLoggingFilter(), BasicAuthenticationFilter.class)
                .addFilterAfter(new ApiKeyFilter(apiKey), BasicAuthenticationFilter.class)
                .build();
    }
}
