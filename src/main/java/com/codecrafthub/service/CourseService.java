package com.codecrafthub.service;

import com.codecrafthub.exception.CourseNotFoundException;
import com.codecrafthub.exception.InvalidCourseException;
import com.codecrafthub.model.Course;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Service layer — contains all the business logic and file I/O operations.
 * 
 * @Service tells Spring to create a single instance of this class (a "bean")
 * and make it available for injection into controllers via the constructor.
 * 
 * This class is responsible for:
 *   1. Reading courses from the JSON file
 *   2. Writing courses to the JSON file
 *   3. Validating course data
 *   4. CRUD operations (Create, Read, Update, Delete)
 */
@Service
public class CourseService {

    // Logger for printing helpful messages to the console during development
    private static final Logger logger = LoggerFactory.getLogger(CourseService.class);

    // Path to the JSON file where courses are stored
    // This file lives in the project root directory
    private static final String FILE_PATH = "data/courses.json";

    // Allowed status values — any other value will be rejected
    private static final Set<String> VALID_STATUSES = Set.of(
            "Not Started", "In Progress", "Completed"
    );

    // Jackson ObjectMapper — converts between Java objects and JSON
    private final ObjectMapper objectMapper;

    /**
     * Constructor — sets up the Jackson ObjectMapper with proper configuration.
     * 
     * JavaTimeModule is needed so Jackson can handle LocalDate and LocalDateTime.
     * Without it, you'd get an error like: "no serializer found for class java.time.LocalDate"
     */
    public CourseService() {
        this.objectMapper = new ObjectMapper();

        // Register the module that teaches Jackson how to handle Java 8+ date/time types
        this.objectMapper.registerModule(new JavaTimeModule());

        // Write dates as "2026-04-03" instead of [2026, 4, 3] (array format)
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        // Pretty-print the JSON file so it's human-readable
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    /**
     * Runs automatically when the application starts.
     * Creates the JSON file and its parent directory if they don't exist yet.
     */
    @PostConstruct
    public void init() {
        File file = new File(FILE_PATH);
        try {
            // Create the "data" directory if it doesn't exist
            if (file.getParentFile() != null && !file.getParentFile().exists()) {
                file.getParentFile().mkdirs();
                logger.info("Created directory: {}", file.getParentFile().getAbsolutePath());
            }

            // Create the JSON file with an empty array [] if it doesn't exist
            if (!file.exists()) {
                objectMapper.writeValue(file, new ArrayList<>());
                logger.info("Created new courses file: {}", file.getAbsolutePath());
            } else {
                logger.info("Using existing courses file: {}", file.getAbsolutePath());
            }
        } catch (IOException e) {
            logger.error("Failed to initialize courses file: {}", e.getMessage());
            throw new RuntimeException("Could not initialize courses.json file", e);
        }
    }

    // ==================== CRUD OPERATIONS ====================

    /**
     * READ ALL — Returns every course from the JSON file.
     */
    public List<Course> getAllCourses() {
        return readCoursesFromFile();
    }

    /**
     * READ ONE — Returns a single course by its ID.
     * Throws CourseNotFoundException if no course with that ID exists.
     */
    public Course getCourseById(Long id) {
        return readCoursesFromFile().stream()
                .filter(course -> course.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new CourseNotFoundException(id));
    }

    /**
     * CREATE — Adds a new course to the JSON file.
     * 
     * Steps:
     *   1. Validate the incoming course data
     *   2. Read all existing courses from file
     *   3. Generate the next ID (max existing ID + 1, or 1 if empty)
     *   4. Set the createdAt timestamp
     *   5. Add the new course to the list
     *   6. Write the updated list back to file
     */
    public Course createCourse(Course course) {
        // Validate required fields and status value
        validateCourse(course);

        // Read current courses from file
        List<Course> courses = readCoursesFromFile();

        // Auto-generate the next ID (starts at 1, increments from the highest existing ID)
        Long nextId = courses.stream()
                .mapToLong(Course::getId)
                .max()
                .orElse(0L) + 1;
        course.setId(nextId);

        // Auto-generate the creation timestamp
        course.setCreatedAt(LocalDateTime.now());

        // Add to list and save
        courses.add(course);
        writeCoursesToFile(courses);

        logger.info("Created course: {} (id={})", course.getName(), course.getId());
        return course;
    }

    /**
     * UPDATE — Replaces an existing course's data with new values.
     * 
     * Steps:
     *   1. Validate the incoming data
     *   2. Find the existing course by ID
     *   3. Update its fields (but keep the original id and createdAt)
     *   4. Write the updated list back to file
     */
    public Course updateCourse(Long id, Course updatedCourse) {
        // Validate required fields and status value
        validateCourse(updatedCourse);

        // Read current courses from file
        List<Course> courses = readCoursesFromFile();

        // Find the course to update
        Course existing = courses.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new CourseNotFoundException(id));

        // Update the fields — keep original id and createdAt
        existing.setName(updatedCourse.getName());
        existing.setDescription(updatedCourse.getDescription());
        existing.setTargetDate(updatedCourse.getTargetDate());
        existing.setStatus(updatedCourse.getStatus());

        // Save the updated list
        writeCoursesToFile(courses);

        logger.info("Updated course: {} (id={})", existing.getName(), id);
        return existing;
    }

    /**
     * DELETE — Removes a course from the JSON file by ID.
     * Throws CourseNotFoundException if the ID doesn't exist.
     */
    public void deleteCourse(Long id) {
        List<Course> courses = readCoursesFromFile();

        // Check if the course exists before trying to remove it
        boolean removed = courses.removeIf(course -> course.getId().equals(id));

        if (!removed) {
            throw new CourseNotFoundException(id);
        }

        // Save the updated list (without the deleted course)
        writeCoursesToFile(courses);

        logger.info("Deleted course with id={}", id);
    }

    // ==================== VALIDATION ====================

    /**
     * Validates that all required fields are present and the status value is valid.
     * Throws InvalidCourseException with a descriptive message if validation fails.
     */
    private void validateCourse(Course course) {
        if (course.getName() == null || course.getName().isBlank()) {
            throw new InvalidCourseException("Course name is required and cannot be blank");
        }
        if (course.getDescription() == null || course.getDescription().isBlank()) {
            throw new InvalidCourseException("Course description is required and cannot be blank");
        }
        if (course.getTargetDate() == null) {
            throw new InvalidCourseException("Target date is required (format: YYYY-MM-DD)");
        }
        if (course.getStatus() == null || course.getStatus().isBlank()) {
            throw new InvalidCourseException("Status is required. Valid values: Not Started, In Progress, Completed");
        }
        if (!VALID_STATUSES.contains(course.getStatus())) {
            throw new InvalidCourseException(
                    "Invalid status: '" + course.getStatus() + "'. Must be one of: Not Started, In Progress, Completed");
        }
    }

    // ==================== FILE I/O ====================

    /**
     * Reads all courses from the JSON file and returns them as a List.
     * 
     * TypeReference<List<Course>> tells Jackson to deserialize the JSON array
     * into a List of Course objects (not just a raw list of maps).
     */
    private List<Course> readCoursesFromFile() {
        try {
            File file = new File(FILE_PATH);

            // If the file doesn't exist or is empty, return an empty list
            if (!file.exists() || file.length() == 0) {
                return new ArrayList<>();
            }

            // Read JSON file → List<Course>
            return objectMapper.readValue(file, new TypeReference<List<Course>>() {});
        } catch (IOException e) {
            logger.error("Error reading courses file: {}", e.getMessage());
            throw new RuntimeException("Failed to read courses from file: " + e.getMessage(), e);
        }
    }

    /**
     * Writes the entire list of courses to the JSON file.
     * This overwrites the file each time — simple but effective for small datasets.
     */
    private void writeCoursesToFile(List<Course> courses) {
        try {
            objectMapper.writeValue(new File(FILE_PATH), courses);
        } catch (IOException e) {
            logger.error("Error writing courses file: {}", e.getMessage());
            throw new RuntimeException("Failed to write courses to file: " + e.getMessage(), e);
        }
    }
}
