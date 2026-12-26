package com.musclelab.service;

import com.musclelab.model.GymClass;
import com.musclelab.repository.GymClassRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class GymClassService {

    private final GymClassRepository repository;

    public GymClassService(GymClassRepository repository) {
        this.repository = repository;
    }

    public List<GymClass> findAll() {
        return repository.findAll();
    }

    public Optional<GymClass> findById(String classId) {
        return repository.findById(classId);
    }

    public GymClass save(GymClass gymClass) {
        if (gymClass == null || !gymClass.createClass()) {
            throw new IllegalArgumentException(
                    "Nama kelas wajib diisi dan kapasitas harus lebih dari 0"
            );
        }

        return repository.save(gymClass);
    }
}