package com.socialactivityplanner.community_service.exception;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Turns every error into a ProblemDetail with a stable {@code code}. See docs/error-handling.md.
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

  /** PostgreSQL's error code for "breaks a UNIQUE constraint", i.e. duplicate data. */
  private static final String UNIQUE_VIOLATION = "23505";

  // --- Our own errors: each exception carries its status, title and code ---

  @ExceptionHandler(ApiException.class)
  public ProblemDetail handleApiException(ApiException ex) {
    log.warn("{}: {}", ex.getCode(), ex.getMessage());
    return problem(ex.getStatus(), ex.getTitle(), ex.getCode(), ex.getMessage());
  }

  // --- 409: two requests both passed the "already exists" check and the database rejected one ---

  @ExceptionHandler(DataIntegrityViolationException.class)
  public ProblemDetail handleDataIntegrity(DataIntegrityViolationException ex) {
    if (ex.getCause() instanceof ConstraintViolationException violation
        && UNIQUE_VIOLATION.equals(violation.getSQLState())) {
      return handleApiException(toApiException(violation.getConstraintName()));
    }
    return handleGeneralError(ex);
  }

  /** Same answer as the check in the service, so callers cannot tell which one caught it. */
  private static ApiException toApiException(String constraint) {
    return switch (constraint) {
      case "users_email_key" ->
          new DuplicateResourceException(ErrorCode.EMAIL_TAKEN, "Email already in use");
      case "users_username_key" ->
          new DuplicateResourceException(ErrorCode.USERNAME_TAKEN, "Username already taken");
      case "group_member_pkey" ->
          new AlreadyMemberException("User is already a member of this group");
      case null, default ->
          new DuplicateResourceException(ErrorCode.DUPLICATE_RESOURCE, "Resource already exists");
    };
  }

  // --- 401 / 403 from Spring Security: hand back to its filter, which knows who is logged in ---

  @ExceptionHandler({AccessDeniedException.class, AuthenticationException.class})
  public void rethrowSecurityException(RuntimeException ex) {
    throw ex;
  }

  // --- 400: validation errors (@Valid) ---

  @Override
  protected ResponseEntity<Object> handleMethodArgumentNotValid(
      MethodArgumentNotValidException ex,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    Map<String, String> fieldErrors = new HashMap<>();
    ex.getBindingResult()
        .getFieldErrors()
        .forEach(error -> fieldErrors.put(error.getField(), error.getDefaultMessage()));

    ProblemDetail problem =
        problem(
            HttpStatus.BAD_REQUEST,
            "Invalid Request Content",
            ErrorCode.VALIDATION_FAILED,
            "Validation failed");
    problem.setProperty("errors", fieldErrors);
    return ResponseEntity.badRequest().body(problem);
  }

  // --- Errors raised by Spring MVC itself (broken JSON, wrong method...): add our fields ---

  @Override
  protected ResponseEntity<Object> createResponseEntity(
      Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
    if (body instanceof ProblemDetail problem) {
      addFields(
          problem,
          status.is5xxServerError() ? ErrorCode.INTERNAL_ERROR : ErrorCode.INVALID_REQUEST);
    }
    return super.createResponseEntity(body, headers, status, request);
  }

  // --- 500: everything else is a bug; log it and hide the details ---

  @ExceptionHandler(Exception.class)
  public ProblemDetail handleGeneralError(Exception ex) {
    log.error("Unhandled internal server error", ex);
    return problem(
        HttpStatus.INTERNAL_SERVER_ERROR,
        "Internal Server Error",
        ErrorCode.INTERNAL_ERROR,
        "An unexpected error occurred. Please contact support.");
  }

  private static ProblemDetail problem(
      HttpStatus status, String title, ErrorCode code, String detail) {
    ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
    problem.setTitle(title);
    addFields(problem, code);
    return problem;
  }

  private static void addFields(ProblemDetail problem, ErrorCode code) {
    problem.setProperty("code", code);
    problem.setProperty("timestamp", Instant.now());
  }
}
