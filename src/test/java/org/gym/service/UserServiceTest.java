package org.gym.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Collections;
import java.util.List;

class UserServiceTest {
    private UserService userService;
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        userService = new UserService();
        passwordEncoder = mock(PasswordEncoder.class);
        userService.setPasswordEncoder(passwordEncoder);
    }

    @Test
    void generateUsername_WhenNoDuplicates_ShouldReturnBaseUsername() {
        //Given
        String firstName = "John";
        String lastName = "Doe";
        List<String> existingUsernames = Collections.emptyList();

        //When
        String username = userService.generateUsername(firstName, lastName, existingUsernames);

        //Then
        assertEquals("John.Doe", username);
    }

    @Test
    void generateUsername_WhenDuplicateExists_ShouldAppendSuffix() {
        //Given
        String firstName = "John";
        String lastName = "Doe";
        List<String> existingUsernames = List.of("John.Doe");

        //When
        String username = userService.generateUsername(firstName, lastName, existingUsernames);

        //Then
        assertEquals("John.Doe1", username);
    }

    @Test
    void generateUsername_WhenMultipleDuplicatesExist_ShouldAppendCorrectSuffix() {
        //Given
        String firstName = "John";
        String lastName = "Doe";
        List<String> existingUsernames = List.of("John.Doe", "John.Doe1", "John.Doe2");

        //When
        String username = userService.generateUsername(firstName, lastName, existingUsernames);

        //Then
        assertEquals("John.Doe3", username);
    }

    @Test
    void generatePassword_WhenCalled_ShouldReturnStringOfCorrectLength() {
        //When
        String password = userService.generatePassword();

        //Then
        assertNotNull(password);
        assertEquals(10, password.length());
    }

    @Test
    void hashPassword_WhenCalled_ShouldCallEncoder() {
        //Given
        String raw = "pass";
        when(passwordEncoder.encode(raw)).thenReturn("hashed");

        //When
        String result = userService.hashPassword(raw);

        //Then
        assertEquals("hashed", result);
    }

    @Test
    void matches_WhenCalled_ShouldCallEncoder() {
        //Given
        String raw = "pass";
        String hashed = "hashed";
        when(passwordEncoder.matches(raw, hashed)).thenReturn(true);

        //When
        boolean result = userService.matches(raw, hashed);

        //Then
        assertTrue(result);
    }
}
