package com.firstmyapp.userdata.auth;

import com.firstmyapp.userdata.auth.AuthExceptions.EmailAlreadyRegisteredException;
import com.firstmyapp.userdata.auth.AuthExceptions.InvalidCredentialsException;
import com.firstmyapp.userdata.auth.AuthDtos.SignInRequest;
import com.firstmyapp.userdata.auth.AuthDtos.SignInResponse;
import com.firstmyapp.userdata.auth.AuthDtos.SignUpRequest;
import com.firstmyapp.userdata.auth.AuthDtos.UserResponse;
import com.firstmyapp.userdata.user.UserAccount;
import com.firstmyapp.userdata.user.UserAccountRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService {

	private final UserAccountRepository users;
	private final PasswordEncoder passwordEncoder;
	private final AuthenticationManager authenticationManager;
	private final JwtService jwtService;

	public AuthService(
			UserAccountRepository users,
			PasswordEncoder passwordEncoder,
			AuthenticationManager authenticationManager,
			JwtService jwtService) {
		this.users = users;
		this.passwordEncoder = passwordEncoder;
		this.authenticationManager = authenticationManager;
		this.jwtService = jwtService;
	}

	@Transactional
	public UserResponse signUp(SignUpRequest request) {
		String email = normalizeEmail(request.email());
		if (users.existsByEmail(email)) {
			throw new EmailAlreadyRegisteredException();
		}

		UserAccount user = new UserAccount(
				request.name().trim(),
				email,
				passwordEncoder.encode(request.password()));
		try {
			return UserResponse.from(users.saveAndFlush(user));
		}
		catch (DataIntegrityViolationException exception) {
			throw new EmailAlreadyRegisteredException();
		}
	}

	@Transactional(readOnly = true)
	public SignInResponse signIn(SignInRequest request) {
		String email = normalizeEmail(request.email());
		try {
			authenticationManager.authenticate(
					new UsernamePasswordAuthenticationToken(email, request.password()));
		}
		catch (AuthenticationException exception) {
			throw new InvalidCredentialsException();
		}

		UserAccount user = users.findByEmail(email)
				.orElseThrow(InvalidCredentialsException::new);
		return new SignInResponse(jwtService.createToken(user));
	}

	@Transactional(readOnly = true)
	public UserResponse getCurrentUser(String email) {
		return users.findByEmail(email)
				.map(UserResponse::from)
				.orElseThrow(() -> new InvalidCredentialsException());
	}

	private static String normalizeEmail(String email) {
		return email.trim().toLowerCase(Locale.ROOT);
	}
}
