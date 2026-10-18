package com.nomango.nomango.security;

import com.nomango.nomango.controller.InquiryController;
import com.nomango.nomango.entity.Role;
import com.nomango.nomango.entity.User;
import com.nomango.nomango.repository.UserRepository;
import com.nomango.nomango.service.InquiryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(InquiryController.class)
@Import({SecurityConfig.class, SecurityConfigTest.OpenApiProbeController.class,
        SecurityConfigTest.DestinationProbeController.class})
@TestPropertySource(properties =
        "app.cors.allowed-origins=http://localhost:3000, https://frontend.example.com")
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private JwtProvider jwtProvider;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private InquiryService inquiryService;

    @Test
    void normalUserCannotAccessAdminInquiryApi() throws Exception {
        mockAuthenticatedUser("user@example.com", Role.USER);

        mockMvc.perform(get("/api/inquiries/admin")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanAccessAdminInquiryApi() throws Exception {
        mockAuthenticatedUser("admin@example.com", Role.ADMIN);
        when(inquiryService.getAllInquiries()).thenReturn(List.of());

        mockMvc.perform(get("/api/inquiries/admin")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isOk());
    }

    @Test
    void normalUserCannotCreatePlace() throws Exception {
        mockAuthenticatedUser("user@example.com", Role.USER);

        mockMvc.perform(post("/api/places")
                        .header("Authorization", "Bearer test-token")
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void configuredOriginIsAllowedForCorsPreflight() throws Exception {
        mockMvc.perform(options("/api/inquiries/admin")
                        .header("Origin", "https://frontend.example.com")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string(
                        "Access-Control-Allow-Origin",
                        "https://frontend.example.com"
                ));
    }

    @Test
    void unconfiguredOriginIsRejectedForCorsPreflight() throws Exception {
        mockMvc.perform(options("/api/inquiries/admin")
                        .header("Origin", "https://evil.example.com")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden());
    }

    @Test
    void openApiRootIsAccessibleWithoutAuthentication() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk());
    }

    @Test
    void guestCanReadDestinationEndpoints() throws Exception {
        mockMvc.perform(get("/api/destinations"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/destinations/tokyo"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/destinations/tokyo/places"))
                .andExpect(status().isOk());
    }

    private void mockAuthenticatedUser(String email, Role role) {
        User user = User.builder()
                .email(email)
                .password("encoded")
                .nickname("tester")
                .role(role)
                .build();

        when(jwtProvider.validateToken("test-token")).thenReturn(true);
        when(jwtProvider.getEmailFromToken("test-token")).thenReturn(email);
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
    }

    @RestController
    static class OpenApiProbeController {

        @GetMapping("/v3/api-docs")
        Map<String, String> openApi() {
            return Map.of("openapi", "test");
        }
    }

    @RestController
    static class DestinationProbeController {
        @GetMapping("/api/destinations")
        String list() { return "ok"; }

        @GetMapping("/api/destinations/{code}")
        String detail() { return "ok"; }

        @GetMapping("/api/destinations/{code}/places")
        String places() { return "ok"; }
    }
}
