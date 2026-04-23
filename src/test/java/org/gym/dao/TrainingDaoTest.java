package org.gym.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.gym.model.Training;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

class TrainingDaoTest {
    private TrainingDao trainingDao;
    private Map<Long, Training> storage;

    @BeforeEach
    void setUp() {
        trainingDao = new TrainingDao();
        storage = new HashMap<>();
        trainingDao.setStorage(storage);
    }

    @Test
    void findAll_ShouldReturnAllTrainings() {
        //Given
        Training training1 = new Training();
        training1.setId(1L);
        Training training2 = new Training();
        training2.setId(2L);
        storage.put(1L, training1);
        storage.put(2L, training2);

        //When
        Collection<Training> result = trainingDao.findAll();

        //Then
        assertEquals(2, result.size());
        assertTrue(result.contains(training1));
        assertTrue(result.contains(training2));
    }

    @Test
    void findById_ShouldReturnTraining_WhenExists() {
        //Given
        Training training = new Training();
        training.setId(1L);
        storage.put(1L, training);

        //When
        Optional<Training> result = trainingDao.findById(1L);

        //Then
        assertTrue(result.isPresent());
        assertEquals(training, result.get());
    }

    @Test
    void save_ShouldGenerateId_WhenIdIsNull() {
        //Given
        Training training = new Training();

        //When
        Training saved = trainingDao.save(training);

        //Then
        assertNotNull(saved.getId());
        assertEquals(saved, storage.get(saved.getId()));
    }

    @Test
    void delete_ShouldRemoveTraining_WhenExists() {
        //Given
        Training training = new Training();
        training.setId(1L);
        storage.put(1L, training);

        //When
        trainingDao.delete(1L);

        //Then
        assertFalse(storage.containsKey(1L));
    }
}
