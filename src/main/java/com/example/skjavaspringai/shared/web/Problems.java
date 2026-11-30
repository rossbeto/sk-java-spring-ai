package com.example.skjavaspringai.shared.web;

import java.net.URI;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

/**
 * RFC 9457 problem details with the service's type URIs. Spring's own errors (validation, 404, 405)
 * are problem details too ({@code spring.mvc.problemdetails.enabled=true}).
 */
public final class Problems {

  public static final String TYPE_BASE = "https://problems.example.com/";

  private Problems() {}

  public static ProblemDetail of(HttpStatus status, String title, String type, Exception cause) {
    ProblemDetail problem =
        ProblemDetail.forStatusAndDetail(status, String.valueOf(cause.getMessage()));
    problem.setTitle(title);
    problem.setType(URI.create(TYPE_BASE + type));
    return problem;
  }
}
