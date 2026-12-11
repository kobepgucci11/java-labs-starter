package edu.course.lab06;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class TaskAnalytics {

    // 1. Число задач по статусам
    public Map<Status, Integer> countByStatus(List<ProjectTask> tasks) {
        Map<Status, Integer> result = new HashMap<>();
        for (ProjectTask task : tasks) {
            Status status = task.getStatus();
            result.put(status, result.getOrDefault(status, 0) + 1);
        }
        return result;
    }

    // 2. Уникальные категории
    public Set<String> uniqueCategories(List<ProjectTask> tasks) {
        Set<String> categories = new HashSet<>();
        for (ProjectTask task : tasks) {
            categories.add(task.getCategory());
        }
        return categories;
    }

    // 3. Новый список, отсортированный по трудоемкости и id
    public List<ProjectTask> sortedByHoursThenId(List<ProjectTask> tasks) {
        List<ProjectTask> copy = new ArrayList<>(tasks); // копия, чтобы не менять исходный
        copy.sort(new Comparator<ProjectTask>() {
            @Override
            public int compare(ProjectTask a, ProjectTask b) {
                int byHours = Integer.compare(a.getEstimatedHours(), b.getEstimatedHours());
                if (byHours != 0) {
                    return byHours;
                }
                return a.getId().compareTo(b.getId());
            }
        });
        return copy;
    }
}