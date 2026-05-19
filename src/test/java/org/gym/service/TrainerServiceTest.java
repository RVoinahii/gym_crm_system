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
import org.gym.model.Trainer;
import org.gym.model.TrainingType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class TrainerServiceTest {
    @Mock
    private TrainerDao trainerDao;

    @Mock
    private TraineeDao traineeDao;

    @Mock
    private UserService userService;

    @InjectMocks
    private TrainerService trainerService;

    @Test
    void getByUsername_WhenUsernameExists_ShouldReturnTrainer() {
        //Given
        String username = "Bob.Doe";
        String password = "pass";
        Trainer trainer = new Trainer();
        trainer.setUsername(username);
        trainer.setPassword("hashed");

        when(trainerDao.findByUsername(username)).thenReturn(Optional.of(trainer));
        when(userService.matches(password, "hashed")).thenReturn(true);

        //When
        Trainer result = trainerService.getByUsername(username, password, username);

        //Then
        assertNotNull(result);
        assertEquals(username, result.getUsername());
        verify(trainerDao, times(2)).findByUsername(username);
    }

    @Test
    void create_ShouldGenerateUsernameAndPasswordAndSave() {
        //Given
        Trainer trainerToCreate = new Trainer();
        trainerToCreate.setFirstName("Bob");
        trainerToCreate.setLastName("Doe");
        trainerToCreate.setSpecialization(new TrainingType());

        when(userService.generateUsername(eq("Bob"), eq("Doe"),
                anyCollection())).thenReturn("Bob.Doe");
        when(userService.generatePassword()).thenReturn("pass123");
        when(userService.hashPassword("pass123")).thenReturn("hashedPass");
        when(trainerDao.save(any(Trainer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        //When
        CreatedProfileResponseDto<Trainer> result = trainerService.create(trainerToCreate);

        //Then
        assertNotNull(result);
        assertEquals("Bob.Doe", result.profile().getUsername());
        assertEquals("pass123", result.generatedPassword());
        assertEquals("hashedPass", result.profile().getPassword());
        assertTrue(result.profile().isActive());
        verify(trainerDao).save(trainerToCreate);
    }

    @Test
    void update_ShouldVerifyAuthAndSave() {
        //Given
        String username = "trainer";
        String password = "pass";
        Trainer existing = new Trainer();
        existing.setUsername(username);
        existing.setPassword("hashed");

        Trainer updateData = new Trainer();
        updateData.setFirstName("New");
        updateData.setLastName("Name");
        updateData.setSpecialization(new TrainingType());

        when(trainerDao.findByUsername(username)).thenReturn(Optional.of(existing));
        when(userService.matches(password, "hashed")).thenReturn(true);
        when(trainerDao.update(any(Trainer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        //When
        Trainer result = trainerService.update(username, password, updateData);

        //Then
        assertEquals("New", result.getFirstName());
        assertEquals("Name", result.getLastName());
        verify(trainerDao).update(existing);
    }

    @Test
    void create_WhenFirstNameIsBlank_ShouldThrowException() {
        //Given
        Trainer trainer = new Trainer();
        trainer.setLastName("Doe");
        trainer.setSpecialization(new TrainingType());

        //When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> trainerService.create(trainer));
        assertEquals("First name, Last name and Specialization are required", exception.getMessage());
    }

    @Test
    void create_WhenLastNameIsBlank_ShouldThrowException() {
        //Given
        Trainer trainer = new Trainer();
        trainer.setFirstName("Bob");
        trainer.setSpecialization(new TrainingType());

        //When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> trainerService.create(trainer));
        assertEquals("First name, Last name and Specialization are required", exception.getMessage());
    }

    @Test
    void create_WhenSpecializationIsNull_ShouldThrowException() {
        //Given
        Trainer trainer = new Trainer();
        trainer.setFirstName("Bob");
        trainer.setLastName("Doe");

        //When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> trainerService.create(trainer));
        assertEquals("First name, Last name and Specialization are required", exception.getMessage());
    }

    @Test
    void changePassword_WhenValid_ShouldUpdatePassword() {
        //Given
        Trainer trainer = new Trainer();
        trainer.setPassword("oldHashed");
        when(trainerDao.findByUsername("user")).thenReturn(Optional.of(trainer));
        when(userService.matches("old", "oldHashed")).thenReturn(true);
        when(userService.hashPassword("new")).thenReturn("newHashed");

        //When
        trainerService.changePassword("user", "old", "new");

        //Then
        assertEquals("newHashed", trainer.getPassword());
        verify(trainerDao).update(trainer);
    }

    @Test
    void changePassword_WhenNewPasswordIsBlank_ShouldThrowException() {
        //Given
        Trainer trainer = new Trainer();
        trainer.setPassword("hashed");
        when(trainerDao.findByUsername("user")).thenReturn(Optional.of(trainer));
        when(userService.matches("pass", "hashed")).thenReturn(true);

        //When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> trainerService.changePassword("user", "pass", " "));
        assertEquals("Password is blank", exception.getMessage());
    }

    @Test
    void activate_WhenInactive_ShouldSetTrue() {
        //Given
        Trainer trainer = new Trainer();
        trainer.setActive(false);
        trainer.setPassword("hashed");
        when(trainerDao.findByUsername("user")).thenReturn(Optional.of(trainer));
        when(userService.matches("pass", "hashed")).thenReturn(true);

        //When
        trainerService.activate("user", "pass");

        //Then
        assertTrue(trainer.isActive());
        verify(trainerDao).update(trainer);
    }

    @Test
    void activate_WhenAlreadyActive_ShouldThrowException() {
        //Given
        Trainer trainer = new Trainer();
        trainer.setActive(true);
        trainer.setPassword("hashed");
        when(trainerDao.findByUsername("user")).thenReturn(Optional.of(trainer));
        when(userService.matches("pass", "hashed")).thenReturn(true);

        //When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> trainerService.activate("user", "pass"));
        assertEquals("Already active", exception.getMessage());
    }

    @Test
    void deactivate_WhenActive_ShouldSetFalse() {
        //Given
        Trainer trainer = new Trainer();
        trainer.setActive(true);
        trainer.setPassword("hashed");
        when(trainerDao.findByUsername("user")).thenReturn(Optional.of(trainer));
        when(userService.matches("pass", "hashed")).thenReturn(true);

        //When
        trainerService.deactivate("user", "pass");

        //Then
        assertTrue(!trainer.isActive());
        verify(trainerDao).update(trainer);
    }

    @Test
    void deactivate_WhenAlreadyInactive_ShouldThrowException() {
        //Given
        Trainer trainer = new Trainer();
        trainer.setActive(false);
        trainer.setPassword("hashed");
        when(trainerDao.findByUsername("user")).thenReturn(Optional.of(trainer));
        when(userService.matches("pass", "hashed")).thenReturn(true);

        //When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> trainerService.deactivate("user", "pass"));
        assertEquals("Already inactive", exception.getMessage());
    }

    @Test
    void getTrainings_ShouldCallDao() {
        //Given
        Trainer trainer = new Trainer();
        trainer.setPassword("hashed");
        when(trainerDao.findByUsername("user")).thenReturn(Optional.of(trainer));
        when(userService.matches("pass", "hashed")).thenReturn(true);

        //When
        trainerService.getTrainings("user", "pass",
                null, null, null);

        //Then
        verify(trainerDao).findTrainingsByCriteria("user", null,
                null, null);
    }
}
