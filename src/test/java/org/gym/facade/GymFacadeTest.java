package org.gym.facade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.gym.model.Trainee;
import org.gym.model.Trainer;
import org.gym.model.Training;
import org.gym.model.TrainingType;
import org.gym.service.TraineeService;
import org.gym.service.TrainerService;
import org.gym.service.TrainingService;
import org.gym.service.TrainingTypeService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class GymFacadeTest {
    @Mock
    private TraineeService traineeService;

    @Mock
    private TrainerService trainerService;

    @Mock
    private TrainingService trainingService;

    @Mock
    private TrainingTypeService trainingTypeService;

    @InjectMocks
    private GymFacade gymFacade;

    //Trainee methods tests
    @Test
    void getTrainee_ShouldCallService() {
        //Given
        Long id = 1L;
        Trainee trainee = new Trainee();
        when(traineeService.getTraineeById(id)).thenReturn(Optional.of(trainee));

        //When
        Optional<Trainee> result = gymFacade.getTrainee(id);

        //Then
        assertTrue(result.isPresent());
        assertEquals(trainee, result.get());
        verify(traineeService).getTraineeById(id);
    }

    @Test
    void createTrainee_ShouldCallService() {
        //Given
        Trainee trainee = new Trainee();
        when(traineeService.createTrainee(trainee)).thenReturn(trainee);

        //When
        Trainee result = gymFacade.createTrainee(trainee);

        //Then
        assertEquals(trainee, result);
        verify(traineeService).createTrainee(trainee);
    }

    @Test
    void updateTrainee_ShouldCallService() {
        //Given
        Trainee trainee = new Trainee();

        //When
        gymFacade.updateTrainee(trainee);

        //Then
        verify(traineeService).updateTrainee(trainee);
    }

    @Test
    void deleteTrainee_ShouldCallService() {
        //Given
        Long id = 1L;

        //When
        gymFacade.deleteTrainee(id);

        //Then
        verify(traineeService).deleteTrainee(id);
    }

    @Test
    void getAllTrainees_ShouldCallService() {
        //Given
        List<Trainee> trainees = List.of(new Trainee());
        when(traineeService.getAllTrainees()).thenReturn(trainees);

        //When
        Collection<Trainee> result = gymFacade.getAllTrainees();

        //Then
        assertEquals(trainees, result);
        verify(traineeService).getAllTrainees();
    }

    //Trainer methods tests
    @Test
    void getTrainer_ShouldCallService() {
        //Given
        Long id = 1L;
        Trainer trainer = new Trainer();
        when(trainerService.getTrainerById(id)).thenReturn(Optional.of(trainer));

        //When
        Optional<Trainer> result = gymFacade.getTrainer(id);

        //Then
        assertTrue(result.isPresent());
        assertEquals(trainer, result.get());
        verify(trainerService).getTrainerById(id);
    }

    @Test
    void createTrainer_ShouldCallService() {
        //Given
        Trainer trainer = new Trainer();
        when(trainerService.createTrainer(trainer)).thenReturn(trainer);

        //When
        Trainer result = gymFacade.createTrainer(trainer);

        //Then
        assertEquals(trainer, result);
        verify(trainerService).createTrainer(trainer);
    }

    @Test
    void updateTrainer_ShouldCallService() {
        //Given
        Trainer trainer = new Trainer();

        //When
        gymFacade.updateTrainer(trainer);

        //Then
        verify(trainerService).updateTrainer(trainer);
    }

    @Test
    void getAllTrainers_ShouldCallService() {
        //Given
        List<Trainer> trainers = List.of(new Trainer());
        when(trainerService.getAllTrainers()).thenReturn(trainers);

        //When
        Collection<Trainer> result = gymFacade.getAllTrainers();

        //Then
        assertEquals(trainers, result);
        verify(trainerService).getAllTrainers();
    }

    //Training methods tests
    @Test
    void getTraining_ShouldCallService() {
        //Given
        Long id = 1L;
        Training training = new Training();
        when(trainingService.getTrainingById(id)).thenReturn(Optional.of(training));

        //When
        Optional<Training> result = gymFacade.getTraining(id);

        //Then
        assertTrue(result.isPresent());
        assertEquals(training, result.get());
        verify(trainingService).getTrainingById(id);
    }

    @Test
    void createTraining_ShouldCallService() {
        //Given
        Training training = new Training();
        when(trainingService.createTraining(training)).thenReturn(training);

        //When
        Training result = gymFacade.createTraining(training);

        //Then
        assertEquals(training, result);
        verify(trainingService).createTraining(training);
    }

    @Test
    void getAllTrainings_ShouldCallService() {
        //Given
        List<Training> trainings = List.of(new Training());
        when(trainingService.getAllTrainings()).thenReturn(trainings);

        //When
        Collection<Training> result = gymFacade.getAllTrainings();

        //Then
        assertEquals(trainings, result);
        verify(trainingService).getAllTrainings();
    }

    //TrainingType methods tests
    @Test
    void getTrainingType_ShouldCallService() {
        //Given
        Long id = 1L;
        TrainingType trainingType = new TrainingType();
        when(trainingTypeService.getTrainingTypeById(id)).thenReturn(Optional.of(trainingType));

        //When
        Optional<TrainingType> result = gymFacade.getTrainingType(id);

        //Then
        assertTrue(result.isPresent());
        assertEquals(trainingType, result.get());
        verify(trainingTypeService).getTrainingTypeById(id);
    }

    @Test
    void createTrainingType_ShouldCallService() {
        //Given
        TrainingType trainingType = new TrainingType();
        when(trainingTypeService.createTrainingType(trainingType)).thenReturn(trainingType);

        //When
        TrainingType result = gymFacade.createTrainingType(trainingType);

        //Then
        assertEquals(trainingType, result);
        verify(trainingTypeService).createTrainingType(trainingType);
    }

    @Test
    void getAllTrainingTypes_ShouldCallService() {
        //Given
        List<TrainingType> trainingTypes = List.of(new TrainingType());
        when(trainingTypeService.getAllTrainingTypes()).thenReturn(trainingTypes);

        //When
        Collection<TrainingType> result = gymFacade.getAllTrainingTypes();

        //Then
        assertEquals(trainingTypes, result);
        verify(trainingTypeService).getAllTrainingTypes();
    }
}
