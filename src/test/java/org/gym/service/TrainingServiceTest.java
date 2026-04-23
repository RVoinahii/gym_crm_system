package org.gym.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.gym.dao.Dao;
import org.gym.model.Training;
import org.gym.model.TrainingType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class TrainingServiceTest {
    @Mock
    private Dao<Training> trainingDao;

    @InjectMocks
    private TrainingService trainingService;

    @Test
    void getAllTrainings_ShouldReturnAll() {
        //Given
        List<Training> trainings = List.of(new Training(), new Training());
        when(trainingDao.findAll()).thenReturn(trainings);

        //When
        Collection<Training> result = trainingService.getAllTrainings();

        //Then
        assertEquals(2, result.size());
        verify(trainingDao).findAll();
    }

    @Test
    void getTrainingById_ShouldReturnTraining_WhenIdExists() {
        //Given
        Long id = 1L;
        Training training = new Training();
        training.setId(id);
        when(trainingDao.findById(id)).thenReturn(Optional.of(training));

        //When
        Optional<Training> result = trainingService.getTrainingById(id);

        //Then
        assertTrue(result.isPresent());
        assertEquals(id, result.get().getId());
    }

    @Test
    void createTraining_ShouldSave_WhenValid() {
        //Given
        Training training = new Training();
        training.setTraineeId(1L);
        training.setTrainerId(2L);
        training.setTrainingName("Morning Yoga");
        training.setTrainingType(new TrainingType(1L, "Yoga"));
        training.setTrainingDate(LocalDate.now());
        training.setTrainingDuration(60);

        when(trainingDao.save(training)).thenReturn(training);

        //When
        Training result = trainingService.createTraining(training);

        //Then
        assertNotNull(result);
        verify(trainingDao).save(training);
    }

    @Test
    void createTraining_ShouldThrowException_WhenTraineeIdIsNull() {
        //Given
        Training training = new Training();
        training.setTrainerId(2L);

        //When & Then
        assertThrows(IllegalArgumentException.class, () -> trainingService.createTraining(training));
    }

    @Test
    void createTraining_ShouldThrowException_WhenDurationIsNegative() {
        //Given
        Training training = new Training();
        training.setTraineeId(1L);
        training.setTrainerId(2L);
        training.setTrainingName("Morning Yoga");
        training.setTrainingType(new TrainingType(1L, "Yoga"));
        training.setTrainingDate(LocalDate.now());
        training.setTrainingDuration(-10);

        //When & Then
        assertThrows(IllegalArgumentException.class, () -> trainingService.createTraining(training));
    }
}
