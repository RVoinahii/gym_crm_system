package org.gym.service;

import org.gym.dao.Dao;
import org.gym.model.Trainee;
import org.gym.model.Trainer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Collection;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class TraineeService {
    private static final Logger logger = LoggerFactory.getLogger(TraineeService.class);

    private Dao<Trainee> traineeDao;
    private Dao<Trainer> trainerDao;
    private UserService userService;

    @Autowired
    public void setTraineeDao(Dao<Trainee> traineeDao) {
        this.traineeDao = traineeDao;
    }

    @Autowired
    public void setTrainerDao(Dao<Trainer> trainerDao) {
        this.trainerDao = trainerDao;
    }

    @Autowired
    public void setUserService(UserService userService) {
        this.userService = userService;
    }

    public Collection<Trainee> getAllTrainees() {
        return traineeDao.findAll();
    }

    public Optional<Trainee> getTraineeById(Long id) {
        validateId(id);

        logger.debug("Selecting trainee profile with id: {}", id);
        return traineeDao.findById(id);
    }

    public Trainee createTrainee(Trainee trainee) {
        validateTraineeForCreate(trainee);

        trainee.setUsername(
                userService.generateUsername(
                        trainee.getFirstName(),
                        trainee.getLastName(),
                        getAllExistingUsernames()
                )
        );
        trainee.setPassword(userService.generatePassword());

        Trainee savedTrainee = traineeDao.save(trainee);
        logger.info("Created trainee profile with username: {}", savedTrainee.getUsername());
        return savedTrainee;
    }

    public Trainee updateTrainee(Trainee trainee) {
        validateTraineeForUpdate(trainee);

        Trainee updatedTrainee = traineeDao.update(trainee);
        logger.info("Updated trainee profile with id: {}", updatedTrainee.getId());
        return updatedTrainee;
    }

    public void deleteTrainee(Long id) {
        validateId(id);

        traineeDao.delete(id);
        logger.info("Deleted trainee profile with id: {}", id);
    }

    private Collection<String> getAllExistingUsernames() {
        return Stream.concat(
                        traineeDao.findAll().stream().map(Trainee::getUsername),
                        trainerDao.findAll().stream().map(Trainer::getUsername)
                )
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    private void validateTraineeForCreate(Trainee trainee) {
        if (trainee == null) {
            throw new IllegalArgumentException("Trainee must not be null");
        }

        if (isBlank(trainee.getFirstName())) {
            throw new IllegalArgumentException("Trainee first name must not be blank");
        }

        if (isBlank(trainee.getLastName())) {
            throw new IllegalArgumentException("Trainee last name must not be blank");
        }
    }

    private void validateTraineeForUpdate(Trainee trainee) {
        if (trainee == null) {
            throw new IllegalArgumentException("Trainee must not be null");
        }

        if (trainee.getId() == null) {
            throw new IllegalArgumentException("Trainee id must not be null");
        }

        if (isBlank(trainee.getFirstName())) {
            throw new IllegalArgumentException("Trainee first name must not be blank");
        }

        if (isBlank(trainee.getLastName())) {
            throw new IllegalArgumentException("Trainee last name must not be blank");
        }
    }

    private void validateId(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Id must not be null");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
