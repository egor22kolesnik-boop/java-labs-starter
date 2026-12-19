package edu.course.lab06;

import java.util.Objects;

/** The fields needed to group and sort a task in the Lab 6 analytics. */
public final class TaskProfile {

    private final String id;
    private final String title;
    private final String category;
    private final int estimatedHours;
    private final TaskStatus status;

    public TaskProfile(String id, String title, String category,
                       int estimatedHours, TaskStatus status) {
        this.id = requireText(id, "id");
        this.title = requireText(title, "title");
        this.category = requireText(category, "category");
        if (estimatedHours < 0) {
            throw new IllegalArgumentException("estimatedHours cannot be negative");
        }
        this.estimatedHours = estimatedHours;
        this.status = Objects.requireNonNull(status, "status");
    }

    private static String requireText(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName);
        if (value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " cannot be blank");
        }
        return value;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getCategory() {
        return category;
    }

    public int getEstimatedHours() {
        return estimatedHours;
    }

    public TaskStatus getStatus() {
        return status;
    }
}
