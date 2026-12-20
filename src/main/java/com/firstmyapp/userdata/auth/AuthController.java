package com.firstmyapp.userdata.auth;

import com.firstmyapp.userdata.auth.AuthDtos.SignInRequest;
import com.firstmyapp.userdata.auth.AuthDtos.SignInResponse;
import com.firstmyapp.userdata.auth.AuthDtos.SignUpRequest;
import com.firstmyapp.userdata.auth.AuthDtos.UserResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/firstmyapp/auth")
public class AuthController {

	private final AuthService authService;

	public AuthController(AuthService authService) {
		this.authService = authService;
	}

	@PostMapping("/signup")
	@ResponseStatus(HttpStatus.CREATED)
	public UserResponse signUp(@Valid @RequestBody SignUpRequest request) {
		return authService.signUp(request);
	}

	@PostMapping("/signin")
	public SignInResponse signIn(@Valid @RequestBody SignInRequest request) {
		return authService.signIn(request);
	}

	@GetMapping("/me")
	public UserResponse getCurrentUser(@AuthenticationPrincipal Jwt jwt) {
		return authService.getCurrentUser(jwt.getSubject());
	}
}
