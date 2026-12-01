package com.smartxerox.shop.exception;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
@RestControllerAdvice
public class GlobalExceptionHandler {
 @ExceptionHandler(ShopNotFoundException.class) ResponseEntity<ApiError> notFound(ShopNotFoundException e){return error(HttpStatus.NOT_FOUND,e.getMessage(),Map.of());}
 @ExceptionHandler(MethodArgumentNotValidException.class) ResponseEntity<ApiError> validation(MethodArgumentNotValidException e){
  Map<String,String> fields=new LinkedHashMap<>();e.getBindingResult().getFieldErrors().forEach(x->fields.putIfAbsent(x.getField(),x.getDefaultMessage()));
  return error(HttpStatus.BAD_REQUEST,"Validation failed",fields);
 }
 @ExceptionHandler(IllegalArgumentException.class) ResponseEntity<ApiError> badRequest(IllegalArgumentException e){return error(HttpStatus.BAD_REQUEST,e.getMessage(),Map.of());}
 @ExceptionHandler(DataIntegrityViolationException.class) ResponseEntity<ApiError> conflict(DataIntegrityViolationException e){return error(HttpStatus.CONFLICT,"A conflicting record exists.",Map.of());}
 @ExceptionHandler(Exception.class) ResponseEntity<ApiError> unexpected(Exception e){return error(HttpStatus.INTERNAL_SERVER_ERROR,"Unexpected server error.",Map.of());}
 private ResponseEntity<ApiError> error(HttpStatus s,String m,Map<String,String> f){return ResponseEntity.status(s).body(new ApiError(Instant.now(),s.value(),s.getReasonPhrase(),m,f));}
}