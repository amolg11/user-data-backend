package com.firstmyapp.userdata.auth;

import com.firstmyapp.userdata.user.UserAccount;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public final class AuthDtos {

	private AuthDtos() {
	}

	public record SignUpRequest(
			@NotBlank @Size(min = 2, max = 100) String name,
			@NotBlank @Email @Size(max = 254) String email,
			@NotBlank @Size(min = 6, max = 72) String password) {
	}

	public record SignInRequest(
			@NotBlank @Email @Size(max = 254) String email,
			@NotBlank @Size(max = 72) String password) {
	}

	public record SignInResponse(String accessToken) {
	}

	public record UserResponse(String id, String name, String email, Instant createdAt) {

		public static UserResponse from(UserAccount user) {
			return new UserResponse(
					user.getId().toString(),
					user.getName(),
					user.getEmail(),
					user.getCreatedAt());
		}
	}

	public record ApiError(String message, String code) {
	}
}
