package org.gym.dao;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.gym.model.TrainingType;
import org.gym.model.TrainingType_;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public class TrainingTypeDao extends AbstractDao<TrainingType> {
    private static final Logger logger = LoggerFactory.getLogger(TrainingTypeDao.class);

    private static final String INVALID_ACTION_MESSAGE_TEMPLATE = "Training types are constant and cannot be %s from application";

    public TrainingTypeDao() {
        super(TrainingType.class);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @Override
    protected String getEntityName() {
        return "TrainingType";
    }

    public Optional<TrainingType> findByName(String trainingTypeName) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<TrainingType> criteriaQuery = criteriaBuilder.createQuery(TrainingType.class);
        Root<TrainingType> root = criteriaQuery.from(TrainingType.class);

        criteriaQuery.select(root)
                .where(criteriaBuilder.equal(
                        criteriaBuilder.lower(root.get(TrainingType_.TRAINING_TYPE_NAME)),
                        trainingTypeName.toLowerCase()
                ));

        return entityManager.createQuery(criteriaQuery)
                .getResultStream()
                .findFirst();
    }

    @Override
    public TrainingType save(TrainingType entity) {
        throw new UnsupportedOperationException(String.format(INVALID_ACTION_MESSAGE_TEMPLATE, "created"));
    }

    @Override
    public TrainingType update(TrainingType entity) {
        throw new UnsupportedOperationException(String.format(INVALID_ACTION_MESSAGE_TEMPLATE, "updated"));
    }

    @Override
    public void delete(TrainingType entity) {
        throw new UnsupportedOperationException(String.format(INVALID_ACTION_MESSAGE_TEMPLATE, "deleted"));
    }
}
