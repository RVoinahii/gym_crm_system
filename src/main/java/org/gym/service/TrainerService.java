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
public class TrainerService {
    private static final Logger logger = LoggerFactory.getLogger(TrainerService.class);

    private Dao<Trainer> trainerDao;
    private Dao<Trainee> traineeDao;
    private UserService userService;

    @Autowired
    public void setTrainerDao(Dao<Trainer> trainerDao) {
        this.trainerDao = trainerDao;
    }

    @Autowired
    public void setTraineeDao(Dao<Trainee> traineeDao) {
        this.traineeDao = traineeDao;
    }

    @Autowired
    public void setUserService(UserService userService) {
        this.userService = userService;
    }

    public Collection<Trainer> getAllTrainers() {
        return trainerDao.findAll();
    }

    public Optional<Trainer> getTrainerById(Long id) {
        validateId(id);

        logger.debug("Selecting trainer profile with id: {}", id);
        return trainerDao.findById(id);
    }

    public Trainer createTrainer(Trainer trainer) {
        validateTrainerForCreate(trainer);

        trainer.setUsername(
                userService.generateUsername(
                        trainer.getFirstName(),
                        trainer.getLastName(),
                        getAllExistingUsernames()
                )
        );
        trainer.setPassword(userService.generatePassword());

        Trainer savedTrainer = trainerDao.save(trainer);
        logger.info("Created trainer profile with username: {}", savedTrainer.getUsername());
        return savedTrainer;
    }

    public Trainer updateTrainer(Trainer trainer) {
        validateTrainerForUpdate(trainer);

        Trainer updatedTrainer = trainerDao.update(trainer);
        logger.info("Updated trainer profile with id: {}", updatedTrainer.getId());
        return updatedTrainer;
    }

    private Collection<String> getAllExistingUsernames() {
        return Stream.concat(
                        trainerDao.findAll().stream().map(Trainer::getUsername),
                        traineeDao.findAll().stream().map(Trainee::getUsername)
                )
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    private void validateTrainerForCreate(Trainer trainer) {
        if (trainer == null) {
            throw new IllegalArgumentException("Trainer must not be null");
        }
        if (isBlank(trainer.getFirstName())) {
            throw new IllegalArgumentException("Trainer first name must not be blank");
        }
        if (isBlank(trainer.getLastName())) {
            throw new IllegalArgumentException("Trainer last name must not be blank");
        }
    }

    private void validateTrainerForUpdate(Trainer trainer) {
        if (trainer == null) {
            throw new IllegalArgumentException("Trainer must not be null");
        }
        if (trainer.getId() == null) {
            throw new IllegalArgumentException("Trainer id must not be null");
        }
        if (isBlank(trainer.getFirstName())) {
            throw new IllegalArgumentException("Trainer first name must not be blank");
        }
        if (isBlank(trainer.getLastName())) {
            throw new IllegalArgumentException("Trainer last name must not be blank");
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
