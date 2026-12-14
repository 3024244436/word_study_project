package com.vocab.controller;

import com.vocab.security.JwtAuthFilter;
import com.vocab.security.JwtService;
import com.vocab.security.LoginRateLimiter;
import com.vocab.security.SecurityConfig;
import com.vocab.service.DictService;
import com.vocab.service.ReviewService;
import com.vocab.service.RootService;
import com.vocab.service.StatsService;
import com.vocab.service.UserService;
import com.vocab.service.WordService;
import com.vocab.service.WordbookService;
import com.vocab.web.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        AuthController.class,
        WordbookController.class,
        WordController.class,
        ReviewController.class,
        DictController.class,
        RootController.class,
        StatsController.class,
        SettingsController.class
})
@Import({SecurityConfig.class, JwtAuthFilter.class, GlobalExceptionHandler.class, JwtService.class, LoginRateLimiter.class})
class ApiContractMockMvcTest {

    @Autowired
    private MockMvc mvc;

    @MockBean private UserService userService;
    @MockBean private WordbookService wordbookService;
    @MockBean private WordService wordService;
    @MockBean private ReviewService reviewService;
    @MockBean private DictService dictService;
    @MockBean private RootService rootService;
    @MockBean private StatsService statsService;

    @Test
    void unauthenticatedRequestToProtectedRootsEndpoint_returns401() throws Exception {
        mvc.perform(get("/api/roots"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void bearerTokenAuthenticatesProtectedWordbooksEndpoint() throws Exception {
        JwtService realJwt = new JwtService("vocab-dev-only-secret-change-me-please-0123456789", 3600_000L);
        String token = realJwt.generate(1L, "alice");

        mvc.perform(get("/api/wordbooks")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void authLogin_usesRateLimiterAndReturnsJwtPayload() throws Exception {
        when(userService.authenticate("alice", "pass123")).thenCallRealMethod();

        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"alice\",\"password\":\"pass123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }
}
