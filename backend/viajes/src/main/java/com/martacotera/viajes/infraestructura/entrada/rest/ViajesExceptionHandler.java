package com.martacotera.viajes.infraestructura.entrada.rest;

import com.martacotera.viajes.dominio.InvalidTripException;
import com.martacotera.viajes.dominio.TripConflictException;
import com.martacotera.viajes.dominio.TripNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Errores de viajes en Problem Details: {@code code} para el programa y {@code detail} para la persona. */
@RestControllerAdvice(basePackageClasses = TripController.class)
class ViajesExceptionHandler {

    @ExceptionHandler
    ProblemDetail invalid(InvalidTripException e) {
        return problem(HttpStatus.UNPROCESSABLE_CONTENT, "INVALID_DATA", e);
    }

    @ExceptionHandler
    ProblemDetail notFound(TripNotFoundException e) {
        return problem(HttpStatus.NOT_FOUND, "NOT_FOUND", e);
    }

    @ExceptionHandler
    ProblemDetail conflict(TripConflictException e) {
        return problem(HttpStatus.CONFLICT, "CONFLICT", e);
    }

    private static ProblemDetail problem(HttpStatus status, String code, RuntimeException e) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, e.getMessage());
        problem.setProperty("code", code);
        return problem;
    }
}
