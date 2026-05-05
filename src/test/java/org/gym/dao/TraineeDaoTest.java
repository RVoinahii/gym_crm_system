package org.gym.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import org.gym.model.Trainee;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.gym.model.Training;
import java.time.LocalDate;

@ExtendWith(MockitoExtension.class)
class TraineeDaoTest {
    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private TraineeDao traineeDao;

    @Test
    void existsByUsername_WhenCountGreaterThanZero_ShouldReturnTrue() {
        //Given
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        CriteriaQuery<Long> cq = mock(CriteriaQuery.class);
        Root<Trainee> root = mock(Root.class);
        TypedQuery<Long> query = mock(TypedQuery.class);
        Path path = mock(Path.class);
        Predicate predicate = mock(Predicate.class);

        when(entityManager.getCriteriaBuilder()).thenReturn(cb);
        when(cb.createQuery(Long.class)).thenReturn(cq);
        when(cq.from(Trainee.class)).thenReturn(root);
        when(root.get(anyString())).thenReturn(path);
        when(cb.equal(any(Expression.class), anyString())).thenReturn(predicate);
        when(cb.count(root)).thenReturn(mock(Expression.class));
        when(cq.select(any())).thenReturn(cq);
        when(cq.where(any(Predicate.class))).thenReturn(cq);
        when(entityManager.createQuery(cq)).thenReturn(query);
        when(query.getSingleResult()).thenReturn(1L);

        //When
        boolean result = traineeDao.existsByUsername("user");

        //Then
        assertTrue(result);
    }

    @Test
    void findByUsername_WhenFound_ShouldReturnTrainee() {
        //Given
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        CriteriaQuery<Trainee> cq = mock(CriteriaQuery.class);
        Root<Trainee> root = mock(Root.class);
        TypedQuery<Trainee> query = mock(TypedQuery.class);
        Path path = mock(Path.class);
        Predicate predicate = mock(Predicate.class);

        when(entityManager.getCriteriaBuilder()).thenReturn(cb);
        when(cb.createQuery(Trainee.class)).thenReturn(cq);
        when(cq.from(Trainee.class)).thenReturn(root);
        when(root.get(anyString())).thenReturn(path);
        when(cb.equal(any(Expression.class), anyString())).thenReturn(predicate);
        when(cq.select(any())).thenReturn(cq);
        when(cq.where(any(Predicate.class))).thenReturn(cq);
        when(entityManager.createQuery(cq)).thenReturn(query);
        when(query.setMaxResults(anyInt())).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of(new Trainee()));

        //When
        Optional<Trainee> result = traineeDao.findByUsername("user");

        //Then
        assertTrue(result.isPresent());
    }

    @Test
    void findTrainingsByCriteria_WhenCalled_ShouldReturnList() {
        //Given
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        CriteriaQuery<Training> cq = mock(CriteriaQuery.class);
        Root<Training> root = mock(Root.class);
        TypedQuery<Training> query = mock(TypedQuery.class);
        Join join = mock(Join.class);
        Path path = mock(Path.class);
        Predicate predicate = mock(Predicate.class);
        Expression<String> expression = mock(Expression.class);

        when(entityManager.getCriteriaBuilder()).thenReturn(cb);
        when(cb.createQuery(Training.class)).thenReturn(cq);
        when(cq.from(Training.class)).thenReturn(root);
        when(root.join(anyString())).thenReturn(join);
        when(join.get(anyString())).thenReturn(path);
        when(root.get(anyString())).thenReturn(path);

        when(cb.equal(any(Expression.class), anyString())).thenReturn(predicate);
        when(cb.greaterThanOrEqualTo(any(Expression.class), any(LocalDate.class))).thenReturn(predicate);
        when(cb.lessThanOrEqualTo(any(Expression.class), any(LocalDate.class))).thenReturn(predicate);
        when(cb.like(any(Expression.class), anyString())).thenReturn(predicate);
        when(cb.lower(any(Expression.class))).thenReturn(expression);
        when(cb.or(any(Predicate[].class))).thenReturn(predicate);
        when(cb.and(any(Predicate[].class))).thenReturn(predicate);
        when(cb.concat(any(Expression.class), anyString())).thenReturn(expression);
        when(cb.concat(any(Expression.class), any(Expression.class))).thenReturn(expression);
        
        when(cq.select(any())).thenReturn(cq);
        when(cq.where(any(Predicate.class))).thenReturn(cq);
        when(entityManager.createQuery(cq)).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of(new Training()));

        //When
        List<Training> result = traineeDao.findTrainingsByCriteria(
                "user", LocalDate.now(), LocalDate.now(), "trainer", "type");

        //Then
        assertEquals(1, result.size());
    }

    @Test
    void findAll_WhenCalled_ShouldReturnList() {
        //Given
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        CriteriaQuery<Trainee> cq = mock(CriteriaQuery.class);
        Root<Trainee> root = mock(Root.class);
        TypedQuery<Trainee> query = mock(TypedQuery.class);

        when(entityManager.getCriteriaBuilder()).thenReturn(cb);
        when(cb.createQuery(Trainee.class)).thenReturn(cq);
        when(cq.from(Trainee.class)).thenReturn(root);
        when(entityManager.createQuery(cq)).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of(new Trainee()));

        //When
        List<Trainee> result = traineeDao.findAll();

        //Then
        assertEquals(1, result.size());
        verify(entityManager).createQuery(cq);
    }

    @Test
    void findById_WhenExists_ShouldReturnTrainee() {
        //Given
        Long id = 1L;
        Trainee trainee = new Trainee();
        trainee.setId(id);
        when(entityManager.find(Trainee.class, id)).thenReturn(trainee);

        //When
        Optional<Trainee> result = traineeDao.findById(id);

        //Then
        assertTrue(result.isPresent());
        assertEquals(trainee, result.get());
        verify(entityManager).find(Trainee.class, id);
    }

    @Test
    void save_WhenCalled_ShouldCallPersist() {
        //Given
        Trainee trainee = new Trainee();

        //When
        traineeDao.save(trainee);

        //Then
        verify(entityManager).persist(trainee);
    }

    @Test
    void update_WhenCalled_ShouldCallMerge() {
        //Given
        Trainee trainee = new Trainee();
        when(entityManager.merge(trainee)).thenReturn(trainee);

        //When
        traineeDao.update(trainee);

        //Then
        verify(entityManager).merge(trainee);
    }

    @Test
    void delete_WhenManaged_ShouldCallRemove() {
        //Given
        Trainee trainee = new Trainee();
        when(entityManager.contains(trainee)).thenReturn(true);

        //When
        traineeDao.delete(trainee);

        //Then
        verify(entityManager).remove(trainee);
    }

    @Test
    void delete_WhenUnmanaged_ShouldCallMergeAndRemove() {
        //Given
        Trainee trainee = new Trainee();
        when(entityManager.contains(trainee)).thenReturn(false);
        when(entityManager.merge(trainee)).thenReturn(trainee);

        //When
        traineeDao.delete(trainee);

        //Then
        verify(entityManager).merge(trainee);
        verify(entityManager).remove(trainee);
    }
}
