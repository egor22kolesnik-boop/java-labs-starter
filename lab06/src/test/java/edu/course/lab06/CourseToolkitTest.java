package edu.course.lab06;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class BoxTest {

    @Test
    void storesAndReplacesString() {
        Box<String> box = new Box<>("draft");

        assertEquals("draft", box.get());
        box.set("ready");
        assertEquals("ready", box.get());
    }

    @Test
    void storesInteger() {
        Box<Integer> box = new Box<>(42);

        assertEquals(42, box.get());
    }

    @Test
    void genericTypePreventsPassingWrongValueAtCompileTime() {
        Box<String> box = new Box<>("text");

        // Эта строка не компилируется: Integer нельзя передать в Box<String>.
        // box.set(42);

        assertEquals("text", box.get());
    }
}

class StackTest {

    @Test
    void newStackIsEmpty() {
        Stack<String> stack = new Stack<>();

        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
    }

    @Test
    void usesLastInFirstOutAndPeekDoesNotRemove() {
        Stack<String> stack = new Stack<>();
        stack.push("first");
        stack.push("second");

        assertEquals(2, stack.size());
        assertEquals("second", stack.peek());
        assertEquals(2, stack.size());
        assertEquals("second", stack.pop());
        assertEquals("first", stack.pop());
        assertTrue(stack.isEmpty());
    }

    @Test
    void worksWithIntegerValues() {
        Stack<Integer> stack = new Stack<>();
        stack.push(10);
        stack.push(20);

        assertEquals(20, stack.pop());
        assertEquals(10, stack.pop());
    }

    @Test
    void popOnEmptyStackThrowsNoSuchElementException() {
        Stack<String> stack = new Stack<>();

        assertThrows(java.util.NoSuchElementException.class, stack::pop);
    }

    @Test
    void peekOnEmptyStackThrowsNoSuchElementException() {
        Stack<String> stack = new Stack<>();

        assertThrows(java.util.NoSuchElementException.class, stack::peek);
    }

    @Test
    void nullCannotBePushed() {
        Stack<String> stack = new Stack<>();

        assertThrows(NullPointerException.class, () -> stack.push(null));
    }
}

class TaskAnalyticsTest {

    private final TaskAnalytics analytics = new TaskAnalytics();

    @Test
    void countsTasksByStatus() {
        List<TaskProfile> tasks = List.of(
                task("T-1", "backend", 3, TaskStatus.READY),
                task("T-2", "qa", 2, TaskStatus.READY),
                task("T-3", "backend", 5, TaskStatus.COMPLETED));

        assertEquals(Map.of(TaskStatus.READY, 2, TaskStatus.COMPLETED, 1),
                analytics.countByStatus(tasks));
    }

    @Test
    void returnsUniqueCategoriesInFirstSeenOrder() {
        List<TaskProfile> tasks = List.of(
                task("T-1", "backend", 3, TaskStatus.READY),
                task("T-2", "qa", 2, TaskStatus.READY),
                task("T-3", "backend", 5, TaskStatus.COMPLETED));

        assertEquals(List.of("backend", "qa"),
                new ArrayList<>(analytics.uniqueCategories(tasks)));
    }

    @Test
    void sortsByHoursThenIdWithoutChangingOriginalList() {
        List<TaskProfile> tasks = new ArrayList<>(List.of(
                task("T-9", "backend", 5, TaskStatus.READY),
                task("T-2", "qa", 2, TaskStatus.READY),
                task("T-1", "backend", 5, TaskStatus.COMPLETED)));
        List<TaskProfile> originalOrder = new ArrayList<>(tasks);

        List<TaskProfile> sorted = analytics.sortByEstimatedHoursThenId(tasks);

        assertEquals(List.of("T-2", "T-1", "T-9"),
                sorted.stream().map(TaskProfile::getId).toList());
        assertEquals(originalOrder, tasks);
        assertNotSame(tasks, sorted);
    }

    @Test
    void emptyInputProducesEmptyResults() {
        List<TaskProfile> tasks = List.of();

        assertTrue(analytics.countByStatus(tasks).isEmpty());
        assertTrue(analytics.uniqueCategories(tasks).isEmpty());
        assertTrue(analytics.sortByEstimatedHoursThenId(tasks).isEmpty());
    }

    private TaskProfile task(String id, String category, int hours, TaskStatus status) {
        return new TaskProfile(id, "Title " + id, category, hours, status);
    }
}
