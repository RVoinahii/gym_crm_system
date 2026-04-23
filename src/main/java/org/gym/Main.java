package org.gym;

import org.gym.config.AppConfig;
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
        System.out.println("GYM CRM INITIAL DATA REPORT");
        System.out.println("=".repeat(50));

        System.out.println("\nTRAINEES:");
        facade.getAllTrainees().forEach(t ->
                System.out.printf("- [%d] %-15s | Username: %-20s | Active: %b%n",
                        t.getId(), t.getFirstName() + " " + t.getLastName(), t.getUsername(), t.isActive()));

        System.out.println("\nTRAINERS:");
        facade.getAllTrainers().forEach(t ->
                System.out.printf("- [%d] %-15s | Username: %-20s | Specialization: %s%n",
                        t.getId(), t.getFirstName() + " " + t.getLastName(), t.getUsername(),
                        t.getSpecialization() != null ? t.getSpecialization().getTrainingTypeName() : "N/A"));

        System.out.println("\nTRAININGS:");
        facade.getAllTrainings().forEach(t ->
                System.out.printf("- [%d] %-20s | Date: %s | Duration: %d min%n",
                        t.getId(), t.getTrainingName(), t.getTrainingDate(), t.getTrainingDuration()));

        System.out.println("\nTRAINING TYPES:");
        facade.getAllTrainingTypes().forEach(t ->
                System.out.printf("- [%d] %s%n", t.getId(), t.getTrainingTypeName()));

        System.out.println("\n" + "=".repeat(50));
        System.out.println("CREATING NEW ENTITIES");
        System.out.println("=".repeat(50));

        TrainingType yogaType = new TrainingType();
        yogaType.setTrainingTypeName("Yoga");
        TrainingType createdType = facade.createTrainingType(yogaType);
        System.out.println("\nCreated TrainingType: " + createdType);

        Trainee trainee = new Trainee();
        trainee.setFirstName("Trainee");
        trainee.setLastName("New");
        trainee.setActive(true);
        trainee.setAddress("Kyiv, Ukraine");
        trainee.setDateOfBirth(LocalDate.of(1995, 5, 20));
        Trainee createdTrainee = facade.createTrainee(trainee);
        System.out.println("Created Trainee: " + createdTrainee);

        Trainer trainer = new Trainer();
        trainer.setFirstName("Trainer");
        trainer.setLastName("New");
        trainer.setActive(true);
        trainer.setSpecialization(createdType);
        Trainer createdTrainer = facade.createTrainer(trainer);
        System.out.println("Created Trainer: " + createdTrainer);

        Training training = new Training();
        training.setTrainingName("Morning Yoga");
        training.setTraineeId(createdTrainee.getId());
        training.setTrainerId(createdTrainer.getId());
        training.setTrainingType(createdType);
        training.setTrainingDate(LocalDate.now().plusDays(1));
        training.setTrainingDuration(60);
        Training createdTraining = facade.createTraining(training);
        System.out.println("Created Training: " + createdTraining);

        System.out.println("\n" + "=".repeat(50));

        context.close();
    }
}