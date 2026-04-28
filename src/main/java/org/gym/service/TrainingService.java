package org.gym.service;

import org.gym.dao.Dao;
import org.gym.model.Training;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class TrainingService {
    private static final Logger logger = LoggerFactory.getLogger(TrainingService.class);

    private Dao<Training> trainingDao;

    @Autowired
    public void setTrainingDao(Dao<Training> trainingDao) {
        this.trainingDao = trainingDao;
    }

    public java.util.Collection<Training> getAllTrainings() {
        return trainingDao.findAll();
    }

    public Optional<Training> getTrainingById(Long id) {
        validateId(id);

        logger.debug("Selecting training profile with id: {}", id);
        return trainingDao.findById(id);
    }

    public Training createTraining(Training training) {
        validateTrainingForCreate(training);

        Training savedTraining = trainingDao.save(training);
        logger.debug("Created training with id: {}", savedTraining.getId());
        return savedTraining;
    }

    private void validateTrainingForCreate(Training training) {
        if (training == null) {
            throw new IllegalArgumentException("Training must not be null");
        }
        if (training.getTraineeId() == null) {
            throw new IllegalArgumentException("Training trainee must not be null");
        }
        if (training.getTrainerId() == null) {
            throw new IllegalArgumentException("Training trainer must not be null");
        }
        if (training.getTrainingType() == null) {
            throw new IllegalArgumentException("Training type must not be null");
        }
        if (training.getTrainingDate() == null) {
            throw new IllegalArgumentException("Training date must not be null");
        }
        if (training.getTrainingDuration() == null || training.getTrainingDuration() <= 0) {
            throw new IllegalArgumentException("Training duration must be greater than zero");
        }
        if (training.getTrainingName() == null || training.getTrainingName().isBlank()) {
            throw new IllegalArgumentException("Training name must not be blank");
        }
    }

    private void validateId(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Id must not be null");
        }
    }
}
