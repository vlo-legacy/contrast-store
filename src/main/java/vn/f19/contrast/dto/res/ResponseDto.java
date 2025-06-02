package vn.f19.contrast.dto.res;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ResponseDto {

    private int code;
    private String msg;
    private Object data;

    public ResponseDto(Object data) {
        this.code = 200;
        this.msg = "OK";
        this.data = data;
    }

    public ResponseDto(int code,String msg) {
        this.code = code;
        this.msg = msg;
        this.data = null;
    }
}
