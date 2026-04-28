package org.gym.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.gym.model.Trainee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

class TraineeDaoTest {
    private TraineeDao traineeDao;
    private Map<Long, Trainee> storage;

    @BeforeEach
    void setUp() {
        traineeDao = new TraineeDao();
        storage = new HashMap<>();
        traineeDao.setStorage(storage);
    }

    @Test
    void findAll_ShouldReturnAllTrainees() {
        //Given
        Trainee trainee1 = new Trainee();
        trainee1.setId(1L);
        Trainee trainee2 = new Trainee();
        trainee2.setId(2L);
        storage.put(1L, trainee1);
        storage.put(2L, trainee2);

        //When
        Collection<Trainee> result = traineeDao.findAll();

        //Then
        assertEquals(2, result.size());
        assertTrue(result.contains(trainee1));
        assertTrue(result.contains(trainee2));
    }

    @Test
    void findById_ShouldReturnTrainee_WhenExists() {
        //Given
        Trainee trainee = new Trainee();
        trainee.setId(1L);
        storage.put(1L, trainee);

        //When
        Optional<Trainee> result = traineeDao.findById(1L);

        //Then
        assertTrue(result.isPresent());
        assertEquals(trainee, result.get());
    }

    @Test
    void findById_ShouldReturnEmpty_WhenNotExists() {
        //When
        Optional<Trainee> result = traineeDao.findById(1L);

        //Then
        assertFalse(result.isPresent());
    }

    @Test
    void save_ShouldGenerateId_WhenIdIsNull() {
        //Given
        Trainee trainee = new Trainee();

        //When
        Trainee saved = traineeDao.save(trainee);

        //Then
        assertNotNull(saved.getId());
        assertEquals(saved, storage.get(saved.getId()));
    }

    @Test
    void save_ShouldUseExistingId_WhenIdIsProvided() {
        //Given
        Trainee trainee = new Trainee();
        trainee.setId(10L);

        //When
        Trainee saved = traineeDao.save(trainee);

        //Then
        assertEquals(10L, saved.getId());
        assertEquals(saved, storage.get(10L));
    }

    @Test
    void update_ShouldUpdateTrainee_WhenExists() {
        //Given
        Trainee trainee = new Trainee();
        trainee.setId(1L);
        trainee.setFirstName("Old");
        storage.put(1L, trainee);

        Trainee updatedTrainee = new Trainee();
        updatedTrainee.setId(1L);
        updatedTrainee.setFirstName("New");

        //When
        Trainee result = traineeDao.update(updatedTrainee);

        //Then
        assertEquals("New", storage.get(1L).getFirstName());
        assertEquals(updatedTrainee, result);
    }

    @Test
    void update_ShouldThrowException_WhenNotExists() {
        //Given
        Trainee trainee = new Trainee();
        trainee.setId(1L);

        //When & Then
        assertThrows(IllegalArgumentException.class, () -> traineeDao.update(trainee));
    }

    @Test
    void delete_ShouldRemoveTrainee_WhenExists() {
        //Given
        Trainee trainee = new Trainee();
        trainee.setId(1L);
        storage.put(1L, trainee);

        //When
        traineeDao.delete(1L);

        //Then
        assertFalse(storage.containsKey(1L));
    }

    @Test
    void syncIdGenerator_ShouldSetCorrectIdValue() {
        //Given
        Trainee trainee1 = new Trainee();
        trainee1.setId(1L);
        Trainee trainee2 = new Trainee();
        trainee2.setId(5L);
        storage.put(1L, trainee1);
        storage.put(5L, trainee2);
        
        //When
        traineeDao.setStorage(storage);

        Trainee newTrainee = new Trainee();
        Trainee saved = traineeDao.save(newTrainee);

        //Then
        assertEquals(6L, saved.getId());
    }
}
