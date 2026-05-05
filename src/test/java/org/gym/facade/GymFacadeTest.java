package org.gym.facade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.gym.dto.CreatedProfileResponseDto;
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
    void getTraineeByUsername_WhenCalled_ShouldCallService() {
        //Given
        String username = "John.Doe";
        String password = "pass";
        Trainee trainee = new Trainee();
        when(traineeService.getByUsername(username, password, username)).thenReturn(trainee);

        //When
        Trainee result = gymFacade.getTraineeByUsername(username, password, username);

        //Then
        assertEquals(trainee, result);
        verify(traineeService).getByUsername(username, password, username);
    }

    @Test
    void createTrainee_WhenCalled_ShouldCallService() {
        //Given
        Trainee trainee = new Trainee();
        CreatedProfileResponseDto<Trainee> response =
                new CreatedProfileResponseDto<>(trainee, "pass");
        when(traineeService.create(trainee)).thenReturn(response);

        //When
        CreatedProfileResponseDto<Trainee> result = gymFacade.createTrainee(trainee);

        //Then
        assertEquals(response, result);
        verify(traineeService).create(trainee);
    }

    @Test
    void updateTrainee_WhenCalled_ShouldCallService() {
        //Given
        String username = "user";
        String password = "pass";
        Trainee trainee = new Trainee();
        when(traineeService.update(username, password, trainee)).thenReturn(trainee);

        //When
        Trainee result = gymFacade.updateTrainee(username, password, trainee);

        //Then
        assertEquals(trainee, result);
        verify(traineeService).update(username, password, trainee);
    }

    @Test
    void deleteTrainee_WhenCalled_ShouldCallService() {
        //Given
        String username = "user";
        String password = "pass";

        //When
        gymFacade.deleteTrainee(username, password);

        //Then
        verify(traineeService).delete(username, password);
    }

    @Test
    void changeTraineePassword_WhenCalled_ShouldCallService() {
        //When
        gymFacade.changeTraineePassword("user", "old", "new");

        //Then
        verify(traineeService).changePassword("user", "old", "new");
    }

    @Test
    void activateTrainee_WhenCalled_ShouldCallService() {
        //When
        gymFacade.activateTrainee("user", "pass");

        //Then
        verify(traineeService).activate("user", "pass");
    }

    @Test
    void deactivateTrainee_WhenCalled_ShouldCallService() {
        //When
        gymFacade.deactivateTrainee("user", "pass");

        //Then
        verify(traineeService).deactivate("user", "pass");
    }

    @Test
    void getTraineeTrainings_WhenCalled_ShouldCallService() {
        //When
        gymFacade.getTraineeTrainings("user", "pass",
                null, null, null, null);

        //Then
        verify(traineeService).getTrainings("user", "pass",
                null, null, null, null);
    }

    @Test
    void getNotAssignedTrainers_WhenCalled_ShouldCallService() {
        //When
        gymFacade.getNotAssignedTrainers("user", "pass");

        //Then
        verify(traineeService).getNotAssignedTrainers("user", "pass");
    }

    @Test
    void updateTraineeTrainers_WhenCalled_ShouldCallService() {
        //When
        gymFacade.updateTraineeTrainers("user", "pass", List.of("t1"));

        //Then
        verify(traineeService).updateTrainers("user", "pass", List.of("t1"));
    }

    //Trainer methods tests
    @Test
    void getTrainerByUsername_WhenCalled_ShouldCallService() {
        //Given
        String username = "Bob.Doe";
        String password = "pass";
        Trainer trainer = new Trainer();
        when(trainerService.getByUsername(username, password, username)).thenReturn(trainer);

        //When
        Trainer result = gymFacade.getTrainerByUsername(username, password, username);

        //Then
        assertEquals(trainer, result);
        verify(trainerService).getByUsername(username, password, username);
    }

    @Test
    void createTrainer_WhenCalled_ShouldCallService() {
        //Given
        Trainer trainer = new Trainer();
        CreatedProfileResponseDto<Trainer> response =
                new CreatedProfileResponseDto<>(trainer, "pass");
        when(trainerService.create(trainer)).thenReturn(response);

        //When
        CreatedProfileResponseDto<Trainer> result = gymFacade.createTrainer(trainer);

        //Then
        assertEquals(response, result);
        verify(trainerService).create(trainer);
    }

    @Test
    void updateTrainer_WhenCalled_ShouldCallService() {
        //Given
        String username = "user";
        String password = "pass";
        Trainer trainer = new Trainer();
        when(trainerService.update(username, password, trainer)).thenReturn(trainer);

        //When
        Trainer result = gymFacade.updateTrainer(username, password, trainer);

        //Then
        assertEquals(trainer, result);
        verify(trainerService).update(username, password, trainer);
    }

    @Test
    void changeTrainerPassword_WhenCalled_ShouldCallService() {
        //When
        gymFacade.changeTrainerPassword("user", "old", "new");

        //Then
        verify(trainerService).changePassword("user", "old", "new");
    }

    @Test
    void activateTrainer_WhenCalled_ShouldCallService() {
        //When
        gymFacade.activateTrainer("user", "pass");

        //Then
        verify(trainerService).activate("user", "pass");
    }

    @Test
    void deactivateTrainer_WhenCalled_ShouldCallService() {
        //When
        gymFacade.deactivateTrainer("user", "pass");

        //Then
        verify(trainerService).deactivate("user", "pass");
    }

    @Test
    void getTrainerTrainings_WhenCalled_ShouldCallService() {
        //When
        gymFacade.getTrainerTrainings("user", "pass",
                null, null, null);

        //Then
        verify(trainerService).getTrainings("user", "pass",
                null, null, null);
    }

    //Training methods tests
    @Test
    void createTraining_WhenCalled_ShouldCallService() {
        //Given
        String username = "user";
        String password = "pass";
        Training training = new Training();
        when(trainingService.create(username, password, training)).thenReturn(training);

        //When
        Training result = gymFacade.createTraining(username, password, training);

        //Then
        assertEquals(training, result);
        verify(trainingService).create(username, password, training);
    }

    //TrainingType methods tests
    @Test
    void getAllTrainingTypes_WhenCalled_ShouldCallService() {
        //Given
        List<TrainingType> trainingTypes = List.of(new TrainingType());
        when(trainingTypeService.getAll()).thenReturn(trainingTypes);

        //When
        Collection<TrainingType> result = gymFacade.getAllTrainingTypes();

        //Then
        assertEquals(trainingTypes, result);
        verify(trainingTypeService).getAll();
    }
}
