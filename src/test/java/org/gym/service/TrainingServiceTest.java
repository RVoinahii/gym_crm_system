package org.gym.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.gym.dao.TraineeDao;
import org.gym.dao.TrainingDao;
import org.gym.model.Trainee;
import org.gym.model.Trainer;
import org.gym.model.Training;
import org.gym.model.TrainingType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class TrainingServiceTest {
    @Mock
    private TrainingDao trainingDao;

    @Mock
    private TraineeDao traineeDao;

    @Mock
    private UserService userService;

    @InjectMocks
    private TrainingService trainingService;

    @Test
    void getById_WhenIdExists_ShouldReturnTraining() {
        //Given
        Long id = 1L;
        String username = "user";
        String password = "pass";
        Trainee trainee = new Trainee();
        trainee.setPassword("hashed");

        Training training = new Training();
        training.setId(id);

        when(traineeDao.findByUsername(username)).thenReturn(Optional.of(trainee));
        when(userService.matches(password, "hashed")).thenReturn(true);
        when(trainingDao.findById(id)).thenReturn(Optional.of(training));

        //When
        Training result = trainingService.getById(username, password, id);

        //Then
        assertNotNull(result);
        assertEquals(id, result.getId());
    }

    @Test
    void create_WhenValid_ShouldSave() {
        //Given
        String username = "user";
        String password = "pass";
        Trainee trainee = new Trainee();
        trainee.setPassword("hashed");

        Training training = new Training();
        training.setTrainee(new Trainee());
        training.setTrainer(new Trainer());
        training.setTrainingName("Morning Yoga");
        training.setTrainingType(new TrainingType());
        training.setTrainingDate(LocalDate.now());
        training.setTrainingDuration(60);

        when(traineeDao.findByUsername(username)).thenReturn(Optional.of(trainee));
        when(userService.matches(password, "hashed")).thenReturn(true);
        when(trainingDao.save(training)).thenReturn(training);

        //When
        Training result = trainingService.create(username, password, training);

        //Then
        assertNotNull(result);
        verify(trainingDao).save(training);
    }

    @Test
    void create_WhenTraineeIsNull_ShouldThrowException() {
        //When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> trainingService.create("u", "p", null));
        assertEquals("Invalid training: all fields are required and duration must be positive", exception.getMessage());
    }

    @Test
    void create_WhenTrainerIsNull_ShouldThrowException() {
        //Given
        Training training = new Training();
        training.setTrainee(new Trainee());
        training.setTrainingName("Name");
        training.setTrainingType(new TrainingType());
        training.setTrainingDate(LocalDate.now());
        training.setTrainingDuration(10);

        //When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> trainingService.create("u", "p", training));
        assertEquals("Invalid training: all fields are required and duration must be positive", exception.getMessage());
    }

    @Test
    void create_WhenTrainingTypeIsNull_ShouldThrowException() {
        //Given
        Training training = new Training();
        training.setTrainee(new Trainee());
        training.setTrainer(new Trainer());
        training.setTrainingName("Name");
        training.setTrainingDate(LocalDate.now());
        training.setTrainingDuration(10);

        //When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> trainingService.create("u", "p", training));
        assertEquals("Invalid training: all fields are required and duration must be positive", exception.getMessage());
    }

    @Test
    void create_WhenDateIsNull_ShouldThrowException() {
        //Given
        Training training = new Training();
        training.setTrainee(new Trainee());
        training.setTrainer(new Trainer());
        training.setTrainingName("Name");
        training.setTrainingType(new TrainingType());
        training.setTrainingDuration(10);

        //When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> trainingService.create("u", "p", training));
        assertEquals("Invalid training: all fields are required and duration must be positive", exception.getMessage());
    }

    @Test
    void create_WhenNameIsBlank_ShouldThrowException() {
        //Given
        Training training = new Training();
        training.setTrainee(new Trainee());
        training.setTrainer(new Trainer());
        training.setTrainingName(" ");
        training.setTrainingType(new TrainingType());
        training.setTrainingDate(LocalDate.now());
        training.setTrainingDuration(10);

        //When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> trainingService.create("u", "p", training));
        assertEquals("Invalid training: all fields are required and duration must be positive", exception.getMessage());
    }

    @Test
    void create_WhenDurationIsNull_ShouldThrowException() {
        //Given
        Training training = new Training();
        training.setTrainee(new Trainee());
        training.setTrainer(new Trainer());
        training.setTrainingName("Name");
        training.setTrainingType(new TrainingType());
        training.setTrainingDate(LocalDate.now());

        //When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> trainingService.create("u", "p", training));
        assertEquals("Invalid training: all fields are required and duration must be positive", exception.getMessage());
    }

    @Test
    void create_WhenDurationIsZero_ShouldThrowException() {
        //Given
        Training training = new Training();
        training.setTrainee(new Trainee());
        training.setTrainer(new Trainer());
        training.setTrainingName("Name");
        training.setTrainingType(new TrainingType());
        training.setTrainingDate(LocalDate.now());
        training.setTrainingDuration(0);

        //When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> trainingService.create("u", "p", training));
        assertEquals("Invalid training: all fields are required and duration must be positive", exception.getMessage());
    }

    @Test
    void create_WhenTrainingIsNull_ShouldThrowException() {
        //When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> trainingService.create("u", "p", null));
        assertEquals("Invalid training: all fields are required and duration must be positive", exception.getMessage());
    }
}
