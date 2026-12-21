package htw.freiheit.uebung.actuator;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ActuatorTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void health_ShouldBeReachableWithoutLogin() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void loggers_WithoutLogin_ShouldReturnUnauthorized() throws Exception {
        mockMvc.perform(get("/actuator/loggers"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser
    void loggers_ShouldChangeLogLevelAtRuntime() throws Exception {
        String logger = "/actuator/loggers/htw.freiheit.uebung.actuator.test";
        mockMvc.perform(post(logger).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"configuredLevel\": \"DEBUG\"}"))
                .andExpect(status().isNoContent());
        mockMvc.perform(get(logger))
                .andExpect(jsonPath("$.effectiveLevel").value("DEBUG"));
    }
}
