package org.gym.service;

import org.gym.dao.TraineeDao;
import org.gym.dao.TrainerDao;
import org.gym.dto.CreatedProfileResponseDto;
import org.gym.model.Trainee;
import org.gym.model.Trainer;
import org.gym.model.Training;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class TrainerService {
    private static final Logger logger = LoggerFactory.getLogger(TrainerService.class);

    private TrainerDao trainerDao;
    private TraineeDao traineeDao;
    private UserService userService;

    @Autowired
    public void setTrainerDao(TrainerDao trainerDao) {
        this.trainerDao = trainerDao;
    }

    @Autowired
    public void setTraineeDao(TraineeDao traineeDao) {
        this.traineeDao = traineeDao;
    }

    @Autowired
    public void setUserService(UserService userService) {
        this.userService = userService;
    }

    public Trainer getByUsername(String username, String password, String traineeUsername) {
        auth(username, password);
        return trainerDao.findByUsername(traineeUsername)
                .orElseThrow(() -> new IllegalArgumentException("Trainer with username: "
                        + username + " not found"));
    }

    public List<Training> getTrainings(
            String username,
            String password,
            LocalDate from,
            LocalDate to,
            String traineeName
    ) {
        auth(username, password);

        return trainerDao.findTrainingsByCriteria(
                username, from, to, traineeName
        );
    }

    @Transactional
    public CreatedProfileResponseDto<Trainer> create(Trainer trainer) {
        validateTrainer(trainer);

        String username = userService.generateUsername(
                trainer.getFirstName(),
                trainer.getLastName(),
                getAllUsernames()
        );

        String rawPassword = userService.generatePassword();

        trainer.setUsername(username);
        trainer.setPassword(userService.hashPassword(rawPassword));
        trainer.setActive(true);

        Trainer saved = trainerDao.save(trainer);
        logger.info("Created trainer {} with id {}", username, saved.getId());

        return new CreatedProfileResponseDto<>(saved, rawPassword);
    }

    @Transactional
    public Trainer update(String username, String password, Trainer data) {
        Trainer trainer = auth(username, password);

        validateTrainer(data);

        trainer.setFirstName(data.getFirstName());
        trainer.setLastName(data.getLastName());
        trainer.setSpecialization(data.getSpecialization());

        return trainerDao.update(trainer);
    }

    @Transactional
    public void changePassword(String username, String oldPassword, String newPassword) {
        Trainer trainer = auth(username, oldPassword);

        if (newPassword == null || newPassword.isBlank()) {
            throw new IllegalArgumentException("Password is blank");
        }

        trainer.setPassword(userService.hashPassword(newPassword));
        trainerDao.update(trainer);
    }

    @Transactional
    public void activate(String username, String password) {
        Trainer trainer = auth(username, password);

        if (trainer.isActive()) {
            logger.warn("Trainer {} is already active", username);
            throw new IllegalArgumentException("Already active");
        }

        trainer.setActive(true);
        trainerDao.update(trainer);
        logger.info("Activated trainer {} with id {}", username, trainer.getId());
    }

    @Transactional
    public void deactivate(String username, String password) {
        Trainer trainer = auth(username, password);

        if (!trainer.isActive()) {
            logger.warn("Trainer {} is already inactive", username);
            throw new IllegalArgumentException("Already inactive");
        }

        trainer.setActive(false);
        trainerDao.update(trainer);
        logger.info("Deactivated trainer {} with id {}", username, trainer.getId());
    }

    private Trainer auth(String username, String password) {
        if (username == null || password == null) {
            throw new IllegalArgumentException("Username and password are required");
        }

        Trainer trainer = trainerDao.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));

        if (!userService.matches(password, trainer.getPassword())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        return trainer;
    }

    private Collection<String> getAllUsernames() {
        return Stream.concat(
                trainerDao.findAll().stream().map(Trainer::getUsername),
                traineeDao.findAll().stream().map(Trainee::getUsername)
        ).collect(Collectors.toSet());
    }

    private void validateTrainer(Trainer trainer) {
        if (trainer == null
                || isBlank(trainer.getFirstName())
                || isBlank(trainer.getLastName())
                || trainer.getSpecialization() == null) {
            throw new IllegalArgumentException("First name, Last name and Specialization are required");
        }
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
