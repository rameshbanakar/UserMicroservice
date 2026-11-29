package com.example.user.Service;

import com.example.user.Dto.UserResponseDto;
import com.example.user.Exceptions.EmailAlreadyExistsException;
import com.example.user.Exceptions.InvalidCredentialsException;
import com.example.user.Exceptions.UserNotFound;
import com.example.user.Model.Role;
import com.example.user.Model.User;
import com.example.user.Repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JWTService jwtService;

    @InjectMocks
    private UserService userService;

    @Test
    void signupCreatesUserWithEncodedPasswordAndReturnsToken() {
        when(userRepository.existsByEmail("user@example.com")).thenReturn(false);
        when(passwordEncoder.encode("plain-password")).thenReturn("encoded-password");
        when(jwtService.generateToken(any(User.class))).thenReturn("signed-token");

        UserResponseDto response = userService.userSingup(
                "user@example.com", "plain-password", "Test User", "user");

        assertEquals("signed-token", response.getToken());

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User savedUser = userCaptor.getValue();
        assertEquals("user@example.com", savedUser.getEmail());
        assertEquals("Test User", savedUser.getName());
        assertEquals("encoded-password", savedUser.getPassword());
        assertEquals(Role.USER, savedUser.getRole());
        verify(jwtService).generateToken(savedUser);
    }

    @Test
    void signupRejectsAnExistingEmail() {
        when(userRepository.existsByEmail("user@example.com")).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class,
                () -> userService.userSingup("user@example.com", "password", "Test User", "USER"));

        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(passwordEncoder, jwtService);
    }

    @Test
    void signupRejectsMissingEmailOrPassword() {
        assertThrows(InvalidCredentialsException.class,
                () -> userService.userSingup(null, "password", "Test User", "USER"));
        assertThrows(InvalidCredentialsException.class,
                () -> userService.userSingup("user@example.com", null, "Test User", "USER"));

        verifyNoInteractions(userRepository, passwordEncoder, jwtService);
    }

    @Test
    void loginReturnsTokenWhenCredentialsMatch() throws Exception {
        User user = new User();
        user.setEmail("user@example.com");
        user.setPassword("encoded-password");
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("plain-password", "encoded-password")).thenReturn(true);
        when(jwtService.generateToken(user)).thenReturn("signed-token");

        UserResponseDto response = userService.userLogin("user@example.com", "plain-password");

        assertEquals("signed-token", response.getToken());
        verify(jwtService).generateToken(user);
    }

    @Test
    void loginRejectsIncorrectPassword() {
        User user = new User();
        user.setEmail("user@example.com");
        user.setPassword("encoded-password");
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong-password", "encoded-password")).thenReturn(false);

        assertThrows(InvalidCredentialsException.class,
                () -> userService.userLogin("user@example.com", "wrong-password"));

        verify(jwtService, never()).generateToken(any(User.class));
    }

    @Test
    void loginRejectsUnknownEmail() {
        when(userRepository.findByEmail("missing@example.com")).thenReturn(Optional.empty());

        assertThrows(UserNotFound.class,
                () -> userService.userLogin("missing@example.com", "password"));

        verifyNoInteractions(passwordEncoder, jwtService);
    }
}
