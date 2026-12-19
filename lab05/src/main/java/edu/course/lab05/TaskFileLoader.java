package edu.course.lab05;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class TaskFileLoader {
    private static final List<String> EXPECTED_HEADER = List.of(
            "id", "title", "category", "estimatedHours", "status"
    );

    public LoadResult load(Path path) {
        List<String> lines;
        try {
            lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        } catch (IOException | SecurityException cause) {
            throw new DataLoadingException("Не удалось прочитать файл: " + path, cause);
        }

        if (lines.isEmpty()) {
            throw invalidHeader("Файл пуст: заголовок отсутствует");
        }
        validateHeader(lines.get(0));

        List<TaskProfile> profiles = new ArrayList<>();
        List<ValidationError> errors = new ArrayList<>();
        for (int index = 1; index < lines.size(); index++) {
            String line = lines.get(index);
            if (line.isBlank()) {
                continue;
            }
            parseLine(line, index + 1, profiles, errors);
        }
        return new LoadResult(profiles, errors);
    }

    private static void validateHeader(String header) {
        String[] columns = header.split(";", -1);
        if (columns.length != EXPECTED_HEADER.size()) {
            throw invalidHeader("В заголовке должно быть 5 столбцов");
        }
        for (int index = 0; index < columns.length; index++) {
            if (!EXPECTED_HEADER.get(index).equals(columns[index].trim())) {
                throw invalidHeader("Неожиданный столбец заголовка №" + (index + 1));
            }
        }
    }

    private static DataLoadingException invalidHeader(String message) {
        return new DataLoadingException(message, new IllegalArgumentException(message));
    }

    private static void parseLine(
            String line,
            int lineNumber,
            List<TaskProfile> profiles,
            List<ValidationError> errors
    ) {
        String[] columns = line.split(";", -1);
        if (columns.length != EXPECTED_HEADER.size()) {
            errors.add(new ValidationError(lineNumber, "columns", "Ожидалось 5 столбцов"));
            return;
        }

        String id = columns[0].trim();
        String title = columns[1].trim();
        String category = columns[2].trim();
        String hoursText = columns[3].trim();
        String statusText = columns[4].trim();
        boolean valid = true;

        if (id.isEmpty()) {
            errors.add(new ValidationError(lineNumber, "id", "Поле не должно быть пустым"));
            valid = false;
        }
        if (title.isEmpty()) {
            errors.add(new ValidationError(lineNumber, "title", "Поле не должно быть пустым"));
            valid = false;
        }
        if (category.isEmpty()) {
            errors.add(new ValidationError(lineNumber, "category", "Поле не должно быть пустым"));
            valid = false;
        }

        int estimatedHours = 0;
        try {
            estimatedHours = Integer.parseInt(hoursText);
            if (estimatedHours < 0) {
                errors.add(new ValidationError(lineNumber, "estimatedHours", "Часы не могут быть отрицательными"));
                valid = false;
            }
        } catch (NumberFormatException exception) {
            errors.add(new ValidationError(lineNumber, "estimatedHours", "Ожидалось целое число"));
            valid = false;
        }

        TaskStatus status = null;
        if (statusText.isEmpty()) {
            errors.add(new ValidationError(lineNumber, "status", "Поле не должно быть пустым"));
            valid = false;
        } else {
            try {
                status = TaskStatus.valueOf(statusText);
            } catch (IllegalArgumentException exception) {
                errors.add(new ValidationError(lineNumber, "status", "Неизвестный статус: " + statusText));
                valid = false;
            }
        }

        if (valid) {
            profiles.add(new TaskProfile(id, title, category, estimatedHours, status));
        }
    }
}
