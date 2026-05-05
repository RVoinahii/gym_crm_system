package org.gym.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.gym.dao.TraineeDao;
import org.gym.dao.TrainerDao;
import org.gym.dto.CreatedProfileResponseDto;
import org.gym.model.Trainee;
import org.gym.model.Trainer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class TraineeServiceTest {
    @Mock
    private TraineeDao traineeDao;

    @Mock
    private TrainerDao trainerDao;

    @Mock
    private UserService userService;

    @InjectMocks
    private TraineeService traineeService;

    @Test
    void getByUsername_WhenUsernameExists_ShouldReturnTrainee() {
        //Given
        String username = "John.Doe";
        String password = "pass";
        Trainee trainee = new Trainee();
        trainee.setUsername(username);
        trainee.setPassword("hashed");

        when(traineeDao.findByUsername(username)).thenReturn(Optional.of(trainee));
        when(userService.matches(password, "hashed")).thenReturn(true);

        //When
        Trainee result = traineeService.getByUsername(username, password, username);

        //Then
        assertNotNull(result);
        assertEquals(username, result.getUsername());
        verify(traineeDao, times(2)).findByUsername(username);
    }

    @Test
    void create_ShouldGenerateUsernameAndPasswordAndSave() {
        //Given
        Trainee traineeToCreate = new Trainee();
        traineeToCreate.setFirstName("John");
        traineeToCreate.setLastName("Doe");
        
        when(userService.generateUsername(eq("John"), eq("Doe"),
                anyCollection())).thenReturn("John.Doe");
        when(userService.generatePassword()).thenReturn("password123");
        when(userService.hashPassword("password123")).thenReturn("hashedPassword");
        when(traineeDao.save(any(Trainee.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        //When
        CreatedProfileResponseDto<Trainee> result = traineeService.create(traineeToCreate);

        //Then
        assertNotNull(result);
        assertEquals("John.Doe", result.profile().getUsername());
        assertEquals("password123", result.generatedPassword());
        assertEquals("hashedPassword", result.profile().getPassword());
        assertTrue(result.profile().isActive());
        verify(traineeDao).save(traineeToCreate);
    }

    @Test
    void update_ShouldVerifyAuthAndSave() {
        //Given
        String username = "user";
        String password = "pass";
        Trainee existing = new Trainee();
        existing.setUsername(username);
        existing.setPassword("hashed");

        Trainee updateData = new Trainee();
        updateData.setFirstName("New");
        updateData.setLastName("Name");

        when(traineeDao.findByUsername(username)).thenReturn(Optional.of(existing));
        when(userService.matches(password, "hashed")).thenReturn(true);
        when(traineeDao.update(any(Trainee.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        //When
        Trainee result = traineeService.update(username, password, updateData);

        //Then
        assertEquals("New", result.getFirstName());
        assertEquals("Name", result.getLastName());
        verify(traineeDao).update(existing);
    }

    @Test
    void delete_ShouldVerifyAuthAndDelete() {
        //Given
        String username = "user";
        String password = "pass";
        Trainee trainee = new Trainee();
        trainee.setPassword("hashed");

        when(traineeDao.findByUsername(username)).thenReturn(Optional.of(trainee));
        when(userService.matches(password, "hashed")).thenReturn(true);

        //When
        traineeService.delete(username, password);

        //Then
        verify(traineeDao).delete(trainee);
    }

    @Test
    void create_WhenFirstNameIsBlank_ShouldThrowException() {
        //Given
        Trainee trainee = new Trainee();
        trainee.setLastName("Doe");

        //When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> traineeService.create(trainee));
        assertEquals("First name and Last name are required", exception.getMessage());
    }

    @Test
    void create_WhenLastNameIsBlank_ShouldThrowException() {
        //Given
        Trainee trainee = new Trainee();
        trainee.setFirstName("John");
        trainee.setLastName(" ");

        //When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> traineeService.create(trainee));
        assertEquals("First name and Last name are required", exception.getMessage());
    }

    @Test
    void auth_WhenUserNotFound_ShouldThrowException() {
        //Given
        when(traineeDao.findByUsername("unknown")).thenReturn(Optional.empty());

        //When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> traineeService.delete("unknown", "pass"));
        assertEquals("Invalid credentials", exception.getMessage());
    }

    @Test
    void auth_WhenPasswordIncorrect_ShouldThrowException() {
        //Given
        Trainee trainee = new Trainee();
        trainee.setPassword("hashed");
        when(traineeDao.findByUsername("user")).thenReturn(Optional.of(trainee));
        when(userService.matches("wrong", "hashed")).thenReturn(false);

        //When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> traineeService.delete("user", "wrong"));
        assertEquals("Invalid credentials", exception.getMessage());
    }

    @Test
    void auth_WhenCredentialsNull_ShouldThrowException() {
        //When & Then
        IllegalArgumentException exception1 = assertThrows(IllegalArgumentException.class,
                () -> traineeService.delete(null, "pass"));
        assertEquals("Username and password are required", exception1.getMessage());

        IllegalArgumentException exception2 = assertThrows(IllegalArgumentException.class,
                () -> traineeService.delete("user", null));
        assertEquals("Username and password are required", exception2.getMessage());
    }

    @Test
    void changePassword_WhenValid_ShouldUpdatePassword() {
        //Given
        Trainee trainee = new Trainee();
        trainee.setPassword("oldHashed");
        when(traineeDao.findByUsername("user")).thenReturn(Optional.of(trainee));
        when(userService.matches("old", "oldHashed")).thenReturn(true);
        when(userService.hashPassword("new")).thenReturn("newHashed");

        //When
        traineeService.changePassword("user", "old", "new");

        //Then
        assertEquals("newHashed", trainee.getPassword());
        verify(traineeDao).update(trainee);
    }

    @Test
    void changePassword_WhenNewPasswordIsBlank_ShouldThrowException() {
        //Given
        Trainee trainee = new Trainee();
        trainee.setPassword("hashed");
        when(traineeDao.findByUsername("user")).thenReturn(Optional.of(trainee));
        when(userService.matches("pass", "hashed")).thenReturn(true);

        //When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> traineeService.changePassword("user", "pass", " "));
        assertEquals("Password is blank", exception.getMessage());
    }

    @Test
    void activate_WhenInactive_ShouldSetTrue() {
        //Given
        Trainee trainee = new Trainee();
        trainee.setActive(false);
        trainee.setPassword("hashed");
        when(traineeDao.findByUsername("user")).thenReturn(Optional.of(trainee));
        when(userService.matches("pass", "hashed")).thenReturn(true);

        //When
        traineeService.activate("user", "pass");

        //Then
        assertTrue(trainee.isActive());
        verify(traineeDao).update(trainee);
    }

    @Test
    void activate_WhenAlreadyActive_ShouldThrowException() {
        //Given
        Trainee trainee = new Trainee();
        trainee.setActive(true);
        trainee.setPassword("hashed");
        when(traineeDao.findByUsername("user")).thenReturn(Optional.of(trainee));
        when(userService.matches("pass", "hashed")).thenReturn(true);

        //When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> traineeService.activate("user", "pass"));
        assertEquals("Already active", exception.getMessage());
    }

    @Test
    void deactivate_WhenActive_ShouldSetFalse() {
        //Given
        Trainee trainee = new Trainee();
        trainee.setActive(true);
        trainee.setPassword("hashed");
        when(traineeDao.findByUsername("user")).thenReturn(Optional.of(trainee));
        when(userService.matches("pass", "hashed")).thenReturn(true);

        //When
        traineeService.deactivate("user", "pass");

        //Then
        assertTrue(!trainee.isActive());
        verify(traineeDao).update(trainee);
    }

    @Test
    void deactivate_WhenAlreadyInactive_ShouldThrowException() {
        //Given
        Trainee trainee = new Trainee();
        trainee.setActive(false);
        trainee.setPassword("hashed");
        when(traineeDao.findByUsername("user")).thenReturn(Optional.of(trainee));
        when(userService.matches("pass", "hashed")).thenReturn(true);

        //When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> traineeService.deactivate("user", "pass"));
        assertEquals("Already inactive", exception.getMessage());
    }

    @Test
    void getTrainings_ShouldCallDao() {
        //Given
        Trainee trainee = new Trainee();
        trainee.setPassword("hashed");
        when(traineeDao.findByUsername("user")).thenReturn(Optional.of(trainee));
        when(userService.matches("pass", "hashed")).thenReturn(true);

        //When
        traineeService.getTrainings("user", "pass",
                null, null, null, null);

        //Then
        verify(traineeDao).findTrainingsByCriteria("user", null,
                null, null, null);
    }

    @Test
    void updateTrainers_ShouldUpdateList() {
        //Given
        Trainee trainee = new Trainee();
        trainee.setPassword("hashed");
        when(traineeDao.findByUsername("user")).thenReturn(Optional.of(trainee));
        when(userService.matches("pass", "hashed")).thenReturn(true);

        Trainer trainer = new Trainer();
        when(trainerDao.findByUsername("trainer1")).thenReturn(Optional.of(trainer));
        when(traineeDao.update(trainee)).thenReturn(trainee);

        //When
        Trainee result = traineeService.updateTrainers("user", "pass", List.of("trainer1"));

        //Then
        assertEquals(1, result.getTrainers().size());
        verify(traineeDao).update(trainee);
    }

    @Test
    void updateTrainers_WhenTrainerNotFound_ShouldThrowException() {
        //Given
        Trainee trainee = new Trainee();
        trainee.setPassword("hashed");
        when(traineeDao.findByUsername("user")).thenReturn(Optional.of(trainee));
        when(userService.matches("pass", "hashed")).thenReturn(true);
        when(trainerDao.findByUsername("unknown")).thenReturn(Optional.empty());

        //When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> traineeService.updateTrainers("user", "pass", List.of("unknown")));
        assertEquals("Trainer with username: unknown not found", exception.getMessage());
    }

    @Test
    void getNotAssignedTrainers_ShouldCallDao() {
        //Given
        Trainee trainee = new Trainee();
        trainee.setPassword("hashed");
        when(traineeDao.findByUsername("user")).thenReturn(Optional.of(trainee));
        when(userService.matches("pass", "hashed")).thenReturn(true);

        //When
        traineeService.getNotAssignedTrainers("user", "pass");

        //Then
        verify(trainerDao).findTrainersNotAssignedToTrainee("user");
    }
}
