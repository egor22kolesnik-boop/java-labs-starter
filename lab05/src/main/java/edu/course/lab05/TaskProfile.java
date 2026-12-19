package edu.course.lab05;

import java.util.Objects;

public final class TaskProfile {
    private final String id;
    private final String title;
    private final String category;
    private final int estimatedHours;
    private final TaskStatus status;

    public TaskProfile(String id, String title, String category, int estimatedHours, TaskStatus status) {
        this.id = requireText(id, "id");
        this.title = requireText(title, "title");
        this.category = requireText(category, "category");
        if (estimatedHours < 0) {
            throw new IllegalArgumentException("estimatedHours не может быть отрицательным");
        }
        this.estimatedHours = estimatedHours;
        this.status = Objects.requireNonNull(status, "status не может быть null");
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " не может быть пустым");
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
