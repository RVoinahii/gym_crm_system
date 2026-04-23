package org.gym.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Collections;
import java.util.List;

class UserServiceTest {
    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService();
    }

    @Test
    void generateUsername_ShouldReturnBaseUsername_WhenNoDuplicates() {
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
    void generateUsername_ShouldAppendSuffix_WhenDuplicateExists() {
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
    void generateUsername_ShouldAppendCorrectSuffix_WhenMultipleDuplicatesExist() {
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
    void generatePassword_ShouldReturnStringOfCorrectLength() {
        //When
        String password = userService.generatePassword();

        //Then
        assertNotNull(password);
        assertEquals(10, password.length());
    }

    @Test
    void generatePassword_ShouldReturnDifferentPasswords() {
        //When
        String password1 = userService.generatePassword();
        String password2 = userService.generatePassword();

        //Then
        assertNotEquals(password1, password2);
    }
}
