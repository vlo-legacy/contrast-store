package vn.f19.contrast.exception;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import vn.f19.contrast.dto.res.ApiExceptionResponse;

@Slf4j
@RestControllerAdvice
public class GlobalControllerAdvice {

	@ExceptionHandler(HttpClientErrorException.class)
	public ResponseEntity<String> handleUnauthorized(HttpClientErrorException e) {
		log.error(e.getMessage());
		return ResponseEntity.status(e.getStatusCode()).body(e.getResponseBodyAsString());
	}

	@ExceptionHandler(MissingServletRequestPartException.class)
	public ResponseEntity<Object> handleMissingServletRequestPart(MissingServletRequestPartException ex) {
		log.error(ex.getMessage());
		ApiExceptionResponse exceptionResponse = new ApiExceptionResponse(0,
				"Thiếu trường: " + ex.getRequestPartName());
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(exceptionResponse);
	}

	@ExceptionHandler(MissingServletRequestParameterException.class)
	public ResponseEntity<Object> handleMissingParams(MissingServletRequestParameterException ex) {
		log.error(ex.getMessage());
		ApiExceptionResponse exceptionResponse = new ApiExceptionResponse(0, "Thiếu trường: " + ex.getParameterName());
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(exceptionResponse);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<Object> handleHttpMessageNotReadableException(HttpMessageNotReadableException ex) {
		log.error(ex.getMessage());
		ApiExceptionResponse exceptionResponse = new ApiExceptionResponse(0, ex.getMessage());
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(exceptionResponse);
	}

	@ExceptionHandler(NotFoundException.class)
	public ResponseEntity<Object> handleNotFoundException(NotFoundException ex) {
		log.error(ex.getMessage());
		ApiExceptionResponse exceptionResponse = new ApiExceptionResponse(0, StringUtils.defaultIfBlank(ex.getMessage(), "Không tìm thấy dữ liệu!"));
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(exceptionResponse);
	}

	@ExceptionHandler(ConstraintsException.class)
	public ResponseEntity<Object> handleConstrainsException(ConstraintsException ex) {
		log.error(ex.getMessage());
		ApiExceptionResponse exceptionResponse = new ApiExceptionResponse(0,
				StringUtils.defaultIfBlank(ex.getMessage(), "Lỗi kiểm tra dữ liệu!"));
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(exceptionResponse);
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<?> handleValidationException(MethodArgumentNotValidException ex) {
		String message = ex.getBindingResult().getFieldErrors().stream()
				.map(DefaultMessageSourceResolvable::getDefaultMessage).findFirst().orElse("Đầu vào không hợp lệ!!");
		ApiExceptionResponse exceptionResponse = new ApiExceptionResponse(0, message);
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(exceptionResponse);
	}

}
