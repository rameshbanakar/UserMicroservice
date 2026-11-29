package com.example.user.Exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handlingMethodArgumentNotValid(MethodArgumentNotValidException ex){
         ProblemDetail problemDetail=ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,"Some Details not found");
         Map<String,String> error=new HashMap<>();
         ex.getBindingResult().getFieldErrors().forEach(fieldError -> {
             error.put(fieldError.getField(), fieldError.getDefaultMessage());
         });
         problemDetail.setProperty("errors",error);
         return problemDetail;
    }
}
