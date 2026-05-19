package org.gym.dao;

import org.gym.model.Training;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

@Repository
public class TrainingDao extends AbstractDao<Training> {
    private static final Logger logger = LoggerFactory.getLogger(TrainingDao.class);

    public TrainingDao() {
        super(Training.class);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @Override
    protected String getEntityName() {
        return "Training";
    }

    @Override
    public Training save(Training training) {
        super.save(training);

        getLogger().debug("Saved {} with id: {}", getEntityName(), training.getId());

        return training;
    }

    @Override
    public Training update(Training training) {
        super.update(training);

        getLogger().debug("Updated {} with id: {}", getEntityName(), training.getId());

        return training;
    }

    @Override
    public void delete(Training training) {
        super.delete(training);

        getLogger().debug("Deleted {} with id: {}", getEntityName(), training.getId());
    }
}
