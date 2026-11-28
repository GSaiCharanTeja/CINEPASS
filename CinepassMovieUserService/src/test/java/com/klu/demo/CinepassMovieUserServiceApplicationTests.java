package com.klu.demo;
import com.klu.demo.controller.AuthController;
import com.klu.demo.controller.UserController;
import com.klu.demo.dto.LoginRequest;
import com.klu.demo.dto.RegisterRequest;
import com.klu.demo.entity.User;
import com.klu.demo.repository.UserRepository;
import com.klu.demo.service.JwtService;
import com.klu.demo.service.UserService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CinepassAuthenticationTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private UserService userService;

    @InjectMocks
    private AuthController authController;

    private User user;

    private JwtService realJwtService;

    private UserController userController;

    @BeforeEach
    void setUp() {

        user = new User(
                "Sai",
                "sai@gmail.com",
                "encodedPassword",
                "USER"
        );

        user.setId(1L);

        realJwtService = new JwtService();

        userController = new UserController();
    }

    // =========================================
    // JWT SERVICE TESTS
    // =========================================

    @Test
    void testGenerateToken() {

        String token =
                realJwtService.generateToken("sai@gmail.com");

        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void testExtractEmail() {

        String token =
                realJwtService.generateToken("sai@gmail.com");

        String email =
                realJwtService.extractEmail(token);

        assertEquals("sai@gmail.com", email);
    }

    @Test
    void testIsTokenValid() {

        String token =
                realJwtService.generateToken("sai@gmail.com");

        assertTrue(realJwtService.isTokenValid(token));
    }

    @Test
    void testIsTokenInvalid() {

        String token = "invalid.jwt.token";

        assertFalse(realJwtService.isTokenValid(token));
    }

    // =========================================
    // USER SERVICE TESTS
    // =========================================

    @Test
    void testCreateUser() {

        when(userRepository.existsByEmail("sai@gmail.com"))
                .thenReturn(false);

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.createUser(user);

        assertNotNull(result);
        assertEquals("Sai", result.getName());
        assertEquals("sai@gmail.com", result.getEmail());

        verify(userRepository).save(user);
    }

    @Test
    void testCreateUserRole() {

        when(userRepository.existsByEmail("sai@gmail.com"))
                .thenReturn(false);

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.createUser(user);

        assertEquals("USER", result.getRole());
    }

    @Test
    void testCreateUserDuplicateEmail() {

        when(userRepository.existsByEmail("sai@gmail.com"))
                .thenReturn(true);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> userService.createUser(user)
        );

        assertEquals(
                "Email already registered",
                exception.getMessage()
        );

        verify(userRepository, never()).save(any(User.class));
    }

    // =========================================
    // AUTH CONTROLLER TESTS
    // =========================================

    @Test
    void testRegister() {

        RegisterRequest request = new RegisterRequest();

        request.setName("Sai");
        request.setEmail("sai@gmail.com");
        request.setPassword("password123");

        when(userRepository.existsByEmail("sai@gmail.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("password123"))
                .thenReturn("encodedPassword");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> {
                    User savedUser = invocation.getArgument(0);
                    savedUser.setId(1L);
                    return savedUser;
                });

        ResponseEntity<?> response =
                authController.register(request);

        assertEquals(200, response.getStatusCode().value());

        assertEquals(
                "User registered successfully with ID: 1",
                response.getBody()
        );

        verify(userRepository).save(any(User.class));
    }

    @Test
    void testRegisterDuplicateEmail() {

        RegisterRequest request = new RegisterRequest();

        request.setName("Sai");
        request.setEmail("sai@gmail.com");
        request.setPassword("password123");

        when(userRepository.existsByEmail("sai@gmail.com"))
                .thenReturn(true);

        ResponseEntity<?> response =
                authController.register(request);

        assertEquals(400, response.getStatusCode().value());

        assertEquals(
                "Email already registered",
                response.getBody()
        );

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testLogin() {

        LoginRequest request = new LoginRequest();

        request.setEmail("sai@gmail.com");
        request.setPassword("password123");

        when(userRepository.findByEmail("sai@gmail.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "password123",
                "encodedPassword"
        )).thenReturn(true);

        when(jwtService.generateToken("sai@gmail.com"))
                .thenReturn("sample.jwt.token");

        ResponseEntity<?> response =
                authController.login(request);

        assertEquals(200, response.getStatusCode().value());

        assertEquals("sample.jwt.token", response.getBody());

        verify(jwtService).generateToken("sai@gmail.com");
    }

    @Test
    void testLoginWrongPassword() {

        LoginRequest request = new LoginRequest();

        request.setEmail("sai@gmail.com");
        request.setPassword("wrongPassword");

        when(userRepository.findByEmail("sai@gmail.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "wrongPassword",
                "encodedPassword"
        )).thenReturn(false);

        ResponseEntity<?> response =
                authController.login(request);

        assertEquals(401, response.getStatusCode().value());

        assertEquals(
                "Invalid email or password",
                response.getBody()
        );

        verify(jwtService, never()).generateToken(anyString());
    }

    @Test
    void testLoginUserNotFound() {

        LoginRequest request = new LoginRequest();

        request.setEmail("unknown@gmail.com");
        request.setPassword("password123");

        when(userRepository.findByEmail("unknown@gmail.com"))
                .thenReturn(Optional.empty());

        ResponseEntity<?> response =
                authController.login(request);

        assertEquals(401, response.getStatusCode().value());

        assertEquals(
                "Invalid email or password",
                response.getBody()
        );

        verify(jwtService, never()).generateToken(anyString());
    }

    // =========================================
    // USER CONTROLLER TESTS
    // =========================================

    @Test
    void testProfile() {

        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        "sai@gmail.com",
                        null
                );

        String result =
                userController.profile(authentication);

        assertEquals("Welcome sai@gmail.com", result);
    }

    @Test
    void testUserService() {

        String result = userController.test();

        assertEquals(
                "User Service is working",
                result
        );
    }
}
