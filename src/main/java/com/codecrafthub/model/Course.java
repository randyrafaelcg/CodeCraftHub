package com.codecrafthub.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Course model class - represents a single learning course.
 * 
 * This is a POJO (Plain Old Java Object) that Jackson uses to convert
 * between Java objects and JSON automatically.
 * 
 * Each field maps directly to a key in the JSON file.
 */
public class Course {

    // Unique identifier for each course, auto-generated starting from 1
    private Long id;

    // Name of the course (required)
    private String name;

    // Brief description of what the course covers (required)
    private String description;

    // Target date to finish the course, format: YYYY-MM-DD (required)
    private LocalDate targetDate;

    // Current progress status: "Not Started", "In Progress", or "Completed" (required)
    private String status;

    // Timestamp of when the course was added, auto-generated
    private LocalDateTime createdAt;

    // ===== Constructors =====

    /**
     * Default no-arg constructor.
     * Jackson needs this to create Course objects when reading JSON.
     */
    public Course() {
    }

    /**
     * Constructor with all user-provided fields.
     * id and createdAt are set separately (auto-generated).
     */
    public Course(String name, String description, LocalDate targetDate, String status) {
        this.name = name;
        this.description = description;
        this.targetDate = targetDate;
        this.status = status;
    }

    // ===== Getters and Setters =====
    // Jackson uses these to read/write each field from/to JSON

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getTargetDate() {
        return targetDate;
    }

    public void setTargetDate(LocalDate targetDate) {
        this.targetDate = targetDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * toString() is helpful for debugging — prints a readable summary of the course.
     */
    @Override
    public String toString() {
        return "Course{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", targetDate=" + targetDate +
                ", status='" + status + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
