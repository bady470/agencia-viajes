package com.martacotera.encomiendas.infraestructura.entrada.rest;

import com.martacotera.encomiendas.dominio.InvalidParcelException;
import com.martacotera.encomiendas.dominio.ParcelConflictException;
import com.martacotera.encomiendas.dominio.ParcelNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Errores de encomiendas en Problem Details: {@code code} para el programa y {@code detail} para la persona. */
@RestControllerAdvice(basePackageClasses = ParcelController.class)
class EncomiendasExceptionHandler {

    @ExceptionHandler
    ProblemDetail invalid(InvalidParcelException e) {
        return problem(HttpStatus.UNPROCESSABLE_CONTENT, "INVALID_DATA", e);
    }

    @ExceptionHandler
    ProblemDetail notFound(ParcelNotFoundException e) {
        return problem(HttpStatus.NOT_FOUND, "NOT_FOUND", e);
    }

    @ExceptionHandler
    ProblemDetail conflict(ParcelConflictException e) {
        return problem(HttpStatus.CONFLICT, "CONFLICT", e);
    }

    private static ProblemDetail problem(HttpStatus status, String code, RuntimeException e) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, e.getMessage());
        problem.setProperty("code", code);
        return problem;
    }
}
