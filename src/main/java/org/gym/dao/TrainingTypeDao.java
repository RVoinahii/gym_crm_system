package org.gym.dao;

import org.gym.model.TrainingType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;
import java.util.Map;

@Repository
public class TrainingTypeDao extends AbstractDao<TrainingType> {
    private static final Logger logger = LoggerFactory.getLogger(TrainingTypeDao.class);

    @Autowired
    @Qualifier("trainingTypeStorage")
    public void setStorage(Map<Long, TrainingType> storage) {
        this.storage = storage;
        syncIdGenerator();
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @Override
    protected String getEntityName() {
        return "TrainingType";
    }
}
