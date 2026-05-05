package org.gym.service;

import org.gym.dao.TrainingTypeDao;
import org.gym.model.TrainingType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class TrainingTypeService {
    private TrainingTypeDao trainingTypeDao;

    @Autowired
    public void setTrainingTypeDao(TrainingTypeDao trainingTypeDao) {
        this.trainingTypeDao = trainingTypeDao;
    }

    public List<TrainingType> getAll() {
        return trainingTypeDao.findAll();
    }

    public TrainingType getById(Long id) {
        return trainingTypeDao.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Training with id: " + id + " not found"));
    }

    public TrainingType getByName(String name) {
        return trainingTypeDao.findByName(name)
                .orElseThrow(() -> new IllegalArgumentException("Training type with name: " + name + " not found"));
    }
}
