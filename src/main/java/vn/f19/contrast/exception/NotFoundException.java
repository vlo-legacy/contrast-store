package vn.f19.contrast.exception;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class NotFoundException extends RuntimeException {

    private int code;
    private String message;
    private Object data;

    public NotFoundException(String message) {
        this.code = 404;
        this.message = message;
        this.data = null;
    }

    public NotFoundException(int code, String message) {
        this.code = code;
        this.message = message;
        this.data = null;
    }
} 