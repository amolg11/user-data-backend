package com.firstmyapp.userdata.auth;

import com.firstmyapp.userdata.auth.AuthExceptions.EmailAlreadyRegisteredException;
import com.firstmyapp.userdata.auth.AuthExceptions.InvalidCredentialsException;
import com.firstmyapp.userdata.auth.AuthDtos.ApiError;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class AuthExceptionHandler {

	@ExceptionHandler(EmailAlreadyRegisteredException.class)
	public ResponseEntity<ApiError> handleDuplicateEmail(EmailAlreadyRegisteredException exception) {
		return ResponseEntity.status(HttpStatus.CONFLICT)
				.body(new ApiError(exception.getMessage(), "EMAIL_ALREADY_EXISTS"));
	}

	@ExceptionHandler(InvalidCredentialsException.class)
	public ResponseEntity<ApiError> handleInvalidCredentials(InvalidCredentialsException exception) {
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
				.body(new ApiError(exception.getMessage(), "INVALID_CREDENTIALS"));
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException exception) {
		String message = exception.getBindingResult().getFieldErrors().stream()
				.findFirst()
				.map(error -> error.getDefaultMessage())
				.orElse("Request validation failed.");
		return ResponseEntity.badRequest().body(new ApiError(message, "VALIDATION_FAILED"));
	}
}
