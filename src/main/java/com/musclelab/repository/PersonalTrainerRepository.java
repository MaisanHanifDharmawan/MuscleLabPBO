package com.musclelab.repository;

import com.musclelab.model.PersonalTrainer;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PersonalTrainerRepository extends JpaRepository<PersonalTrainer, String> {

    Optional<PersonalTrainer> findByTrainerId(String trainerId);
}
