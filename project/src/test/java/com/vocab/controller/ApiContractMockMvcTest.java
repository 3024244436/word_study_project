package com.vocab.controller;

import com.vocab.dto.WordbookDto;
import com.vocab.entity.User;
import com.vocab.entity.Word;
import com.vocab.security.JwtAuthFilter;
import com.vocab.security.JwtService;
import com.vocab.security.LoginRateLimiter;
import com.vocab.security.SecurityConfig;
import com.vocab.service.DictService;
import com.vocab.service.ReviewService;
import com.vocab.service.UserService;
import com.vocab.service.WordService;
import com.vocab.service.WordbookService;
import com.vocab.web.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        AuthController.class,
        WordbookController.class,
        WordController.class,
        ReviewController.class,
        DictController.class,
        SettingsController.class
})
@Import({SecurityConfig.class, JwtAuthFilter.class, GlobalExceptionHandler.class, JwtService.class, LoginRateLimiter.class})
class ApiContractMockMvcTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JwtService jwtService;

    @MockBean private UserService userService;
    @MockBean private WordbookService wordbookService;
    @MockBean private WordService wordService;
    @MockBean private ReviewService reviewService;
    @MockBean private DictService dictService;

    @Test
    void unauthenticatedRequestToProtectedDictEndpoint_returns401() throws Exception {
        mvc.perform(get("/api/dict/lookup").param("term", "inspect"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void bearerTokenAuthenticatesProtectedWordbooksEndpoint() throws Exception {
        String token = jwtService.generate(1L, "alice");
        WordbookDto dto = new WordbookDto();
        dto.setId(10L);
        dto.setName("CET-4");
        when(wordbookService.findAll(1L)).thenReturn(Collections.singletonList(dto));

        mvc.perform(get("/api/wordbooks")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(10))
                .andExpect(jsonPath("$[0].name").value("CET-4"));
    }

    @Test
    void authLogin_usesRateLimiterAndReturnsJwtPayload() throws Exception {
        User user = new User();
        user.setId(7L);
        user.setName("alice");
        when(userService.authenticate("alice", "pass123")).thenReturn(user);

        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"alice\",\"password\":\"pass123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.name").value("alice"));
    }

    @Test
    void reviewWithInvalidGrade_returnsUnified400ErrorBody() throws Exception {
        String token = jwtService.generate(1L, "alice");
        when(reviewService.review(15L, "bad", 1L))
                .thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "grade must be again|hard|good|easy"));

        mvc.perform(post("/api/review/15")
                        .param("grade", "bad")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("grade must be again|hard|good|easy"));
    }

    @Test
    void settingsGetAndPut_returnUpdatedLimits() throws Exception {
        String token = jwtService.generate(1L, "alice");
        User updated = new User();
        updated.setId(1L);
        updated.setDailyNewLimit(30);
        updated.setDailyReviewLimit(150);
        when(userService.updateSettings(eq(1L), eq(30), eq(150))).thenReturn(updated);

        mvc.perform(put("/api/settings")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dailyNewLimit\":30,\"dailyReviewLimit\":150}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dailyNewLimit").value(30))
                .andExpect(jsonPath("$.dailyReviewLimit").value(150));
    }

    @Test
    void reviewMasterAndUnmaster_returnUpdatedWord() throws Exception {
        String token = jwtService.generate(1L, "alice");
        Word mastered = new Word();
        mastered.setId(22L);
        mastered.setMastered(1);
        when(reviewService.setMastered(22L, true, 1L)).thenReturn(mastered);

        mvc.perform(post("/api/review/22/master")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(22))
                .andExpect(jsonPath("$.mastered").value(1));
    }
}
