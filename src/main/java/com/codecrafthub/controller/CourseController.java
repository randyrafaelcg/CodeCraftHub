package com.codecrafthub.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.codecrafthub.model.Course;
import com.codecrafthub.service.CourseService;

/**
 * REST Controller — defines all the HTTP endpoints for the Course API.
 * 
 * @RestController combines two annotations:
 *   - @Controller: marks this class as a Spring MVC controller
 *   - @ResponseBody: tells Spring to automatically convert return values to JSON
 * 
 * @RequestMapping("/api/courses") sets the base URL path for ALL endpoints in this class.
 * So every method's URL starts with /api/courses.
 * 
 * How a request flows through the app:
 *   HTTP Request → Controller → Service → JSON File
 *   HTTP Response ← Controller ← Service ← JSON File
 */
@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private static final Logger logger = LoggerFactory.getLogger(CourseController.class);

    // The service that handles business logic and file I/O
    private final CourseService courseService;

    /**
     * Constructor injection — Spring automatically provides the CourseService instance.
     * This is the recommended way to inject dependencies in Spring Boot.
     */
    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    // ==================== ENDPOINTS ====================

    /**
     * GET /api/courses — Retrieve all courses.
     * 
     * ResponseEntity gives you full control over the HTTP response:
     *   - status code (200 OK)
     *   - response body (list of courses as JSON)
     *   - headers (optional)
     * 
     * Example response:
     * [
     *   { "id": 1, "name": "Spring Boot Basics", ... },
     *   { "id": 2, "name": "Docker Fundamentals", ... }
     * ]
     */
    @GetMapping
    public ResponseEntity<List<Course>> getAllCourses() {
        logger.info("GET /api/courses — Fetching all courses");
        List<Course> courses = courseService.getAllCourses();
        return ResponseEntity.ok(courses); // 200 OK
    }

    /**
     * GET /api/courses/stats — Get statistics about all courses.
     * 
     * Returns a summary with:
     *   - total: total number of courses
     *   - notStarted: count of courses with status "Not Started"
     *   - inProgress: count of courses with status "In Progress"
     *   - completed: count of courses with status "Completed"
     * 
     * NOTE: This endpoint is defined BEFORE /{id} so Spring doesn't
     * try to interpret "stats" as a course ID.
     * 
     * Example response:
     * {
     *   "total": 5,
     *   "notStarted": 2,
     *   "inProgress": 2,
     *   "completed": 1
     * }
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getCourseStats() {
        logger.info("GET /api/courses/stats — Fetching course statistics");
        List<Course> courses = courseService.getAllCourses();

        // Use LinkedHashMap to preserve insertion order in the JSON response
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("total", courses.size());
        stats.put("notStarted", courses.stream().filter(c -> "Not Started".equals(c.getStatus())).count());
        stats.put("inProgress", courses.stream().filter(c -> "In Progress".equals(c.getStatus())).count());
        stats.put("completed", courses.stream().filter(c -> "Completed".equals(c.getStatus())).count());

        return ResponseEntity.ok(stats); // 200 OK
    }

    /**
     * GET /api/courses/{id} — Retrieve a single course by ID.
     * 
     * @PathVariable extracts the {id} from the URL path.
     * Example: GET /api/courses/3 → id = 3
     * 
     * Returns 404 Not Found if the course doesn't exist (handled by GlobalExceptionHandler).
     */
    @GetMapping("/{id}")
    public ResponseEntity<Course> getCourseById(@PathVariable Long id) {
        logger.info("GET /api/courses/{} — Fetching course", id);
        Course course = courseService.getCourseById(id);
        return ResponseEntity.ok(course); // 200 OK
    }

    /**
     * POST /api/courses — Create a new course.
     * 
     * @RequestBody tells Spring to parse the JSON request body into a Course object.
     * 
     * Example request body:
     * {
     *   "name": "Spring Boot Basics",
     *   "description": "Learn REST APIs with Spring Boot",
     *   "targetDate": "2026-06-01",
     *   "status": "Not Started"
     * }
     * 
     * Returns 201 Created with the new course (including auto-generated id and createdAt).
     */
    @PostMapping
    public ResponseEntity<Course> createCourse(@RequestBody Course course) {
        logger.info("POST /api/courses — Creating course: {}", course.getName());
        Course created = courseService.createCourse(course);
        return ResponseEntity.status(HttpStatus.CREATED).body(created); // 201 Created
    }

    /**
     * PUT /api/courses/{id} — Update an existing course.
     * 
     * Combines @PathVariable (for the ID) and @RequestBody (for the updated data).
     * 
     * The original id and createdAt are preserved — only name, description,
     * targetDate, and status are updated.
     * 
     * Returns 404 Not Found if the course doesn't exist.
     */
    @PutMapping("/{id}")
    public ResponseEntity<Course> updateCourse(@PathVariable Long id, @RequestBody Course course) {
        logger.info("PUT /api/courses/{} — Updating course", id);
        Course updated = courseService.updateCourse(id, course);
        return ResponseEntity.ok(updated); // 200 OK
    }

    /**
     * DELETE /api/courses/{id} — Delete a course by ID.
     * 
     * Returns 204 No Content on success (standard for DELETE — no body needed).
     * Returns 404 Not Found if the course doesn't exist.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourse(@PathVariable Long id) {
        logger.info("DELETE /api/courses/{} — Deleting course", id);
        courseService.deleteCourse(id);
        return ResponseEntity.noContent().build(); // 204 No Content
    }
}
