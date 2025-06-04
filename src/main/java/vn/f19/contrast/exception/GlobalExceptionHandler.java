package vn.f19.contrast.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import vn.f19.contrast.dto.res.ResponseDto;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ResponseDto> handleGlobalException(Exception ex, WebRequest request) {
        Map<String, Object> errorData = new HashMap<>();
        errorData.put("timestamp", new Date());
        errorData.put("path", request.getDescription(false));
        
        ResponseDto response = ResponseDto.error(
            HttpStatus.INTERNAL_SERVER_ERROR.value(),
            ex.getMessage() != null ? ex.getMessage() : "Internal Server Error"
        );
        response.setData(errorData);
        
        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }
    
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ResponseDto> handleNotFoundException(NotFoundException ex, WebRequest request) {
        Map<String, Object> errorData = new HashMap<>();
        errorData.put("timestamp", new Date());
        errorData.put("path", request.getDescription(false));
        
        ResponseDto response = ResponseDto.error(
            ex.getCode(),
            ex.getMessage() != null ? ex.getMessage() : "Not Found"
        );
        response.setData(errorData);
        
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }
    
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ResponseDto> handleBadRequestException(BadRequestException ex, WebRequest request) {
        Map<String, Object> errorData = new HashMap<>();
        errorData.put("timestamp", new Date());
        errorData.put("path", request.getDescription(false));
        
        ResponseDto response = ResponseDto.error(
            ex.getCode(),
            ex.getMessage() != null ? ex.getMessage() : "Bad Request"
        );
        response.setData(errorData);
        
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }
} 