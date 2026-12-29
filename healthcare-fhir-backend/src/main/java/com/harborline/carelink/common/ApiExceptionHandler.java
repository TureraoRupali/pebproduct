package com.harborline.carelink.common;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.util.List;

@RestControllerAdvice(basePackages = "com.harborline.carelink")
public class ApiExceptionHandler {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ProblemDetail> handleApi(ApiException ex, HttpServletRequest request) {
        return problem(ex.getStatus(), ex.getTypeSlug(), ex.getTitle(), ex.getMessage(), request, ex.getIssues());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleBeanValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<ApiException.Issue> issues = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> new ApiException.Issue("error", "required", error.getField()))
                .toList();
        String detail = issues.isEmpty() ? "Request validation failed" : issues.getFirst().expression() + " is invalid";
        return problem(HttpStatus.BAD_REQUEST, "validation", "Validation failed", detail, request, issues);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemDetail> handleUnreadable(HttpMessageNotReadableException ex, HttpServletRequest request) {
        return problem(HttpStatus.BAD_REQUEST, "bad-request", "Bad request", "Malformed JSON", request, List.of());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ProblemDetail> handleDenied(AccessDeniedException ex, HttpServletRequest request) {
        return problem(HttpStatus.FORBIDDEN, "forbidden", "Forbidden", "Role or SMART scope does not allow the action", request, List.of());
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ProblemDetail> handleAuth(AuthenticationException ex, HttpServletRequest request) {
        return problem(HttpStatus.UNAUTHORIZED, "unauthorized", "Unauthorized", "Missing or expired token", request, List.of());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleOther(Exception ex, HttpServletRequest request) {
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "internal", "Internal error", "The request could not be completed", request, List.of());
    }

    private ResponseEntity<ProblemDetail> problem(
            HttpStatus status,
            String slug,
            String title,
            String detail,
            HttpServletRequest request,
            List<ApiException.Issue> issues) {
        ProblemDetail body = ProblemDetail.forStatusAndDetail(status, detail);
        body.setTitle(title);
        body.setType(URI.create("https://fhir.harborline.example/problems/" + slug));
        body.setInstance(URI.create(request.getRequestURI()));
        body.setProperty("correlationId", MDC.get(CorrelationIdFilter.MDC_KEY));
        if (issues != null && !issues.isEmpty()) {
            body.setProperty("issues", issues);
        }
        return ResponseEntity.status(status).contentType(MediaType.APPLICATION_PROBLEM_JSON).body(body);
    }
}
