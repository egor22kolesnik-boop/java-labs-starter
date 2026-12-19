package edu.course.lab06;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Builds collection-based summaries for a list of task profiles. */
public final class TaskAnalytics {

    public Map<TaskStatus, Integer> countByStatus(List<TaskProfile> tasks) {
        Map<TaskStatus, Integer> counts = new LinkedHashMap<>();

        for (TaskProfile task : tasks) {
            TaskStatus status = task.getStatus();
            int currentCount = counts.getOrDefault(status, 0);
            counts.put(status, currentCount + 1);
        }

        return counts;
    }

    public Set<String> uniqueCategories(List<TaskProfile> tasks) {
        Set<String> categories = new LinkedHashSet<>();

        for (TaskProfile task : tasks) {
            categories.add(task.getCategory());
        }

        return categories;
    }

    public List<TaskProfile> sortByEstimatedHoursThenId(List<TaskProfile> tasks) {
        List<TaskProfile> sorted = new ArrayList<>(tasks);
        Comparator<TaskProfile> byHoursThenId =
                Comparator.comparingInt(TaskProfile::getEstimatedHours)
                        .thenComparing(TaskProfile::getId);
        sorted.sort(byHoursThenId);
        return sorted;
    }
}
