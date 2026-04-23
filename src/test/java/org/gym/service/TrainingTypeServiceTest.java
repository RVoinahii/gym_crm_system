package org.gym.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.gym.dao.Dao;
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
    private Dao<TrainingType> trainingTypeDao;

    @InjectMocks
    private TrainingTypeService trainingTypeService;

    @Test
    void getAllTrainingTypes_ShouldReturnAllTypes() {
        //Given
        List<TrainingType> types = List.of(new TrainingType(1L, "Yoga"), new TrainingType(2L, "Fitness"));
        when(trainingTypeDao.findAll()).thenReturn(types);

        //When
        Collection<TrainingType> result = trainingTypeService.getAllTrainingTypes();

        //Then
        assertEquals(2, result.size());
        verify(trainingTypeDao).findAll();
    }

    @Test
    void getTrainingTypeById_ShouldReturnType_WhenIdExists() {
        //Given
        Long id = 1L;
        TrainingType type = new TrainingType(id, "Yoga");
        when(trainingTypeDao.findById(id)).thenReturn(Optional.of(type));

        //When
        Optional<TrainingType> result = trainingTypeService.getTrainingTypeById(id);

        //Then
        assertTrue(result.isPresent());
        assertEquals("Yoga", result.get().getTrainingTypeName());
        verify(trainingTypeDao).findById(id);
    }

    @Test
    void getTrainingTypeById_ShouldThrowException_WhenIdIsNull() {
        //Given
        Long id = null;

        //When & Then
        assertThrows(IllegalArgumentException.class, () -> trainingTypeService.getTrainingTypeById(id));
    }

    @Test
    void createTrainingType_ShouldSaveType_WhenValid() {
        //Given
        TrainingType typeToSave = new TrainingType(null, "Yoga");
        TrainingType savedType = new TrainingType(1L, "Yoga");
        when(trainingTypeDao.save(typeToSave)).thenReturn(savedType);

        //When
        TrainingType result = trainingTypeService.createTrainingType(typeToSave);

        //Then
        assertNotNull(result.getId());
        assertEquals("Yoga", result.getTrainingTypeName());
        verify(trainingTypeDao).save(typeToSave);
    }

    @Test
    void createTrainingType_ShouldThrowException_WhenNameIsBlank() {
        //Given
        TrainingType type = new TrainingType(null, "");

        //When & Then
        assertThrows(IllegalArgumentException.class, () -> trainingTypeService.createTrainingType(type));
    }

    @Test
    void createTrainingType_ShouldThrowException_WhenTypeIsNull() {
        //Given
        TrainingType type = null;

        //When & Then
        assertThrows(IllegalArgumentException.class, () -> trainingTypeService.createTrainingType(type));
    }
}
