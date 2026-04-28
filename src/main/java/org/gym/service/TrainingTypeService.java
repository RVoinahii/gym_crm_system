package org.gym.service;

import org.gym.dao.Dao;
import org.gym.model.TrainingType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Collection;
import java.util.Optional;

@Service
public class TrainingTypeService {
    private static final Logger logger = LoggerFactory.getLogger(TrainingTypeService.class);

    private Dao<TrainingType> trainingTypeDao;

    @Autowired
    public void setTrainingTypeDao(Dao<TrainingType> trainingTypeDao) {
        this.trainingTypeDao = trainingTypeDao;
    }

    public Collection<TrainingType> getAllTrainingTypes() {
        return trainingTypeDao.findAll();
    }

    public Optional<TrainingType> getTrainingTypeById(Long id) {
        validateId(id);

        logger.debug("Selecting training type with id: {}", id);
        return trainingTypeDao.findById(id);
    }

    public TrainingType createTrainingType(TrainingType trainingType) {
        validateTrainingTypeForCreate(trainingType);

        TrainingType savedTrainingType = trainingTypeDao.save(trainingType);
        logger.info("Created training type with name: {}", savedTrainingType.getTrainingTypeName());
        return savedTrainingType;
    }

    private void validateTrainingTypeForCreate(TrainingType trainingType) {
        if (trainingType == null) {
            throw new IllegalArgumentException("TrainingType must not be null");
        }

        if (trainingType.getTrainingTypeName() == null || trainingType.getTrainingTypeName().isBlank()) {
            throw new IllegalArgumentException("Training type name must not be blank");
        }
    }

    private void validateId(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Id must not be null");
        }
    }
}
