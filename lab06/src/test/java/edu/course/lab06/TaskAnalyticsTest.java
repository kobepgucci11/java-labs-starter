package edu.course.lab06;

import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Map;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class TaskAnalyticsTest {

    private List<ProjectTask> createTasks() {
        return List.of(
                new ProjectTask("T-1", "Alpha", "backend", 8, Status.READY),
                new ProjectTask("T-2", "Beta", "frontend", 4, Status.DONE),
                new ProjectTask("T-3", "Gamma", "backend", 8, Status.READY),
                new ProjectTask("T-4", "Delta", "qa", 2, Status.IN_PROGRESS)
        );
    }

    @Test
    void testCountByStatus() {
        TaskAnalytics analytics = new TaskAnalytics();
        Map<Status, Integer> result = analytics.countByStatus(createTasks());

        assertEquals(2, result.get(Status.READY));
        assertEquals(1, result.get(Status.DONE));
        assertEquals(1, result.get(Status.IN_PROGRESS));
        assertNull(result.get(Status.BLOCKED));
    }

    @Test
    void testUniqueCategories() {
        TaskAnalytics analytics = new TaskAnalytics();
        Set<String> result = analytics.uniqueCategories(createTasks());

        assertEquals(3, result.size());
        assertTrue(result.contains("backend"));
        assertTrue(result.contains("frontend"));
        assertTrue(result.contains("qa"));
    }

    @Test
    void testSortedByHoursThenId() {
        TaskAnalytics analytics = new TaskAnalytics();
        List<ProjectTask> sorted = analytics.sortedByHoursThenId(createTasks());

        assertEquals(4, sorted.size());
        assertEquals("T-4", sorted.get(0).getId()); // 2 часа
        assertEquals("T-2", sorted.get(1).getId()); // 4 часа
        assertEquals("T-1", sorted.get(2).getId()); // 8 часов, id T-1 < T-3
        assertEquals("T-3", sorted.get(3).getId()); // 8 часов
    }

    @Test
    void testOriginalListNotModified() {
        List<ProjectTask> original = createTasks();
        TaskAnalytics analytics = new TaskAnalytics();
        analytics.sortedByHoursThenId(original);

        // Проверяем, что исходный список остался в том же порядке
        assertEquals("T-1", original.get(0).getId());
        assertEquals("T-2", original.get(1).getId());
    }
}