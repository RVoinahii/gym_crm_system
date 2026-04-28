package org.gym.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.gym.model.Trainer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

class TrainerDaoTest {
    private TrainerDao trainerDao;
    private Map<Long, Trainer> storage;

    @BeforeEach
    void setUp() {
        trainerDao = new TrainerDao();
        storage = new HashMap<>();
        trainerDao.setStorage(storage);
    }

    @Test
    void findAll_ShouldReturnAllTrainers() {
        //Given
        Trainer trainer1 = new Trainer();
        trainer1.setId(1L);
        Trainer trainer2 = new Trainer();
        trainer2.setId(2L);
        storage.put(1L, trainer1);
        storage.put(2L, trainer2);

        //When
        Collection<Trainer> result = trainerDao.findAll();

        //Then
        assertEquals(2, result.size());
        assertTrue(result.contains(trainer1));
        assertTrue(result.contains(trainer2));
    }

    @Test
    void findById_ShouldReturnTrainer_WhenExists() {
        //Given
        Trainer trainer = new Trainer();
        trainer.setId(1L);
        storage.put(1L, trainer);

        //When
        Optional<Trainer> result = trainerDao.findById(1L);

        //Then
        assertTrue(result.isPresent());
        assertEquals(trainer, result.get());
    }

    @Test
    void findById_ShouldReturnEmpty_WhenNotExists() {
        //When
        Optional<Trainer> result = trainerDao.findById(1L);

        //Then
        assertFalse(result.isPresent());
    }

    @Test
    void save_ShouldGenerateId_WhenIdIsNull() {
        //Given
        Trainer trainer = new Trainer();

        //When
        Trainer saved = trainerDao.save(trainer);

        //Then
        assertNotNull(saved.getId());
        assertEquals(saved, storage.get(saved.getId()));
    }

    @Test
    void update_ShouldUpdateTrainer_WhenExists() {
        //Given
        Trainer trainer = new Trainer();
        trainer.setId(1L);
        trainer.setFirstName("Old");
        storage.put(1L, trainer);

        Trainer updatedTrainer = new Trainer();
        updatedTrainer.setId(1L);
        updatedTrainer.setFirstName("New");

        //When
        Trainer result = trainerDao.update(updatedTrainer);

        //Then
        assertEquals("New", storage.get(1L).getFirstName());
        assertEquals(updatedTrainer, result);
    }

    @Test
    void delete_ShouldRemoveTrainer_WhenExists() {
        //Given
        Trainer trainer = new Trainer();
        trainer.setId(1L);
        storage.put(1L, trainer);

        //When
        trainerDao.delete(1L);

        //Then
        assertFalse(storage.containsKey(1L));
    }
}
