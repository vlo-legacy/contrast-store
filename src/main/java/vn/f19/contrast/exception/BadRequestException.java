package vn.f19.contrast.exception;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class BadRequestException extends RuntimeException {

    private int code;
    private String message;
    private Object data;

    public BadRequestException(String message) {
        this.code = 400;
        this.message = message;
        this.data = null;
    }

    public BadRequestException(int code, String message) {
        this.code = code;
        this.message = message;
        this.data = null;
    }
} 