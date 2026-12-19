package edu.course.lab05;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileReadingPreparationTest {
    @TempDir
    Path tempDir;

    @Test
    void readsUtf8LinesAndConvertsTheValidNumbersWithALoop() throws Exception {
        Path file = tempDir.resolve("numbers.txt");
        List<String> sourceLines = List.of("10", "bad", "20");
        Files.write(file, sourceLines, StandardCharsets.UTF_8);

        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        List<Integer> numbers = new ArrayList<>();
        for (String line : lines) {
            try {
                numbers.add(Integer.parseInt(line));
            } catch (NumberFormatException ignored) {
                // The next test checks this malformed value explicitly.
            }
        }

        assertEquals(sourceLines, lines);
        assertEquals(List.of(10, 20), numbers);
    }

    @Test
    void badNumberRaisesNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> Integer.parseInt("bad"));
    }
}

class TaskFileLoaderTest {
    @TempDir
    Path tempDir;

    @Test
    void loadsAValidTaskFromUtf8File() throws Exception {
        Path file = tempDir.resolve("tasks.txt");
        Files.write(file, List.of(
                "id;title;category;estimatedHours;status",
                "T-101;Prepare release;backend;8;READY"
        ), StandardCharsets.UTF_8);

        LoadResult result = new TaskFileLoader().load(file);

        assertEquals(1, result.getProfiles().size());
        assertTrue(result.getErrors().isEmpty());
        TaskProfile task = result.getProfiles().get(0);
        assertEquals("T-101", task.getId());
        assertEquals("Prepare release", task.getTitle());
        assertEquals("backend", task.getCategory());
        assertEquals(8, task.getEstimatedHours());
        assertEquals(TaskStatus.READY, task.getStatus());
    }

    @Test
    void preservesUnicodeText() throws Exception {
        Path file = createFile(
                "id;title;category;estimatedHours;status",
                "S-101;Кот 🐈;vision;0;READY"
        );

        LoadResult result = new TaskFileLoader().load(file);

        assertEquals("Кот 🐈", result.getProfiles().get(0).getTitle());
        assertTrue(result.getErrors().isEmpty());
    }

    @Test
    void reportsEmptyTitleAndDoesNotCreateThatProfile() throws Exception {
        Path file = createFile(
                "id;title;category;estimatedHours;status",
                "T-102;;backend;3;READY"
        );

        LoadResult result = new TaskFileLoader().load(file);

        assertTrue(result.getProfiles().isEmpty());
        assertEquals(1, result.getErrors().size());
        assertEquals(2, result.getErrors().get(0).getLineNumber());
        assertEquals("title", result.getErrors().get(0).getField());
    }

    @Test
    void reportsInvalidNumberAsARecordError() throws Exception {
        Path file = createFile(
                "id;title;category;estimatedHours;status",
                "T-103;Test;backend;many;READY"
        );

        LoadResult result = new TaskFileLoader().load(file);

        assertTrue(result.getProfiles().isEmpty());
        assertEquals("estimatedHours", result.getErrors().get(0).getField());
        assertEquals(2, result.getErrors().get(0).getLineNumber());
    }

    @Test
    void reportsUnknownStatusAsARecordError() throws Exception {
        Path file = createFile(
                "id;title;category;estimatedHours;status",
                "T-104;Test;backend;3;UNKNOWN"
        );

        LoadResult result = new TaskFileLoader().load(file);

        assertTrue(result.getProfiles().isEmpty());
        assertEquals("status", result.getErrors().get(0).getField());
    }

    @Test
    void reportsWrongNumberOfColumns() throws Exception {
        Path file = createFile(
                "id;title;category;estimatedHours;status",
                "T-105;Test;backend;3"
        );

        LoadResult result = new TaskFileLoader().load(file);

        assertTrue(result.getProfiles().isEmpty());
        assertEquals("columns", result.getErrors().get(0).getField());
        assertEquals(2, result.getErrors().get(0).getLineNumber());
    }

    @Test
    void skipsBlankLinesAndContinuesAfterAnInvalidRecord() throws Exception {
        Path file = createFile(
                "id;title;category;estimatedHours;status",
                "T-106;First;backend;2;READY",
                "   ",
                "T-107;Bad;backend;2;UNKNOWN",
                "T-108;Last;frontend;4;COMPLETED"
        );

        LoadResult result = new TaskFileLoader().load(file);

        assertEquals(2, result.getProfiles().size());
        assertEquals("T-106", result.getProfiles().get(0).getId());
        assertEquals("T-108", result.getProfiles().get(1).getId());
        assertEquals(1, result.getErrors().size());
        assertEquals(4, result.getErrors().get(0).getLineNumber());
    }

    @Test
    void negativeHoursAreRejectedByDomainValidation() throws Exception {
        Path file = createFile(
                "id;title;category;estimatedHours;status",
                "T-109;Invalid;backend;-1;READY"
        );

        LoadResult result = new TaskFileLoader().load(file);

        assertTrue(result.getProfiles().isEmpty());
        assertEquals("estimatedHours", result.getErrors().get(0).getField());
    }

    @Test
    void missingFileThrowsDataLoadingExceptionWithOriginalCause() {
        Path missing = tempDir.resolve("missing.txt");

        DataLoadingException exception = assertThrows(
                DataLoadingException.class,
                () -> new TaskFileLoader().load(missing)
        );

        assertTrue(exception.getCause() instanceof java.io.IOException);
    }

    @Test
    void invalidHeaderIsRejectedSeparatelyFromRecordErrors() throws Exception {
        Path file = createFile(
                "id;wrong;category;estimatedHours;status",
                "T-110;Test;backend;2;READY"
        );

        DataLoadingException exception = assertThrows(
                DataLoadingException.class,
                () -> new TaskFileLoader().load(file)
        );

        assertTrue(exception.getCause() instanceof IllegalArgumentException);
    }

    private Path createFile(String... lines) throws Exception {
        Path file = tempDir.resolve("tasks.txt");
        Files.write(file, List.of(lines), StandardCharsets.UTF_8);
        return file;
    }
}
