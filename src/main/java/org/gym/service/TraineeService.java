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
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class TraineeService {
    private static final Logger logger = LoggerFactory.getLogger(TraineeService.class);

    private TraineeDao traineeDao;
    private TrainerDao trainerDao;
    private UserService userService;

    @Autowired
    public void setTraineeDao(TraineeDao traineeDao) {
        this.traineeDao = traineeDao;
    }

    @Autowired
    public void setTrainerDao(TrainerDao trainerDao) {
        this.trainerDao = trainerDao;
    }

    @Autowired
    public void setUserService(UserService userService) {
        this.userService = userService;
    }

    public Trainee getByUsername(String username, String password, String traineeUsername) {
        auth(username, password);
        return traineeDao.findByUsername(traineeUsername)
                .orElseThrow(() -> new IllegalArgumentException("Trainee with username: "
                        + username + " not found"));
    }

    public List<Training> getTrainings(
            String username,
            String password,
            LocalDate from,
            LocalDate to,
            String trainerName,
            String type
    ) {
        auth(username, password);

        return traineeDao.findTrainingsByCriteria(
                username, from, to, trainerName, type
        );
    }

    public List<Trainer> getNotAssignedTrainers(String username, String password) {
        auth(username, password);
        return trainerDao.findTrainersNotAssignedToTrainee(username);
    }

    @Transactional
    public CreatedProfileResponseDto<Trainee> create(Trainee trainee) {
        validateTrainee(trainee);

        String username = userService.generateUsername(
                trainee.getFirstName(),
                trainee.getLastName(),
                getAllUsernames()
        );

        String rawPassword = userService.generatePassword();

        trainee.setUsername(username);
        trainee.setPassword(userService.hashPassword(rawPassword));
        trainee.setActive(true);

        Trainee saved = traineeDao.save(trainee);

        logger.info("Created trainee {} with id {}", username, saved.getId());

        return new CreatedProfileResponseDto<>(saved, rawPassword);
    }

    @Transactional
    public Trainee update(String username, String password, Trainee data) {
        Trainee trainee = auth(username, password);

        validateTrainee(data);

        trainee.setFirstName(data.getFirstName());
        trainee.setLastName(data.getLastName());
        trainee.setDateOfBirth(data.getDateOfBirth());
        trainee.setAddress(data.getAddress());

        return traineeDao.update(trainee);
    }

    @Transactional
    public void changePassword(String username, String oldPassword, String newPassword) {
        Trainee trainee = auth(username, oldPassword);

        if (newPassword == null || newPassword.isBlank()) {
            throw new IllegalArgumentException("Password is blank");
        }

        trainee.setPassword(userService.hashPassword(newPassword));
        traineeDao.update(trainee);
    }

    @Transactional
    public void activate(String username, String password) {
        Trainee trainee = auth(username, password);

        if (trainee.isActive()) {
            logger.warn("Trainee {} is already active", username);
            throw new IllegalArgumentException("Already active");
        }

        trainee.setActive(true);
        traineeDao.update(trainee);
        logger.info("Activated trainee {} with id {}", username, trainee.getId());
    }

    @Transactional
    public void deactivate(String username, String password) {
        Trainee trainee = auth(username, password);

        if (!trainee.isActive()) {
            logger.warn("Trainee {} is already inactive", username);
            throw new IllegalArgumentException("Already inactive");
        }

        trainee.setActive(false);
        traineeDao.update(trainee);
        logger.info("Deactivated trainee {} with id {}", username, trainee.getId());
    }

    @Transactional
    public Trainee updateTrainers(String username, String password, List<String> trainerUsernames) {
        Trainee trainee = auth(username, password);
        
        Set<Trainer> trainers = trainerUsernames.stream()
                .map(u -> trainerDao.findByUsername(u)
                        .orElseThrow(() -> new IllegalArgumentException("Trainer with username: "
                                + u + " not found")))
                .collect(Collectors.toSet());
        
        trainee.setTrainers(trainers);
        return traineeDao.update(trainee);
    }

    @Transactional
    public void delete(String username, String password) {
        Trainee trainee = auth(username, password);
        traineeDao.delete(trainee);
        logger.info("Deleted trainee {}", username);
    }

    private Trainee auth(String username, String password) {
        if (username == null || password == null) {
            throw new IllegalArgumentException("Username and password are required");
        }
        Trainee trainee = traineeDao.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));

        if (!userService.matches(password, trainee.getPassword())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        return trainee;
    }

    private Collection<String> getAllUsernames() {
        return Stream.concat(
                traineeDao.findAll().stream().map(Trainee::getUsername),
                trainerDao.findAll().stream().map(Trainer::getUsername)
        ).collect(Collectors.toSet());
    }

    private void validateTrainee(Trainee trainee) {
        if (trainee == null 
                || isBlank(trainee.getFirstName()) 
                || isBlank(trainee.getLastName())) {
            throw new IllegalArgumentException("First name and Last name are required");
        }
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
