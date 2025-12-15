package com.timemanager.backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;

import com.timemanager.backend.auth.AuthController;
import com.timemanager.backend.auth.AuthenticationService;
import com.timemanager.backend.auth.JwtUtil;

@WebMvcTest(AuthController.class)
class TimeManagerApplicationTests {

	@MockBean
	private AuthenticationService authenticationService;
	@MockBean
	private JwtUtil jwtUtil;

	@Test
	void contextLoads() {
	}

}
