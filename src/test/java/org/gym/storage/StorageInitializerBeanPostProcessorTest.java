package org.gym.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.gym.model.Trainee;
import org.gym.model.Trainer;
import org.gym.model.Training;
import org.gym.model.TrainingType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.test.util.ReflectionTestUtils;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

@ExtendWith(MockitoExtension.class)
class StorageInitializerBeanPostProcessorTest {
    @Mock
    private ResourceLoader resourceLoader;

    @Mock
    private Resource resource;

    @Mock
    private Storage storage;

    @InjectMocks
    private StorageInitializerBeanPostProcessor processor;

    private final String dataPath = "test-data.json";

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(processor, "dataPath", dataPath);
    }

    @Test
    void postProcessAfterInitialization_ShouldReturnSameBean_WhenNotStorage() {
        //Given
        Object bean = new Object();
        String beanName = "someBean";

        //When
        Object result = processor.postProcessAfterInitialization(bean, beanName);

        //Then
        assertSame(bean, result);
        verifyNoInteractions(resourceLoader);
    }

    @Test
    void postProcessAfterInitialization_ShouldInitializeStorage_WhenBeanIsStorage() throws IOException {
        //Given
        String json = """
                {
                  "trainees": [{"id": 1, "firstName": "John", "lastName": "Doe"}],
                  "trainers": [{"id": 2, "firstName": "Bob", "lastName": "Doe"}],
                  "trainingTypes": [{"id": 1, "trainingTypeName": "Yoga"}],
                  "trainings": [{"id": 1, "trainingName": "Morning Yoga", "traineeId": 1, "trainerId": 2}]
                }
                """;
        InputStream inputStream = new ByteArrayInputStream(json.getBytes());
        
        Map<Long, Trainee> traineeMap = new HashMap<>();
        Map<Long, Trainer> trainerMap = new HashMap<>();
        Map<Long, TrainingType> trainingTypeMap = new HashMap<>();
        Map<Long, Training> trainingMap = new HashMap<>();

        when(storage.getTrainees()).thenReturn(traineeMap);
        when(storage.getTrainers()).thenReturn(trainerMap);
        when(storage.getTrainingTypes()).thenReturn(trainingTypeMap);
        when(storage.getTrainings()).thenReturn(trainingMap);

        when(resourceLoader.getResource("classpath:" + dataPath)).thenReturn(resource);
        when(resource.getInputStream()).thenReturn(inputStream);

        //When
        Object result = processor.postProcessAfterInitialization(storage, "storageBean");

        //Then
        assertSame(storage, result);
        assertEquals(1, traineeMap.size());
        assertEquals(1, trainerMap.size());
        assertEquals(1, trainingTypeMap.size());
        assertEquals(1, trainingMap.size());
        
        assertEquals("John", traineeMap.get(1L).getFirstName());
        assertEquals("Bob", trainerMap.get(2L).getFirstName());
        assertEquals("Yoga", trainingTypeMap.get(1L).getTrainingTypeName());
        assertEquals("Morning Yoga", trainingMap.get(1L).getTrainingName());
    }

    @Test
    void postProcessAfterInitialization_ShouldHandleNullData_WhenJsonIsEmpty() throws IOException {
        //Given
        String json = "{}";
        InputStream inputStream = new ByteArrayInputStream(json.getBytes());

        Map<Long, Trainee> traineeMap = new HashMap<>();
        Map<Long, Trainer> trainerMap = new HashMap<>();
        Map<Long, TrainingType> trainingTypeMap = new HashMap<>();
        Map<Long, Training> trainingMap = new HashMap<>();

        when(storage.getTrainees()).thenReturn(traineeMap);
        when(storage.getTrainers()).thenReturn(trainerMap);
        when(storage.getTrainingTypes()).thenReturn(trainingTypeMap);
        when(storage.getTrainings()).thenReturn(trainingMap);

        when(resourceLoader.getResource("classpath:" + dataPath)).thenReturn(resource);
        when(resource.getInputStream()).thenReturn(inputStream);

        //When
        Object result = processor.postProcessAfterInitialization(storage, "storageBean");

        //Then
        assertSame(storage, result);
        assertEquals(0, traineeMap.size());
        assertEquals(0, trainerMap.size());
        assertEquals(0, trainingTypeMap.size());
        assertEquals(0, trainingMap.size());
    }

    @Test
    void postProcessAfterInitialization_ShouldHandleIOException_WhenResourceLoadingFails() throws IOException {
        //Given
        when(resourceLoader.getResource(anyString())).thenReturn(resource);
        when(resource.getInputStream()).thenThrow(new IOException("File not found"));

        //When
        Object result = processor.postProcessAfterInitialization(storage, "storageBean");

        //Then
        assertSame(storage, result);
        verify(storage, never()).getTrainees();
    }
}
