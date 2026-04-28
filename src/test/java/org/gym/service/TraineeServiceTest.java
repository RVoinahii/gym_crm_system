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
class TraineeServiceTest {
    @Mock
    private Dao<Trainee> traineeDao;

    @Mock
    private Dao<Trainer> trainerDao;

    @Mock
    private UserService userService;

    @InjectMocks
    private TraineeService traineeService;

    @Test
    void getAllTrainees_ShouldReturnAllTrainees() {
        //Given
        List<Trainee> trainees = List.of(new Trainee(), new Trainee());
        when(traineeDao.findAll()).thenReturn(trainees);

        //When
        Collection<Trainee> result = traineeService.getAllTrainees();

        //Then
        assertEquals(2, result.size());
        verify(traineeDao).findAll();
    }

    @Test
    void getTraineeById_ShouldReturnTrainee_WhenIdExists() {
        //Given
        Long id = 1L;
        Trainee trainee = new Trainee();
        trainee.setId(id);
        when(traineeDao.findById(id)).thenReturn(Optional.of(trainee));

        //When
        Optional<Trainee> result = traineeService.getTraineeById(id);

        //Then
        assertTrue(result.isPresent());
        assertEquals(id, result.get().getId());
        verify(traineeDao).findById(id);
    }

    @Test
    void createTrainee_ShouldGenerateUsernameAndPasswordAndSave() {
        //Given
        Trainee traineeToCreate = new Trainee();
        traineeToCreate.setFirstName("John");
        traineeToCreate.setLastName("Doe");
        
        when(userService.generateUsername(eq("John"), eq("Doe"), anyCollection())).thenReturn("John.Doe");
        when(userService.generatePassword()).thenReturn("password123");
        when(traineeDao.save(any(Trainee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        //When
        Trainee result = traineeService.createTrainee(traineeToCreate);

        //Then
        assertEquals("John.Doe", result.getUsername());
        assertEquals("password123", result.getPassword());
        verify(traineeDao).save(traineeToCreate);
        verify(userService).generateUsername(eq("John"), eq("Doe"), anyCollection());
        verify(userService).generatePassword();
    }

    @Test
    void updateTrainee_ShouldUpdateAndReturnTrainee() {
        //Given
        Trainee traineeToUpdate = new Trainee();
        traineeToUpdate.setId(1L);
        traineeToUpdate.setFirstName("John");
        traineeToUpdate.setLastName("Doe");
        
        when(traineeDao.update(traineeToUpdate)).thenReturn(traineeToUpdate);

        //When
        Trainee result = traineeService.updateTrainee(traineeToUpdate);

        //Then
        assertEquals(1L, result.getId());
        verify(traineeDao).update(traineeToUpdate);
    }

    @Test
    void deleteTrainee_ShouldCallDaoDelete() {
        //Given
        Long id = 1L;

        //When
        traineeService.deleteTrainee(id);

        //Then
        verify(traineeDao).delete(id);
    }

    @Test
    void createTrainee_ShouldThrowException_WhenFirstNameIsBlank() {
        //Given
        Trainee trainee = new Trainee();
        trainee.setLastName("Doe");

        //When & Then
        assertThrows(IllegalArgumentException.class, () -> traineeService.createTrainee(trainee));
    }
}
