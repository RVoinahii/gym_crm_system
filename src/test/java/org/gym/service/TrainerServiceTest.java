package org.gym.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.gym.dao.Dao;
import org.gym.model.Trainee;
import org.gym.model.Trainer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class TrainerServiceTest {
    @Mock
    private Dao<Trainer> trainerDao;

    @Mock
    private Dao<Trainee> traineeDao;

    @Mock
    private UserService userService;

    @InjectMocks
    private TrainerService trainerService;

    @Test
    void getAllTrainers_ShouldReturnAllTrainers() {
        //Given
        List<Trainer> trainers = List.of(new Trainer(), new Trainer());
        when(trainerDao.findAll()).thenReturn(trainers);

        //When
        Collection<Trainer> result = trainerService.getAllTrainers();

        //Then
        assertEquals(2, result.size());
        verify(trainerDao).findAll();
    }

    @Test
    void getTrainerById_ShouldReturnTrainer_WhenIdExists() {
        //Given
        Long id = 1L;
        Trainer trainer = new Trainer();
        trainer.setId(id);
        when(trainerDao.findById(id)).thenReturn(Optional.of(trainer));

        //When
        Optional<Trainer> result = trainerService.getTrainerById(id);

        //Then
        assertTrue(result.isPresent());
        assertEquals(id, result.get().getId());
        verify(trainerDao).findById(id);
    }

    @Test
    void createTrainer_ShouldGenerateUsernameAndPasswordAndSave() {
        //Given
        Trainer trainerToCreate = new Trainer();
        trainerToCreate.setFirstName("Bob");
        trainerToCreate.setLastName("Doe");

        when(userService.generateUsername(eq("Bob"), eq("Doe"), anyCollection())).thenReturn("Bob.Doe");
        when(userService.generatePassword()).thenReturn("pass123");
        when(trainerDao.save(any(Trainer.class))).thenAnswer(invocation -> invocation.getArgument(0));

        //When
        Trainer result = trainerService.createTrainer(trainerToCreate);

        //Then
        assertEquals("Bob.Doe", result.getUsername());
        assertEquals("pass123", result.getPassword());
        verify(trainerDao).save(trainerToCreate);
        verify(userService).generateUsername(eq("Bob"), eq("Doe"), anyCollection());
        verify(userService).generatePassword();
    }

    @Test
    void updateTrainer_ShouldUpdateAndReturnTrainer() {
        //Given
        Trainer trainerToUpdate = new Trainer();
        trainerToUpdate.setId(1L);
        trainerToUpdate.setFirstName("Bob");
        trainerToUpdate.setLastName("Doe");

        when(trainerDao.update(trainerToUpdate)).thenReturn(trainerToUpdate);

        //When
        Trainer result = trainerService.updateTrainer(trainerToUpdate);

        //Then
        assertEquals(1L, result.getId());
        verify(trainerDao).update(trainerToUpdate);
    }

    @Test
    void createTrainer_ShouldThrowException_WhenLastNameIsBlank() {
        //Given
        Trainer trainer = new Trainer();
        trainer.setFirstName("Bob");

        //When & Then
        assertThrows(IllegalArgumentException.class, () -> trainerService.createTrainer(trainer));
    }
}
