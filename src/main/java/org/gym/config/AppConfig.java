package org.gym.config;

import org.gym.model.Trainee;
import org.gym.model.Trainer;
import org.gym.model.Training;
import org.gym.model.TrainingType;
import org.gym.storage.Storage;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;
import java.util.Map;

@Configuration
@ComponentScan("org.gym")
@PropertySource("classpath:application.properties")
public class AppConfig {
    @Bean
    public static PropertySourcesPlaceholderConfigurer propertySourcesPlaceholderConfigurer() {
        return new PropertySourcesPlaceholderConfigurer();
    }

    @Bean
    public Map<Long, Trainee> traineeStorage(Storage storage) {
        return storage.getTrainees();
    }

    @Bean
    public Map<Long, Trainer> trainerStorage(Storage storage) {
        return storage.getTrainers();
    }

    @Bean
    public Map<Long, Training> trainingStorage(Storage storage) {
        return storage.getTrainings();
    }

    @Bean
    public Map<Long, TrainingType> trainingTypeStorage(Storage storage) {
        return storage.getTrainingTypes();
    }
}
