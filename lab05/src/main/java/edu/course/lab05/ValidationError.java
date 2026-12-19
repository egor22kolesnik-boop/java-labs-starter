package edu.course.lab05;

public final class ValidationError {
    private final int lineNumber;
    private final String field;
    private final String message;

    public ValidationError(int lineNumber, String field, String message) {
        if (lineNumber < 1) {
            throw new IllegalArgumentException("lineNumber должен быть не меньше 1");
        }
        if (field == null || field.isBlank()) {
            throw new IllegalArgumentException("field не может быть пустым");
        }
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("message не может быть пустым");
        }
        this.lineNumber = lineNumber;
        this.field = field;
        this.message = message;
    }

    public int getLineNumber() {
        return lineNumber;
    }

    public String getField() {
        return field;
    }

    public String getMessage() {
        return message;
    }
}
