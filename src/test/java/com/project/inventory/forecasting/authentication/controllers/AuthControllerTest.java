package com.project.inventory.forecasting.authentication.controllers;

import com.project.inventory.forecasting.auditing.services.LogService;
import com.project.inventory.forecasting.authentication.enums.UserRole;
import com.project.inventory.forecasting.authentication.models.UserBean;
import com.project.inventory.forecasting.authentication.models.dtos.LoginRequest;
import com.project.inventory.forecasting.authentication.models.dtos.LoginResponse;
import com.project.inventory.forecasting.authentication.models.dtos.RegisterRequest;
import com.project.inventory.forecasting.authentication.services.JwtBlacklistService;
import com.project.inventory.forecasting.authentication.services.UserService;
import com.project.inventory.forecasting.authentication.utils.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class AuthControllerTest {

	@Mock
	private UserService userService;

	@Mock
	private JwtUtils jwtUtils;

	@Mock
	private JwtBlacklistService jwtBlacklistService;

	@Mock
	private LogService logService;

	@Mock
	private HttpServletRequest httpServletRequest;

	@InjectMocks
	private AuthController fixture;

	@BeforeEach
	void setUp() {
		MockitoAnnotations.openMocks(this);
	}

	@Test
	void testRegister_success() {
		RegisterRequest request = RegisterRequest.builder()
				.username("john")
				.email("john@example.com")
				.password("secret")
				.role(UserRole.ADMIN)
				.build();

		ResponseEntity<?> result = fixture.register(request);

		assertEquals(HttpStatus.CREATED, result.getStatusCode());
		Map<?,?> body = (Map<?,?>) result.getBody();
		assertEquals("User registered successfully", body.get("message"));
		verify(userService, times(1)).registerUser(eq("john"), eq("john@example.com"), eq("secret"), eq(UserRole.ADMIN));
		verify(logService, times(1)).createAndSaveLog(isNull(), eq("USER_REGISTERED"), eq("/api/auth/register"), contains("john"));
	}

	@Test
	void testRegister_badRequest() {
		RegisterRequest request = RegisterRequest.builder().username("dup").email("e@e.com").password("p").role(UserRole.USER).build();
		doThrow(new IllegalArgumentException("exists")).when(userService).registerUser(anyString(), anyString(), anyString(), any());

		ResponseEntity<?> result = fixture.register(request);

		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
		verify(userService, times(1)).registerUser(anyString(), anyString(), anyString(), any());
	}

	@Test
	void testLogin_success() {
		LoginRequest request = LoginRequest.builder().username("jane").password("pw").build();
		UserBean user = UserBean.builder().id("u-1").username("jane").password("hashed").role(UserRole.USER).build();
		when(userService.findByUsername("jane")).thenReturn(Optional.of(user));
		when(userService.checkPassword("pw", "hashed")).thenReturn(true);
		when(jwtUtils.generateToken(user)).thenReturn("jwt-token");

		ResponseEntity<?> result = fixture.login(request);

		assertEquals(HttpStatus.OK, result.getStatusCode());
		LoginResponse body = (LoginResponse) result.getBody();
		assertEquals("jwt-token", body.getToken());
		assertEquals("jane", body.getUsername());
		assertEquals(UserRole.USER, body.getRole());
		verify(logService, times(1)).createAndSaveLog(eq("u-1"), eq("USER_LOGIN"), eq("/api/auth/login"), contains("jane"));
	}

	@Test
	void testLogin_invalidCredentials_returnsUnauthorized() {
		LoginRequest request = LoginRequest.builder().username("ghost").password("pw").build();
		when(userService.findByUsername("ghost")).thenReturn(Optional.empty());

		ResponseEntity<?> result = fixture.login(request);

		assertEquals(HttpStatus.UNAUTHORIZED, result.getStatusCode());
		LoginResponse body = (LoginResponse) result.getBody();
		assertEquals("Invalid username or password for username: ghost", body.getError());
	}

	@Test
	void testLogout_success() {
		String token = "abc.def.ghi";
		when(httpServletRequest.getHeader("Authorization")).thenReturn("Bearer " + token);
		when(jwtUtils.validateToken(token)).thenReturn(true);
		when(jwtUtils.getExpirationMillis(token)).thenReturn(123456789L);
		when(jwtUtils.getUsernameFromToken(token)).thenReturn("jane");
		UserBean user = UserBean.builder().id("u-1").username("jane").build();
		when(userService.findByUsername("jane")).thenReturn(Optional.of(user));

		ResponseEntity<?> result = fixture.logout(httpServletRequest);

		assertEquals(HttpStatus.OK, result.getStatusCode());
		verify(jwtBlacklistService, times(1)).blacklistToken(eq(token), eq(123456789L));
		verify(logService, times(1)).createAndSaveLog(eq("u-1"), eq("USER_LOGOUT"), eq("/api/auth/logout"), anyString());
	}

	@Test
	void testLogout_missingToken_returnsBadRequest() {
		when(httpServletRequest.getHeader("Authorization")).thenReturn(null);

		ResponseEntity<?> result = fixture.logout(httpServletRequest);

		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
	}

	@Test
	void testLogout_invalidToken_returnsBadRequest() {
		when(httpServletRequest.getHeader("Authorization")).thenReturn("Bearer bad");
		when(jwtUtils.validateToken("bad")).thenReturn(false);

		ResponseEntity<?> result = fixture.logout(httpServletRequest);

		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
		verify(jwtUtils, times(1)).validateToken("bad");
	}
}
