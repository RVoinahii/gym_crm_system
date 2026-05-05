package org.gym.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.gym.model.Training;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class TrainingDaoTest {
    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private TrainingDao trainingDao;

    @Test
    void findAll_WhenCalled_ShouldReturnList() {
        //Given
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        CriteriaQuery<Training> cq = mock(CriteriaQuery.class);
        Root<Training> root = mock(Root.class);
        TypedQuery<Training> query = mock(TypedQuery.class);

        when(entityManager.getCriteriaBuilder()).thenReturn(cb);
        when(cb.createQuery(Training.class)).thenReturn(cq);
        when(cq.from(Training.class)).thenReturn(root);
        when(entityManager.createQuery(cq)).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of(new Training()));

        //When
        List<Training> result = trainingDao.findAll();

        //Then
        assertEquals(1, result.size());
    }

    @Test
    void findById_WhenExists_ShouldReturnTraining() {
        //Given
        Long id = 1L;
        Training training = new Training();
        training.setId(id);
        when(entityManager.find(Training.class, id)).thenReturn(training);

        //When
        Optional<Training> result = trainingDao.findById(id);

        //Then
        assertTrue(result.isPresent());
        assertEquals(training, result.get());
        verify(entityManager).find(Training.class, id);
    }

    @Test
    void save_WhenCalled_ShouldCallPersist() {
        //Given
        Training training = new Training();

        //When
        trainingDao.save(training);

        //Then
        verify(entityManager).persist(training);
    }

    @Test
    void update_WhenCalled_ShouldCallMerge() {
        //Given
        Training training = new Training();
        when(entityManager.merge(training)).thenReturn(training);

        //When
        trainingDao.update(training);

        //Then
        verify(entityManager).merge(training);
    }

    @Test
    void delete_WhenCalled_ShouldCallMergeAndRemove() {
        //Given
        Training training = new Training();
        when(entityManager.contains(training)).thenReturn(false);
        when(entityManager.merge(training)).thenReturn(training);

        //When
        trainingDao.delete(training);

        //Then
        verify(entityManager).merge(training);
        verify(entityManager).remove(training);
    }
}
