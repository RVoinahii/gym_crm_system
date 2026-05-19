package org.gym.service;

import org.gym.dao.TraineeDao;
import org.gym.dao.TrainingDao;
import org.gym.model.Trainee;
import org.gym.model.Training;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TrainingService {
    private TrainingDao trainingDao;
    private TraineeDao traineeDao;
    private UserService userService;

    @Autowired
    public void setTrainingDao(TrainingDao trainingDao) {
        this.trainingDao = trainingDao;
    }

    @Autowired
    public void setTraineeDao(TraineeDao traineeDao) {
        this.traineeDao = traineeDao;
    }

    @Autowired
    public void setUserService(UserService userService) {
        this.userService = userService;
    }

    @Transactional
    public Training create(String username, String password, Training training) {
        validate(training);
        auth(username, password);
        return trainingDao.save(training);
    }

    public Training getById(String username, String password, Long id) {
        auth(username, password);

        return trainingDao.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Training with id: "
                        + id + " not found"));
    }

    private void validate(Training training) {
        if (training == null
                || training.getTrainee() == null
                || training.getTrainer() == null
                || training.getTrainingType() == null
                || training.getTrainingDate() == null
                || training.getTrainingName() == null || training.getTrainingName().isBlank()
                || training.getTrainingDuration() == null || training.getTrainingDuration() <= 0) {
            throw new IllegalArgumentException("Invalid training: all fields are required and duration must be positive");
        }
    }

    private void auth(String username, String password) {
        if (username == null || password == null) {
            throw new IllegalArgumentException("Username and password are required");
        }
        Trainee trainee = traineeDao.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));

        if (!userService.matches(password, trainee.getPassword())) {
            throw new IllegalArgumentException("Invalid credentials");
        }
    }
}
