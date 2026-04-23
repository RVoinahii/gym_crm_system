package org.gym.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.gym.model.TrainingType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

class TrainingTypeDaoTest {
    private TrainingTypeDao trainingTypeDao;
    private Map<Long, TrainingType> storage;

    @BeforeEach
    void setUp() {
        trainingTypeDao = new TrainingTypeDao();
        storage = new HashMap<>();
        trainingTypeDao.setStorage(storage);
    }

    @Test
    void findAll_ShouldReturnAllTrainingTypes() {
        //Given
        TrainingType type1 = new TrainingType();
        type1.setId(1L);
        TrainingType type2 = new TrainingType();
        type2.setId(2L);
        storage.put(1L, type1);
        storage.put(2L, type2);

        //When
        Collection<TrainingType> result = trainingTypeDao.findAll();

        //Then
        assertEquals(2, result.size());
        assertTrue(result.contains(type1));
        assertTrue(result.contains(type2));
    }

    @Test
    void findById_ShouldReturnTrainingType_WhenExists() {
        //Given
        TrainingType type = new TrainingType();
        type.setId(1L);
        storage.put(1L, type);

        //When
        Optional<TrainingType> result = trainingTypeDao.findById(1L);

        //Then
        assertTrue(result.isPresent());
        assertEquals(type, result.get());
    }

    @Test
    void save_ShouldGenerateId_WhenIdIsNull() {
        //Given
        TrainingType type = new TrainingType();

        //When
        TrainingType saved = trainingTypeDao.save(type);

        //Then
        assertNotNull(saved.getId());
        assertEquals(saved, storage.get(saved.getId()));
    }
}
