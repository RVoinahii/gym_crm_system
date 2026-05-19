package org.gym.dao;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.gym.model.Trainee;
import org.gym.model.Trainee_;
import org.gym.model.Trainer;
import org.gym.model.Trainer_;
import org.gym.model.Training;
import org.gym.model.TrainingType;
import org.gym.model.TrainingType_;
import org.gym.model.Training_;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class TraineeDao extends AbstractDao<Trainee> {
    private static final Logger logger = LoggerFactory.getLogger(TraineeDao.class);

    public TraineeDao() {
        super(Trainee.class);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @Override
    protected String getEntityName() {
        return "Trainee";
    }

    public boolean existsByUsername(String username) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> criteriaQuery = criteriaBuilder.createQuery(Long.class);
        Root<Trainee> trainee = criteriaQuery.from(Trainee.class);

        criteriaQuery.select(criteriaBuilder.count(trainee))
                .where(criteriaBuilder.equal(trainee.get(Trainee_.USERNAME), username));

        return entityManager.createQuery(criteriaQuery)
                .getSingleResult() > 0;
    }

    public Optional<Trainee> findByUsername(String username) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Trainee> criteriaQuery = criteriaBuilder.createQuery(Trainee.class);
        Root<Trainee> trainee = criteriaQuery.from(Trainee.class);

        criteriaQuery.select(trainee)
                .where(criteriaBuilder.equal(trainee.get(Trainee_.USERNAME), username));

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
            String trainerName,
            String trainingTypeName
    ) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Training> criteriaQuery = criteriaBuilder.createQuery(Training.class);
        Root<Training> training = criteriaQuery.from(Training.class);

        Join<Training, Trainee> trainee = training.join("trainee");
        Join<Training, Trainer> trainer = training.join("trainer");
        Join<Training, TrainingType> trainingType = training.join("trainingType");

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(criteriaBuilder.equal(trainee.get(Trainee_.USERNAME), username));

        if (fromDate != null) {
            predicates.add(criteriaBuilder.greaterThanOrEqualTo(training.get(Training_.TRAINING_DATE), fromDate));
        }

        if (toDate != null) {
            predicates.add(criteriaBuilder.lessThanOrEqualTo(training.get(Training_.TRAINING_DATE), toDate));
        }

        if (trainerName != null && !trainerName.isBlank()) {
            String trainerNamePattern = "%" + trainerName.toLowerCase() + "%";

            predicates.add(criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(trainer.get(Trainer_.FIRST_NAME)), trainerNamePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(trainer.get(Trainer_.LAST_NAME)), trainerNamePattern),
                    criteriaBuilder.like(
                            criteriaBuilder.lower(
                                    criteriaBuilder.concat(
                                            criteriaBuilder.concat(trainer.get(Trainer_.FIRST_NAME), " "),
                                            trainer.get(Trainer_.LAST_NAME)
                                    )
                            ),
                            trainerNamePattern
                    )
            ));
        }

        if (trainingTypeName != null && !trainingTypeName.isBlank()) {
            predicates.add(criteriaBuilder.equal(
                    trainingType.get(TrainingType_.TRAINING_TYPE_NAME),
                    trainingTypeName
            ));
        }

        criteriaQuery.select(training)
                .where(criteriaBuilder.and(predicates.toArray(new Predicate[0])));

        return entityManager.createQuery(criteriaQuery).getResultList();
    }

    @Override
    public Trainee save(Trainee trainee) {
        super.save(trainee);

        getLogger().debug("Saved {} with id: {}", getEntityName(), trainee.getId());

        return trainee;
    }

    @Override
    public Trainee update(Trainee trainee) {
        super.update(trainee);

        getLogger().debug("Updated {} with id: {}", getEntityName(), trainee.getId());

        return trainee;
    }

    @Override
    public void delete(Trainee trainee) {
        super.delete(trainee);

        getLogger().debug("Deleted {} with id: {}", getEntityName(), trainee.getId());
    }
}

