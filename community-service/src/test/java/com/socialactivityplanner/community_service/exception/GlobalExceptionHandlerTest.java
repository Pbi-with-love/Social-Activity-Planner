package com.socialactivityplanner.community_service.exception;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.socialactivityplanner.community_service.dto.request.UserCreateRequest;
import com.socialactivityplanner.community_service.dto.request.UserUpdateRequest;
import jakarta.validation.Valid;
import java.sql.SQLException;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.access.ExceptionTranslationFilter;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

class GlobalExceptionHandlerTest {

  private final MockMvc mvc =
      MockMvcBuilders.standaloneSetup(new ThrowingController())
          .setControllerAdvice(new GlobalExceptionHandler())
          .addFilters(
              new ExceptionTranslationFilter(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
          .build();

  @AfterEach
  void clearLogin() {
    SecurityContextHolder.clearContext();
  }

  @Test
  void uniqueViolationIsConflictWithoutDatabaseDetails() throws Exception {
    mvc.perform(get("/duplicate"))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.code").value("EMAIL_TAKEN"))
        .andExpect(jsonPath("$.detail").value("Email already in use"))
        .andExpect(content().string(not(containsString("users_email_key"))));
  }

  @Test
  void otherConstraintViolationIsServerError() throws Exception {
    mvc.perform(get("/foreign-key")).andExpect(status().isInternalServerError());
  }

  @Test
  void invalidRequestIsBadRequestWithItsMessage() throws Exception {
    mvc.perform(get("/invalid"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("CANNOT_CHAT_WITH_SELF"))
        .andExpect(jsonPath("$.detail").value("not allowed"));
  }

  @Test
  void errorsFromSpringItselfCarryACodeToo() throws Exception {
    mvc.perform(post("/register").contentType(MediaType.APPLICATION_JSON).content("{"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("INVALID_REQUEST"))
        .andExpect(jsonPath("$.timestamp").exists());
  }

  @Test
  void validationNamesTheFieldInPlainWords() throws Exception {
    String longEmail = "a".repeat(60) + "@" + ("b".repeat(60) + ".").repeat(4) + "com";
    mvc.perform(
            post("/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body("a-b", longEmail, "ế".repeat(25))))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
        .andExpect(
            jsonPath("$.errors.userName").value("may only contain letters, digits and underscores"))
        .andExpect(jsonPath("$.errors.email").value("size must be between 0 and 255"))
        .andExpect(jsonPath("$.errors.password").value(containsString("72 bytes")));
  }

  @Test
  void emptyUserUpdateIsRejected() throws Exception {
    mvc.perform(patch("/user").contentType(MediaType.APPLICATION_JSON).content("{}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
  }

  @Test
  void illegalArgumentIsServerErrorWithoutItsMessage() throws Exception {
    mvc.perform(get("/bug"))
        .andExpect(status().isInternalServerError())
        .andExpect(jsonPath("$.code").value("INTERNAL_ERROR"))
        .andExpect(content().string(not(containsString("com.internal"))));
  }

  @Test
  void accessDeniedIsForbiddenWhenLoggedIn() throws Exception {
    login(UsernamePasswordAuthenticationToken.authenticated("alice", null, null));

    mvc.perform(get("/denied")).andExpect(status().isForbidden());
  }

  @Test
  void accessDeniedIsUnauthorizedWhenAnonymous() throws Exception {
    login(
        new AnonymousAuthenticationToken(
            "key", "anonymous", AuthorityUtils.createAuthorityList("ROLE_ANONYMOUS")));

    mvc.perform(get("/denied")).andExpect(status().isUnauthorized());
  }

  @Test
  void passwordLimitCountsBytesBecauseBcryptDoes() throws Exception {
    register("a".repeat(72), 200);
    register("ế".repeat(24), 200); // 24 characters, 72 bytes
    register("ế".repeat(25), 400); // 25 characters, 75 bytes
  }

  private void register(String password, int expectedStatus) throws Exception {
    mvc.perform(
            post("/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body("alice", "alice@example.com", password)))
        .andExpect(status().is(expectedStatus));
  }

  private static String body(String userName, String email, String password) {
    return """
    {"userName": "%s", "email": "%s", "password": "%s"}
    """
        .formatted(userName, email, password);
  }

  private static void login(Authentication authentication) {
    SecurityContextHolder.getContext().setAuthentication(authentication);
  }

  @RestController
  static class ThrowingController {
    @GetMapping("/duplicate")
    void duplicate() {
      throw violation("users_email_key", "23505");
    }

    @GetMapping("/foreign-key")
    void foreignKey() {
      throw violation("message_sender_id_fkey", "23503");
    }

    private static DataIntegrityViolationException violation(String constraint, String sqlState) {
      SQLException sql = new SQLException("violates " + constraint, sqlState);
      return new DataIntegrityViolationException(
          sql.getMessage(), new ConstraintViolationException(sql.getMessage(), sql, constraint));
    }

    @GetMapping("/invalid")
    void invalid() {
      throw new InvalidRequestException(ErrorCode.CANNOT_CHAT_WITH_SELF, "not allowed");
    }

    @GetMapping("/bug")
    void bug() {
      throw new IllegalArgumentException("No enum constant com.internal.Secret");
    }

    @GetMapping("/denied")
    void denied() {
      throw new AccessDeniedException("denied");
    }

    @PostMapping("/register")
    void register(@Valid @RequestBody UserCreateRequest request) {}

    @PatchMapping("/user")
    void updateUser(@Valid @RequestBody UserUpdateRequest request) {}
  }
}
