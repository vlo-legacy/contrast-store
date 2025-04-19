package vn.f19.contrast.exception;

public class BadRequestException extends RuntimeException {
 
    public BadRequestException(String message) {
        super(message);
    }
} 