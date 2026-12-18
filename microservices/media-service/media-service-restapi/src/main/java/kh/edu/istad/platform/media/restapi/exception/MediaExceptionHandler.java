package kh.edu.istad.platform.media.restapi.exception;


import kh.edu.istad.platform.media.domain.exception.MediaDomainException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class MediaExceptionHandler {

    @ExceptionHandler(MediaDomainException.class)
    public ProblemDetail handleMediaDomainException(MediaDomainException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problem.setTitle("Media Domain Error");
        return problem;
    }
}