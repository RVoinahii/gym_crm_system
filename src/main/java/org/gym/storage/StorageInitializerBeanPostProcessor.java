package org.gym.storage;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.gym.model.Trainee;
import org.gym.model.Trainer;
import org.gym.model.Training;
import org.gym.model.TrainingType;
import org.gym.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class StorageInitializerBeanPostProcessor implements BeanPostProcessor {
    private static final Logger logger = LoggerFactory.getLogger(StorageInitializerBeanPostProcessor.class);

    @Autowired
    private ResourceLoader resourceLoader;

    @Value("${storage.data.path}")
    private String dataPath;

    private final ObjectMapper objectMapper;

    public StorageInitializerBeanPostProcessor() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        if (bean instanceof Storage storage) {
            initStorage(storage);
        }
        return bean;
    }

    private void initStorage(Storage storage) {
        logger.info("Initializing storage from file: {}", dataPath);

        try (InputStream inputStream = resourceLoader
                .getResource("classpath:" + dataPath)
                .getInputStream()) {
            StorageData data = objectMapper.readValue(inputStream, StorageData.class);

            if (data.trainees != null) {
                storage.getTrainees().putAll(data.trainees.stream()
                        .collect(Collectors.toMap(User::getId, Function.identity())));
            }
            if (data.trainers != null) {
                storage.getTrainers().putAll(data.trainers.stream()
                        .collect(Collectors.toMap(User::getId, Function.identity())));
            }
            if (data.trainingTypes != null) {
                storage.getTrainingTypes().putAll(data.trainingTypes.stream()
                        .collect(Collectors.toMap(TrainingType::getId, Function.identity())));
            }
            if (data.trainings != null) {
                storage.getTrainings().putAll(data.trainings.stream()
                        .collect(Collectors.toMap(Training::getId, Function.identity())));
            }

            logger.info(
                    "Storage initialized successfully. Loaded {} trainees, {} trainers, {} training types, {} trainings.",
                    storage.getTrainees().size(),
                    storage.getTrainers().size(),
                    storage.getTrainingTypes().size(),
                    storage.getTrainings().size()
            );

        } catch (IOException e) {
            logger.error("Failed to initialize storage from file: {}", dataPath, e);
        }
    }

    private static class StorageData {
        public List<Trainee> trainees;
        public List<Trainer> trainers;
        public List<Training> trainings;
        public List<TrainingType> trainingTypes;
    }
}