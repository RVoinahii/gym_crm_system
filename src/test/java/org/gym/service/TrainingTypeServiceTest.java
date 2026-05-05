package org.gym.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.gym.dao.TrainingTypeDao;
import org.gym.model.TrainingType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class TrainingTypeServiceTest {
    @Mock
    private TrainingTypeDao trainingTypeDao;

    @InjectMocks
    private TrainingTypeService trainingTypeService;

    @Test
    void getAll_WhenCalled_ShouldReturnAllTypes() {
        //Given
        TrainingType type1 = new TrainingType();
        type1.setId(1L);
        type1.setTrainingTypeName("Yoga");
        TrainingType type2 = new TrainingType();
        type2.setId(2L);
        type2.setTrainingTypeName("Fitness");
        
        List<TrainingType> types = List.of(type1, type2);
        when(trainingTypeDao.findAll()).thenReturn(types);

        //When
        Collection<TrainingType> result = trainingTypeService.getAll();

        //Then
        assertEquals(2, result.size());
        verify(trainingTypeDao).findAll();
    }

    @Test
    void getById_WhenIdExists_ShouldReturnType() {
        //Given
        Long id = 1L;
        TrainingType type = new TrainingType();
        type.setId(id);
        type.setTrainingTypeName("Yoga");
        when(trainingTypeDao.findById(id)).thenReturn(Optional.of(type));

        //When
        TrainingType result = trainingTypeService.getById(id);

        //Then
        assertEquals("Yoga", result.getTrainingTypeName());
        verify(trainingTypeDao).findById(id);
    }

    @Test
    void getByName_WhenNameExists_ShouldReturnType() {
        //Given
        String name = "Yoga";
        TrainingType type = new TrainingType();
        type.setTrainingTypeName(name);
        when(trainingTypeDao.findByName(name)).thenReturn(Optional.of(type));

        //When
        TrainingType result = trainingTypeService.getByName(name);

        //Then
        assertEquals(name, result.getTrainingTypeName());
        verify(trainingTypeDao).findByName(name);
    }
}
