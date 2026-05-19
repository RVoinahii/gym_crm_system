package org.gym.dao;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.gym.model.Trainee;
import org.gym.model.Trainee_;
import org.gym.model.Trainer;
import org.gym.model.Trainer_;
import org.gym.model.Training;
import org.gym.model.Training_;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class TrainerDao extends AbstractDao<Trainer> {
    private static final Logger logger = LoggerFactory.getLogger(TrainerDao.class);

    public TrainerDao() {
        super(Trainer.class);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @Override
    protected String getEntityName() {
        return "Trainer";
    }

    public boolean existsByUsername(String username) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> criteriaQuery = criteriaBuilder.createQuery(Long.class);
        Root<Trainer> trainer = criteriaQuery.from(Trainer.class);

        criteriaQuery.select(criteriaBuilder.count(trainer))
                .where(criteriaBuilder.equal(trainer.get("username"), username));

        return entityManager.createQuery(criteriaQuery)
                .getSingleResult() > 0;
    }

    public Optional<Trainer> findByUsername(String username) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Trainer> criteriaQuery = criteriaBuilder.createQuery(Trainer.class);
        Root<Trainer> trainer = criteriaQuery.from(Trainer.class);

        criteriaQuery.select(trainer)
                .where(criteriaBuilder.equal(trainer.get(Trainer_.USERNAME), username));

        return entityManager.createQuery(criteriaQuery)
                .setMaxResults(1)
                .getResultList()
                .stream()
                .findFirst();
    }

    public List<Training> findTrainingsByCriteria(
            String username,
            LocalDate fromDate,
            LocalDate toDate,
            String traineeName
    ) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Training> criteriaQuery = criteriaBuilder.createQuery(Training.class);
        Root<Training> training = criteriaQuery.from(Training.class);

        Join<Training, Trainer> trainer = training.join("trainer");
        Join<Training, Trainee> trainee = training.join("trainee");

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(criteriaBuilder.equal(trainer.get(Trainer_.USERNAME), username));

        if (fromDate != null) {
            predicates.add(criteriaBuilder.greaterThanOrEqualTo(training.get(Training_.TRAINING_DATE), fromDate));
        }

        if (toDate != null) {
            predicates.add(criteriaBuilder.lessThanOrEqualTo(training.get(Training_.TRAINING_DATE), toDate));
        }

        if (traineeName != null && !traineeName.isBlank()) {
            String traineeNamePattern = "%" + traineeName.toLowerCase() + "%";

            predicates.add(criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(trainee.get(Trainee_.FIRST_NAME)), traineeNamePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(trainee.get(Trainee_.LAST_NAME)), traineeNamePattern),
                    criteriaBuilder.like(
                            criteriaBuilder.lower(
                                    criteriaBuilder.concat(
                                            criteriaBuilder.concat(trainee.get(Trainee_.FIRST_NAME), " "),
                                            trainee.get(Trainee_.LAST_NAME)
                                    )
                            ),
                            traineeNamePattern
                    )
            ));
        }

        criteriaQuery.select(training)
                .where(criteriaBuilder.and(predicates.toArray(new Predicate[0])));

        return entityManager.createQuery(criteriaQuery).getResultList();
    }

    public List<Trainer> findTrainersNotAssignedToTrainee(String traineeUsername) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Trainer> criteriaQuery = criteriaBuilder.createQuery(Trainer.class);
        Root<Trainer> trainer = criteriaQuery.from(Trainer.class);

        Subquery<Long> subquery = criteriaQuery.subquery(Long.class);
        Root<Trainee> trainee = subquery.from(Trainee.class);
        Join<Trainee, Trainer> assignedTrainer = trainee.join("trainers");

        subquery.select(assignedTrainer.get(Trainer_.ID))
                .where(criteriaBuilder.equal(trainee.get(Trainee_.USERNAME), traineeUsername));

        criteriaQuery.select(trainer)
                .where(criteriaBuilder.not(trainer.get(Trainer_.ID).in(subquery)));

        return entityManager.createQuery(criteriaQuery).getResultList();
    }

    @Override
    public Trainer save(Trainer trainer) {
        super.save(trainer);

        getLogger().debug("Saved {} with id: {}", getEntityName(), trainer.getId());

        return trainer;
    }

    @Override
    public Trainer update(Trainer trainer) {
        super.update(trainer);

        getLogger().debug("Updated {} with id: {}", getEntityName(), trainer.getId());

        return trainer;
    }

    @Override
    public void delete(Trainer trainer) {
        super.delete(trainer);

        getLogger().debug("Deleted {} with id: {}", getEntityName(), trainer.getId());
    }
}
