package com.musclelab.repository;

import com.musclelab.model.GymClass;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GymClassRepository
        extends JpaRepository<GymClass, String> {
}