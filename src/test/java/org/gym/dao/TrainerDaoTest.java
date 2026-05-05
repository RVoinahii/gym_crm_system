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
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.gym.model.Trainer;
import org.gym.model.Training;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class TrainerDaoTest {
    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private TrainerDao trainerDao;

    @Test
    void existsByUsername_WhenCountGreaterThanZero_ShouldReturnTrue() {
        //Given
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        CriteriaQuery<Long> cq = mock(CriteriaQuery.class);
        Root<Trainer> root = mock(Root.class);
        TypedQuery<Long> query = mock(TypedQuery.class);
        Path path = mock(Path.class);
        Predicate predicate = mock(Predicate.class);

        when(entityManager.getCriteriaBuilder()).thenReturn(cb);
        when(cb.createQuery(Long.class)).thenReturn(cq);
        when(cq.from(Trainer.class)).thenReturn(root);
        when(root.get(anyString())).thenReturn(path);
        when(cb.equal(any(Expression.class), anyString())).thenReturn(predicate);
        when(cb.count(root)).thenReturn(mock(Expression.class));
        when(cq.select(any())).thenReturn(cq);
        when(cq.where(any(Predicate.class))).thenReturn(cq);
        when(entityManager.createQuery(cq)).thenReturn(query);
        when(query.getSingleResult()).thenReturn(1L);

        //When
        boolean result = trainerDao.existsByUsername("user");

        //Then
        assertTrue(result);
    }

    @Test
    void findByUsername_WhenFound_ShouldReturnTrainer() {
        //Given
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        CriteriaQuery<Trainer> cq = mock(CriteriaQuery.class);
        Root<Trainer> root = mock(Root.class);
        TypedQuery<Trainer> query = mock(TypedQuery.class);
        Path path = mock(Path.class);
        Predicate predicate = mock(Predicate.class);

        when(entityManager.getCriteriaBuilder()).thenReturn(cb);
        when(cb.createQuery(Trainer.class)).thenReturn(cq);
        when(cq.from(Trainer.class)).thenReturn(root);
        when(root.get(anyString())).thenReturn(path);
        when(cb.equal(any(Expression.class), anyString())).thenReturn(predicate);
        when(cq.select(any())).thenReturn(cq);
        when(cq.where(any(Predicate.class))).thenReturn(cq);
        when(entityManager.createQuery(cq)).thenReturn(query);
        when(query.setMaxResults(anyInt())).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of(new Trainer()));

        //When
        Optional<Trainer> result = trainerDao.findByUsername("user");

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
        List<Training> result = trainerDao.findTrainingsByCriteria(
                "user", LocalDate.now(), LocalDate.now(), "trainee");

        //Then
        assertEquals(1, result.size());
    }

    @Test
    void findTrainersNotAssignedToTrainee_WhenCalled_ShouldReturnList() {
        //Given
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        CriteriaQuery<Trainer> cq = mock(CriteriaQuery.class);
        Root<Trainer> root = mock(Root.class);
        Subquery subquery = mock(Subquery.class);
        Root subRoot = mock(Root.class);
        Join subJoin = mock(Join.class);
        TypedQuery<Trainer> query = mock(TypedQuery.class);
        Path path = mock(Path.class);
        Predicate predicate = mock(Predicate.class);

        when(entityManager.getCriteriaBuilder()).thenReturn(cb);
        when(cb.createQuery(Trainer.class)).thenReturn(cq);
        when(cq.from(Trainer.class)).thenReturn(root);
        when(cq.subquery(Long.class)).thenReturn(subquery);
        when(subquery.from(any(Class.class))).thenReturn(subRoot);
        when(subRoot.join(anyString())).thenReturn(subJoin);
        when(subJoin.get(anyString())).thenReturn(path);
        when(subRoot.get(anyString())).thenReturn(path);
        when(subquery.select(any())).thenReturn(subquery);
        when(subquery.where(any(Predicate.class))).thenReturn(subquery);
        when(cb.equal(any(Expression.class), anyString())).thenReturn(predicate);
        when(root.get(anyString())).thenReturn(path);
        when(path.in(any(Expression[].class))).thenReturn(mock(CriteriaBuilder.In.class));
        when(cb.not(any(Predicate.class))).thenReturn(predicate);

        when(cq.select(any())).thenReturn(cq);
        when(cq.where(any(Predicate.class))).thenReturn(cq);
        when(entityManager.createQuery(cq)).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of(new Trainer()));

        //When
        List<Trainer> result = trainerDao.findTrainersNotAssignedToTrainee("user");

        //Then
        assertEquals(1, result.size());
    }

    @Test
    void findAll_WhenCalled_ShouldReturnList() {
        //Given
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        CriteriaQuery<Trainer> cq = mock(CriteriaQuery.class);
        Root<Trainer> root = mock(Root.class);
        TypedQuery<Trainer> query = mock(TypedQuery.class);

        when(entityManager.getCriteriaBuilder()).thenReturn(cb);
        when(cb.createQuery(Trainer.class)).thenReturn(cq);
        when(cq.from(Trainer.class)).thenReturn(root);
        when(entityManager.createQuery(cq)).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of(new Trainer()));

        //When
        List<Trainer> result = trainerDao.findAll();

        //Then
        assertEquals(1, result.size());
    }

    @Test
    void findById_WhenExists_ShouldReturnTrainer() {
        //Given
        Long id = 1L;
        Trainer trainer = new Trainer();
        trainer.setId(id);
        when(entityManager.find(Trainer.class, id)).thenReturn(trainer);

        //When
        Optional<Trainer> result = trainerDao.findById(id);

        //Then
        assertTrue(result.isPresent());
        assertEquals(trainer, result.get());
        verify(entityManager).find(Trainer.class, id);
    }

    @Test
    void save_WhenCalled_ShouldCallPersist() {
        //Given
        Trainer trainer = new Trainer();

        //When
        trainerDao.save(trainer);

        //Then
        verify(entityManager).persist(trainer);
    }

    @Test
    void update_WhenCalled_ShouldCallMerge() {
        //Given
        Trainer trainer = new Trainer();
        when(entityManager.merge(trainer)).thenReturn(trainer);

        //When
        trainerDao.update(trainer);

        //Then
        verify(entityManager).merge(trainer);
    }

    @Test
    void delete_WhenCalled_ShouldCallMergeAndRemove() {
        //Given
        Trainer trainer = new Trainer();
        when(entityManager.contains(trainer)).thenReturn(false);
        when(entityManager.merge(trainer)).thenReturn(trainer);

        //When
        trainerDao.delete(trainer);

        //Then
        verify(entityManager).merge(trainer);
        verify(entityManager).remove(trainer);
    }
}
