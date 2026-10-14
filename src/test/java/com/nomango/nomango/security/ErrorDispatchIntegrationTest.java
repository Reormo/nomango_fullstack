package com.nomango.nomango.security;

import com.nomango.nomango.repository.UserRepository;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.data.jpa.JpaRepositoriesAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.boot.web.servlet.error.ErrorController;

import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
        classes = ErrorDispatchIntegrationTest.TestApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "app.cors.allowed-origins=http://localhost:3000",
                "server.error.include-message=never",
                "server.error.include-stacktrace=never"
        }
)
class ErrorDispatchIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private TestErrorController errorController;

    @MockitoBean
    private JwtProvider jwtProvider;

    @MockitoBean
    private UserRepository userRepository;

    @Test
    void servlet_ERROR_dispatch가_403으로_덮이지_않고_안전한_500을_반환한다() {
        ResponseEntity<String> response = restTemplate.getForEntity(
                "http://localhost:" + port + "/api/auth/test/unhandled-error",
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(errorController.lastDispatcherType()).isEqualTo(DispatcherType.ERROR);
        assertThat(response.getBody())
                .doesNotContain("sensitive internal detail")
                .doesNotContain("stackTrace");
    }

    @Configuration(proxyBeanMethods = false)
    @EnableAutoConfiguration(exclude = {
            DataSourceAutoConfiguration.class,
            HibernateJpaAutoConfiguration.class,
            JpaRepositoriesAutoConfiguration.class
    })
    @Import({SecurityConfig.class, FailingController.class, TestErrorController.class})
    static class TestApplication {
    }

    @RestController
    static class FailingController {

        @GetMapping("/api/auth/test/unhandled-error")
        void fail() {
            throw new IllegalStateException("sensitive internal detail");
        }
    }

    @RestController
    static class TestErrorController implements ErrorController {

        private final AtomicReference<DispatcherType> lastDispatcherType = new AtomicReference<>();

        @RequestMapping("/error")
        ResponseEntity<Map<String, String>> handleError(HttpServletRequest request) {
            lastDispatcherType.set(request.getDispatcherType());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Internal server error"));
        }

        DispatcherType lastDispatcherType() {
            return lastDispatcherType.get();
        }
    }
}
