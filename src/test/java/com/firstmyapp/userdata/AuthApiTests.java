package com.firstmyapp.userdata;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthApiTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Test
	void signupSigninAndGetDetailsWithJwt() throws Exception {
		String email = "test-" + System.nanoTime() + "@example.com";
		String signupJson = objectMapper.writeValueAsString(
				new SignupBody("Test User", email, "password123"));

		mockMvc.perform(post("/firstmyapp/auth/signup")
						.contentType(MediaType.APPLICATION_JSON)
						.content(signupJson))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.email").value(email))
				.andExpect(jsonPath("$.id").isNotEmpty())
				.andExpect(jsonPath("$.createdAt").isNotEmpty());

		String signinJson = objectMapper.writeValueAsString(
				new SigninBody(email, "password123"));
		String response = mockMvc.perform(post("/firstmyapp/auth/signin")
						.contentType(MediaType.APPLICATION_JSON)
						.content(signinJson))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.accessToken").isNotEmpty())
				.andReturn()
				.getResponse()
				.getContentAsString();
		JsonNode signinResponse = objectMapper.readTree(response);

		mockMvc.perform(get("/firstmyapp/auth/me")
						.header("Authorization", "Bearer " + signinResponse.get("accessToken").asText()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Test User"))
				.andExpect(jsonPath("$.email").value(email));
	}

	@Test
	void userDetailsRequiresValidJwt() throws Exception {
		mockMvc.perform(get("/firstmyapp/auth/me"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
	}

	@Test
	void signinRejectsIncorrectPassword() throws Exception {
		String email = "wrong-password-" + System.nanoTime() + "@example.com";
		String signupJson = objectMapper.writeValueAsString(
				new SignupBody("Test User", email, "password123"));
		mockMvc.perform(post("/firstmyapp/auth/signup")
						.contentType(MediaType.APPLICATION_JSON)
						.content(signupJson))
				.andExpect(status().isCreated());

		String signinJson = objectMapper.writeValueAsString(
				new SigninBody(email, "incorrect-password"));
		mockMvc.perform(post("/firstmyapp/auth/signin")
						.contentType(MediaType.APPLICATION_JSON)
						.content(signinJson))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"));
	}

	@Test
	void duplicateEmailIsRejected() throws Exception {
		String email = "duplicate-" + System.nanoTime() + "@example.com";
		String signupJson = objectMapper.writeValueAsString(
				new SignupBody("Test User", email, "password123"));
		mockMvc.perform(post("/firstmyapp/auth/signup")
						.contentType(MediaType.APPLICATION_JSON)
						.content(signupJson))
				.andExpect(status().isCreated());

		mockMvc.perform(post("/firstmyapp/auth/signup")
						.contentType(MediaType.APPLICATION_JSON)
						.content(signupJson))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.code").value("EMAIL_ALREADY_EXISTS"));
	}

	private record SignupBody(String name, String email, String password) {
	}

	private record SigninBody(String email, String password) {
	}
}
