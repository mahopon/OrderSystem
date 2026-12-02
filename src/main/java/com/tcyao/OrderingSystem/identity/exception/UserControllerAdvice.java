package com.tcyao.OrderingSystem.identity.exception;

import com.tcyao.OrderingSystem.identity.controller.UserController;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = UserController.class)
public class UserControllerAdvice {


    @ExceptionHandler(UserEmailExistsException.class)
    public ProblemDetail handleExistingEmail(UserEmailExistsException e) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
        detail.setTitle("Email already exists");
        return detail;
    }
    @ExceptionHandler(UsernameNotFoundException.class)
    public ProblemDetail handleNoSuchElement(UsernameNotFoundException e) {
        return loginFailed();
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ProblemDetail handleBadCredentials(BadCredentialsException e) {
        return loginFailed();
    }

    /**
     * Returns the same response for "email not registered" and "wrong password"
     * so the endpoint cannot be used to enumerate valid emails (brute force).
     */
    private ProblemDetail loginFailed() {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Invalid email or password");
        detail.setTitle("Login failed");
        return detail;
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGeneral(Exception e) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred");
        detail.setTitle("Internal Server Error");
        return detail;
    }
}
