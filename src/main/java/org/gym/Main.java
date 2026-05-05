package org.gym;

import org.gym.config.AppConfig;
import org.gym.dto.CreatedProfileResponseDto;
import org.gym.facade.GymFacade;
import org.gym.model.Trainee;
import org.gym.model.Trainer;
import org.gym.model.Training;
import org.gym.model.TrainingType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import java.time.LocalDate;

public class Main {
    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        logger.info("Starting Gym CRM Application...");
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class);

        GymFacade facade = context.getBean(GymFacade.class);

        System.out.println("\n" + "=".repeat(50));
        System.out.println("GYM CRM INITIAL DATA REPORT (FROM SQL)");
        System.out.println("=".repeat(50));

        System.out.println("\nTRAINING TYPES:");
        facade.getAllTrainingTypes().forEach(t ->
                System.out.printf("- [%d] %s%n", t.getId(), t.getTrainingTypeName()));

        System.out.println("\nFETCHING SPECIFIC DATA FROM DB");

        String demoPassword = "password123";
        Trainee romanTrainee = facade.getTraineeByUsername("Roman.Trainee",
                demoPassword, "Roman.Trainee");
        System.out.printf("Found Trainee: %s | Active: %b%n", romanTrainee.getFirstName()
                + " " + romanTrainee.getLastName(), romanTrainee.isActive());

        Trainer ivanTrainer = facade.getTrainerByUsername("Ivan.Trainer",
                demoPassword, "Ivan.Trainer");
        System.out.printf("Found Trainer: %s | Specialization: %s%n",
                ivanTrainer.getFirstName() + " " + ivanTrainer.getLastName(),
                ivanTrainer.getSpecialization().getTrainingTypeName());

        System.out.println("\n" + "=".repeat(50));
        System.out.println("CREATING NEW ENTITIES");
        System.out.println("=".repeat(50));

        TrainingType yogaType = facade.getAllTrainingTypes().stream()
                .filter(t -> t.getTrainingTypeName().equals("Yoga"))
                .findFirst()
                .orElse(null);

        Trainee trainee = new Trainee();
        trainee.setFirstName("New");
        trainee.setLastName("Trainee");
        trainee.setAddress("Kyiv, Ukraine");
        trainee.setDateOfBirth(LocalDate.of(1995, 5, 20));
        CreatedProfileResponseDto<Trainee> traineeResponse = facade.createTrainee(trainee);
        Trainee createdTrainee = traineeResponse.profile();
        System.out.println("Created Trainee Profile: " + createdTrainee);
        System.out.println("Generated Password for Trainee: "
                + traineeResponse.generatedPassword());

        Trainer trainer = new Trainer();
        trainer.setFirstName("New");
        trainer.setLastName("Trainer");
        trainer.setSpecialization(yogaType);
        CreatedProfileResponseDto<Trainer> trainerResponse = facade.createTrainer(trainer);
        Trainer createdTrainer = trainerResponse.profile();
        System.out.println("Created Trainer Profile: " + createdTrainer);
        System.out.println("Generated Password for Trainer: "
                + trainerResponse.generatedPassword());

        Training training = new Training();
        training.setTrainingName("New Morning Yoga");
        training.setTrainee(createdTrainee);
        training.setTrainer(createdTrainer);
        training.setTrainingType(yogaType);
        training.setTrainingDate(LocalDate.now().plusDays(1));
        training.setTrainingDuration(60);
        Training createdTraining = facade.createTraining(createdTrainee.getUsername(),
                traineeResponse.generatedPassword(), training);
        System.out.println("Created Training: " + createdTraining);

        System.out.println("\n" + "=".repeat(50));

        context.close();
    }
}