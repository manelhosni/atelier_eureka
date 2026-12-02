package esprit.canditature.exception;

import feign.FeignException;
import feign.RetryableException;
import feign.codec.DecodeException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleNotFound(ResourceNotFoundException exception) {
        return problem(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(FeignException.NotFound.class)
    public ResponseEntity<ProblemDetail> handleRemoteNotFound(FeignException.NotFound exception) {
        return problem(HttpStatus.NOT_FOUND, "Candidate or job was not found in its service.");
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ProblemDetail> handleConflict(ConflictException exception) {
        return problem(HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ProblemDetail> handleIntegrityViolation(DataIntegrityViolationException exception) {
        return problem(HttpStatus.CONFLICT, "An application already exists for this candidate and job.");
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ProblemDetail> handleBadRequest(BadRequestException exception) {
        return problem(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleInvalidRequest(MethodArgumentNotValidException exception) {
        String detail = exception.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .orElse("Request validation failed.");
        return problem(HttpStatus.BAD_REQUEST, detail);
    }

    @ExceptionHandler(DecodeException.class)
    public ResponseEntity<ProblemDetail> handleDecode(DecodeException exception) {
        return problem(HttpStatus.BAD_GATEWAY, "A remote service returned an unreadable response.");
    }

    @ExceptionHandler(RetryableException.class)
    public ResponseEntity<ProblemDetail> handleUnavailable(RetryableException exception) {
        return problem(HttpStatus.SERVICE_UNAVAILABLE, "A required remote service is unavailable.");
    }

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<ProblemDetail> handleRemoteFailure(FeignException exception) {
        return problem(HttpStatus.SERVICE_UNAVAILABLE, "A required remote service could not be reached.");
    }

    private ResponseEntity<ProblemDetail> problem(HttpStatus status, String detail) {
        ProblemDetail body = ProblemDetail.forStatusAndDetail(status, detail);
        return ResponseEntity.status(status).body(body);
    }
}
