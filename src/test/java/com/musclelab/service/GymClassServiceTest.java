package com.musclelab.service;

import com.musclelab.model.GymClass;
import com.musclelab.repository.GymClassRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class GymClassServiceTest {

    private GymClassRepository repository;
    private GymClassService service;

    @BeforeEach
    void setUp() {
        repository = mock(GymClassRepository.class);
        service = new GymClassService(repository);
    }

    @Test
    void saveValidClassCreatesId() {
        GymClass gymClass = new GymClass("Yoga", "Kelas yoga", 20);
        assertNull(gymClass.getClassId());

        when(repository.save(any(GymClass.class)))
                .thenAnswer(invocation -> {
                    GymClass saved = invocation.getArgument(0);
                    assertNotNull(saved.getClassId());
                    return saved;
                });

        GymClass result = service.save(gymClass);

        assertNotNull(result.getClassId());
        verify(repository).save(gymClass);
    }

    @Test
    void rejectNullClass() {
        assertThrows(IllegalArgumentException.class,
                () -> service.save(null));

        verify(repository, never()).save(any());
    }

    @Test
    void rejectBlankClassName() {
        GymClass gymClass = new GymClass(" ", "Yoga", 20);

        assertThrows(IllegalArgumentException.class,
                () -> service.save(gymClass));

        verify(repository, never()).save(any());
    }

    @Test
    void rejectInvalidCapacity() {
        GymClass gymClass = new GymClass("Yoga", "Yoga", 0);

        assertThrows(IllegalArgumentException.class,
                () -> service.save(gymClass));

        verify(repository, never()).save(any());
    }
}