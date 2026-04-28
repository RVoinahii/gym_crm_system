package org.gym.facade;

import org.gym.model.Trainee;
import org.gym.model.Trainer;
import org.gym.model.Training;
import org.gym.model.TrainingType;
import org.gym.service.TraineeService;
import org.gym.service.TrainerService;
import org.gym.service.TrainingService;
import org.gym.service.TrainingTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.Collection;
import java.util.Optional;

@Component
public class GymFacade {
    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final TrainingService trainingService;
    private final TrainingTypeService trainingTypeService;

    @Autowired
    public GymFacade(TraineeService traineeService, TrainerService trainerService, TrainingService trainingService, TrainingTypeService trainingTypeService) {
        this.traineeService = traineeService;
        this.trainerService = trainerService;
        this.trainingService = trainingService;
        this.trainingTypeService = trainingTypeService;
    }

    //Trainee methods
    public Optional<Trainee> getTrainee(Long id) {
        return traineeService.getTraineeById(id);
    }

    public Trainee createTrainee(Trainee trainee) {
        return traineeService.createTrainee(trainee);
    }

    public void updateTrainee(Trainee trainee) {
        traineeService.updateTrainee(trainee);
    }

    public void deleteTrainee(Long id) {
        traineeService.deleteTrainee(id);
    }

    //Trainer methods
    public Optional<Trainer> getTrainer(Long id) {
        return trainerService.getTrainerById(id);
    }

    public Trainer createTrainer(Trainer trainer) {
        return trainerService.createTrainer(trainer);
    }

    public void updateTrainer(Trainer trainer) {
        trainerService.updateTrainer(trainer);
    }

    //Training methods
    public Optional<Training> getTraining(Long id) {
        return trainingService.getTrainingById(id);
    }

    public Collection<Trainee> getAllTrainees() {
        return traineeService.getAllTrainees();
    }

    public Collection<Trainer> getAllTrainers() {
        return trainerService.getAllTrainers();
    }

    public Collection<Training> getAllTrainings() {
        return trainingService.getAllTrainings();
    }

    public Training createTraining(Training training) {
        return trainingService.createTraining(training);
    }

    //TrainingType methods
    public Optional<TrainingType> getTrainingType(Long id) {
        return trainingTypeService.getTrainingTypeById(id);
    }

    public Collection<TrainingType> getAllTrainingTypes() {
        return trainingTypeService.getAllTrainingTypes();
    }

    public TrainingType createTrainingType(TrainingType trainingType) {
        return trainingTypeService.createTrainingType(trainingType);
    }
}
