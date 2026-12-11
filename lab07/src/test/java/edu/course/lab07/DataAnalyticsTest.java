package edu.course.lab07;

import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

class DataAnalyticsTest {

    private final DataAnalytics analytics = new DataAnalytics();

    private List<Task> createTasks() {
        return List.of(
                new Task("T-1", "Alpha", "backend", 8, Status.READY),
                new Task("T-2", "Beta", "frontend", 4, Status.DONE),
                new Task("T-3", "Gamma", "backend", 6, Status.READY),
                new Task("T-4", "Delta", "qa", 2, Status.IN_PROGRESS)
        );
    }

    @Test
    void testEmptyList() {
        List<Task> empty = List.of();
        assertTrue(analytics.filterByStatus(empty, Status.READY).isEmpty());
        assertTrue(analytics.sortedNormalizedCategories(empty).isEmpty());
        assertTrue(analytics.countByCategory(empty).isEmpty());
        assertTrue(analytics.findMaxEstimatedHours(empty).isEmpty());
        assertTrue(analytics.sortedByStatusAndHours(empty).isEmpty());
    }

    @Test
    void testSingleElement() {
        List<Task> single = List.of(new Task("T-1", "Alpha", "backend", 8, Status.READY));
        assertEquals(1, analytics.filterByStatus(single, Status.READY).size());
        assertEquals(List.of("backend"), analytics.sortedNormalizedCategories(single));
        assertEquals(1, analytics.countByCategory(single).get("backend"));
        assertEquals("T-1", analytics.findMaxEstimatedHours(single).orElseThrow().getId());
    }

    @Test
    void testFilterByStatus() {
        List<Task> tasks = createTasks();
        List<Task> ready = analytics.filterByStatus(tasks, Status.READY);
        assertEquals(2, ready.size());
        assertTrue(ready.stream().allMatch(t -> t.getStatus() == Status.READY));
    }

    @Test
    void testSortedNormalizedCategories() {
        List<Task> tasks = createTasks();
        List<String> categories = analytics.sortedNormalizedCategories(tasks);
        assertEquals(List.of("backend", "frontend", "qa"), categories);
    }

    @Test
    void testCountByCategory() {
        List<Task> tasks = createTasks();
        Map<String, Long> counts = analytics.countByCategory(tasks);
        assertEquals(2L, counts.get("backend"));
        assertEquals(1L, counts.get("frontend"));
        assertEquals(1L, counts.get("qa"));
    }

    @Test
    void testFindMaxEstimatedHours() {
        List<Task> tasks = createTasks();
        Optional<Task> max = analytics.findMaxEstimatedHours(tasks);
        assertTrue(max.isPresent());
        assertEquals("T-1", max.get().getId()); // 8 часов
    }

    @Test
    void testFindMaxOnEmpty() {
        assertTrue(analytics.findMaxEstimatedHours(List.of()).isEmpty());
    }

    @Test
    void testSortedByStatusAndHours() {
        List<Task> tasks = createTasks();
        List<Task> sorted = analytics.sortedByStatusAndHours(tasks);


        assertEquals("T-3", sorted.get(0).getId());
        assertEquals("T-1", sorted.get(1).getId());
        assertEquals("T-4", sorted.get(2).getId());
        assertEquals("T-2", sorted.get(3).getId());
    }

    @Test
    void testOriginalListNotModified() {
        List<Task> tasks = createTasks();
        analytics.sortedByStatusAndHours(tasks);
        analytics.filterByStatus(tasks, Status.READY);
        analytics.sortedNormalizedCategories(tasks);

        assertEquals("T-1", tasks.get(0).getId());
        assertEquals("T-2", tasks.get(1).getId());
        assertEquals("T-3", tasks.get(2).getId());
        assertEquals("T-4", tasks.get(3).getId());
    }
}