package org.gym.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.persistence.EntityManager;
import org.gym.model.TrainingType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class TrainingTypeDaoTest {
    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private TrainingTypeDao trainingTypeDao;

    @Test
    void findById_WhenExists_ShouldReturnTrainingType() {
        //Given
        Long id = 1L;
        TrainingType type = new TrainingType();
        type.setId(id);
        when(entityManager.find(TrainingType.class, id)).thenReturn(type);

        //When
        Optional<TrainingType> result = trainingTypeDao.findById(id);

        //Then
        assertTrue(result.isPresent());
        assertEquals(type, result.get());
        verify(entityManager).find(TrainingType.class, id);
    }

    @Test
    void save_WhenCalled_ShouldThrowException() {
        //Given
        TrainingType type = new TrainingType();

        //When & Then
        UnsupportedOperationException exception = assertThrows(UnsupportedOperationException.class,
                () -> trainingTypeDao.save(type));
        assertEquals("Training types are constant and cannot be created from application", exception.getMessage());
    }

    @Test
    void update_WhenCalled_ShouldThrowException() {
        //Given
        TrainingType type = new TrainingType();

        //When & Then
        UnsupportedOperationException exception = assertThrows(UnsupportedOperationException.class,
                () -> trainingTypeDao.update(type));
        assertEquals("Training types are constant and cannot be updated from application", exception.getMessage());
    }

    @Test
    void delete_WhenCalled_ShouldThrowException() {
        //Given
        TrainingType type = new TrainingType();

        //When & Then
        UnsupportedOperationException exception = assertThrows(UnsupportedOperationException.class,
                () -> trainingTypeDao.delete(type));
        assertEquals("Training types are constant and cannot be deleted from application", exception.getMessage());
    }
}
