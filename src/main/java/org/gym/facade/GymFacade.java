package org.gym.facade;

import lombok.RequiredArgsConstructor;
import org.gym.dto.CreatedProfileResponseDto;
import org.gym.model.Trainee;
import org.gym.model.Trainer;
import org.gym.model.Training;
import org.gym.model.TrainingType;
import org.gym.service.TraineeService;
import org.gym.service.TrainerService;
import org.gym.service.TrainingService;
import org.gym.service.TrainingTypeService;
import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

@RequiredArgsConstructor
@Component
public class GymFacade {
    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final TrainingService trainingService;
    private final TrainingTypeService trainingTypeService;

    // Trainee methods
    public CreatedProfileResponseDto<Trainee> createTrainee(Trainee trainee) {
        return traineeService.create(trainee);
    }

    public Trainee getTraineeByUsername(String username, String password, String traineeUsername) {
        return traineeService.getByUsername(username, password, traineeUsername);
    }

    public Trainee updateTrainee(String username, String password, Trainee trainee) {
        return traineeService.update(username, password, trainee);
    }

    public void deleteTrainee(String username, String password) {
        traineeService.delete(username, password);
    }

    public void changeTraineePassword(String username, String oldPassword, String newPassword) {
        traineeService.changePassword(username, oldPassword, newPassword);
    }

    public void activateTrainee(String username, String password) {
        traineeService.activate(username, password);
    }

    public void deactivateTrainee(String username, String password) {
        traineeService.deactivate(username, password);
    }

    public List<Training> getTraineeTrainings(String username, String password, LocalDate from, LocalDate to, String trainerName, String type) {
        return traineeService.getTrainings(username, password, from, to, trainerName, type);
    }

    public List<Trainer> getNotAssignedTrainers(String username, String password) {
        return traineeService.getNotAssignedTrainers(username, password);
    }

    public Trainee updateTraineeTrainers(String username, String password, List<String> trainerUsernames) {
        return traineeService.updateTrainers(username, password, trainerUsernames);
    }

    // Trainer methods
    public CreatedProfileResponseDto<Trainer> createTrainer(Trainer trainer) {
        return trainerService.create(trainer);
    }

    public Trainer getTrainerByUsername(String username, String password, String traineeUsername) {
        return trainerService.getByUsername(username, password, traineeUsername);
    }

    public Trainer updateTrainer(String username, String password, Trainer trainer) {
        return trainerService.update(username, password, trainer);
    }

    public void changeTrainerPassword(String username, String oldPassword, String newPassword) {
        trainerService.changePassword(username, oldPassword, newPassword);
    }

    public void activateTrainer(String username, String password) {
        trainerService.activate(username, password);
    }

    public void deactivateTrainer(String username, String password) {
        trainerService.deactivate(username, password);
    }

    public List<Training> getTrainerTrainings(String username, String password, LocalDate from, LocalDate to, String traineeName) {
        return trainerService.getTrainings(username, password, from, to, traineeName);
    }

    // Training methods
    public Training createTraining(String username, String password, Training training) {
        return trainingService.create(username, password, training);
    }

    public Training getTrainingById(String username, String password, Long id) {
        return trainingService.getById(username, password, id);
    }

    // TrainingType methods
    public Collection<TrainingType> getAllTrainingTypes() {
        return trainingTypeService.getAll();
    }
}
