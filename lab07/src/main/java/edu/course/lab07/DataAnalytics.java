package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public final class DataAnalytics {

    // 1. Отфильтровать объекты по статусу
    public List<Task> filterByStatus(List<Task> tasks, Status status) {
        return tasks.stream()
                .filter(task -> task.getStatus() == status)
                .toList();
    }

    // 2. Получить отсортированный список нормализованных текстовых категорий
    public List<String> sortedNormalizedCategories(List<Task> tasks) {
        return tasks.stream()
                .map(Task::getCategory)
                .map(String::trim)
                .map(String::toLowerCase)
                .distinct()
                .sorted()
                .toList();
    }

    // 3. Посчитать число объектов по категории через groupingBy и counting
    public Map<String, Long> countByCategory(List<Task> tasks) {
        return tasks.stream()
                .collect(Collectors.groupingBy(
                        Task::getCategory,
                        Collectors.counting()
                ));
    }

    // 4. Найти объект с максимальным числовым показателем и вернуть Optional
    public Optional<Task> findMaxEstimatedHours(List<Task> tasks) {
        return tasks.stream()
                .max(Comparator.comparingInt(Task::getEstimatedHours));
    }

    // 5. Получить новый список объектов, отсортированный по двум ключам
    public List<Task> sortedByStatusAndHours(List<Task> tasks) {
        return tasks.stream()
                .sorted(Comparator.comparing(Task::getStatus)
                        .thenComparingInt(Task::getEstimatedHours))
                .toList();
    }
}