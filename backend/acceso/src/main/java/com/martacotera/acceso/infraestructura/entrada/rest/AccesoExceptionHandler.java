package com.martacotera.acceso.infraestructura.entrada.rest;

import com.martacotera.acceso.dominio.InvalidCredentialsException;
import com.martacotera.acceso.dominio.InvalidUserException;
import com.martacotera.acceso.dominio.MailDeliveryException;
import com.martacotera.acceso.dominio.UserConflictException;
import com.martacotera.acceso.dominio.UserNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Errores de acceso en Problem Details: {@code code} para el programa y {@code detail} para la persona. */
@RestControllerAdvice(basePackageClasses = AuthenticationController.class)
class AccesoExceptionHandler {

    /** 422 y no 401: un 401 significa que la sesion ya no sirve, y aqui solo se escribio mal una clave. */
    @ExceptionHandler
    ProblemDetail credentials(InvalidCredentialsException e) {
        return problem(HttpStatus.UNPROCESSABLE_CONTENT, "INVALID_CREDENTIALS", e);
    }

    @ExceptionHandler
    ProblemDetail invalid(InvalidUserException e) {
        return problem(HttpStatus.UNPROCESSABLE_CONTENT, "INVALID_DATA", e);
    }

    @ExceptionHandler
    ProblemDetail mail(MailDeliveryException e) {
        return problem(HttpStatus.UNPROCESSABLE_CONTENT, "MAIL_NOT_SENT", e);
    }

    @ExceptionHandler
    ProblemDetail notFound(UserNotFoundException e) {
        return problem(HttpStatus.NOT_FOUND, "NOT_FOUND", e);
    }

    @ExceptionHandler
    ProblemDetail conflict(UserConflictException e) {
        return problem(HttpStatus.CONFLICT, "CONFLICT", e);
    }

    private static ProblemDetail problem(HttpStatus status, String code, RuntimeException e) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, e.getMessage());
        problem.setProperty("code", code);
        return problem;
    }
}
