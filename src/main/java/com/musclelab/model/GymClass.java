package com.musclelab.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "gym_classes")
public class GymClass {

    @Id
    @Column(name = "class_id")
    private String classId;

    @Column(name = "class_name", nullable = false)
    private String className;

    @Column(name = "description")
    private String description;

    @Column(name = "max_capacity", nullable = false)
    private int maxCapacity;

    protected GymClass() {
        // untuk JPA
    }

    public GymClass(String className, String description,
                    int maxCapacity) {
        this.className = className;
        this.description = description;
        this.maxCapacity = maxCapacity;
    }

    public boolean createClass() {
        if (className == null || className.isBlank()
                || maxCapacity <= 0) {
            return false;
        }

        if (classId == null) {
            classId = UUID.randomUUID().toString();
        }

        return true;
    }

    public boolean updateClass(String className,
                               String description,
                               int maxCapacity) {
        if (className == null || className.isBlank()
                || maxCapacity <= 0) {
            return false;
        }

        this.className = className;
        this.description = description;
        this.maxCapacity = maxCapacity;
        return true;
    }

    public String getClassId() {
        return classId;
    }

    public String getClassName() {
        return className;
    }

    public String getDescription() {
        return description;
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof GymClass gymClass)) {
            return false;
        }
        return classId != null
                && classId.equals(gymClass.classId);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(classId);
    }
}