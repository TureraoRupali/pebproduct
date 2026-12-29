package com.harborline.carelink.common;

import org.springframework.http.HttpStatus;

import java.util.List;

public class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final String typeSlug;
    private final String title;
    private final List<Issue> issues;

    public ApiException(HttpStatus status, String typeSlug, String title, String detail) {
        this(status, typeSlug, title, detail, List.of());
    }

    public ApiException(HttpStatus status, String typeSlug, String title, String detail, List<Issue> issues) {
        super(detail);
        this.status = status;
        this.typeSlug = typeSlug;
        this.title = title;
        this.issues = issues;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getTypeSlug() {
        return typeSlug;
    }

    public String getTitle() {
        return title;
    }

    public List<Issue> getIssues() {
        return issues;
    }

    public static ApiException validation(String detail, List<Issue> issues) {
        return new ApiException(HttpStatus.BAD_REQUEST, "validation", "Validation failed", detail, issues);
    }

    public static ApiException badRequest(String detail) {
        return new ApiException(HttpStatus.BAD_REQUEST, "bad-request", "Bad request", detail);
    }

    public static ApiException notFound(String detail) {
        return new ApiException(HttpStatus.NOT_FOUND, "not-found", "Not found", detail);
    }

    public static ApiException conflict(String detail) {
        return new ApiException(HttpStatus.CONFLICT, "conflict", "Conflict", detail);
    }

    public static ApiException forbidden(String detail) {
        return new ApiException(HttpStatus.FORBIDDEN, "forbidden", "Forbidden", detail);
    }

    public static ApiException fhirReference(String detail) {
        return new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "fhir-reference", "Missing reference", detail);
    }

    public static ApiException ehrUnavailable(String detail) {
        return new ApiException(HttpStatus.BAD_GATEWAY, "ehr-unavailable", "EHR unavailable", detail);
    }

    public record Issue(String severity, String code, String expression) {
    }
}
