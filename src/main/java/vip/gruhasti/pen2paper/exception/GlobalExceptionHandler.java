package vip.gruhasti.pen2paper.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

/**
 * Narrowly scoped: only converts container-level multipart-size violations into a clean 4xx
 * JSON response. Without this, exceeding {@code spring.servlet.multipart.max-request-size}
 * (the hard ceiling above any app-level size check, e.g. email header image uploads) causes
 * Tomcat to reset the connection before a response can be written, which surfaces to the
 * client as a bare connection failure instead of an HTTP error. Everything else (including
 * {@link org.springframework.web.server.ResponseStatusException}) is left to Spring's default
 * handling, which already behaves correctly.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ProblemDetail handleMaxUploadSizeExceeded(MaxUploadSizeExceededException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "The uploaded file is too large");
    }
}
