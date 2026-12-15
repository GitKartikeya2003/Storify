package com.example.Drive_Service.exception;


import com.example.Drive_Service.dtos.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    ResponseEntity<ApiError> notFound(ResourceNotFoundException e, HttpServletRequest request) {

        return error(HttpStatus.NOT_FOUND, e.getMessage(), request);
    }


    private ResponseEntity<ApiError> error(HttpStatus status, String mssg, HttpServletRequest request) {

        return ResponseEntity.status(status).body(
                new ApiError(Instant.now(), status.value(), status.getReasonPhrase(), mssg, request.getRequestURI()));
    }

}
