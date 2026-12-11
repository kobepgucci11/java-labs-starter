package edu.course.lab08;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;

class BatchProcessorTest {

    @TempDir
    Path tempDir;

    // --- Последовательная версия ---

    @Test
    void testSequentialEmpty() {
        BatchProcessor<String, String> processor = new BatchProcessor<>();
        List<TaskResult<String>> results = processor.processSequentially(
                List.of(),
                (String input) -> input.toUpperCase()
        );
        assertTrue(results.isEmpty());
    }

    @Test
    void testSequentialSuccess() {
        BatchProcessor<String, String> processor = new BatchProcessor<>();
        List<TaskResult<String>> results = processor.processSequentially(
                List.of("a", "b", "c"),
                (String input) -> input.toUpperCase()
        );
        assertEquals(3, results.size());
        assertTrue(results.stream().allMatch(TaskResult::isSuccess));
        assertEquals("A", results.get(0).value());
        assertEquals("B", results.get(1).value());
        assertEquals("C", results.get(2).value());
    }

    @Test
    void testSequentialOneError() {
        BatchProcessor<String, Integer> processor = new BatchProcessor<>();
        List<TaskResult<Integer>> results = processor.processSequentially(
                List.of("1", "bad", "3"),
                (String input) -> Integer.parseInt(input)
        );
        assertEquals(3, results.size());
        assertTrue(results.get(0).isSuccess());
        assertFalse(results.get(1).isSuccess());
        assertNotNull(results.get(1).error());
        assertTrue(results.get(2).isSuccess());
    }

    @Test
    void testSequentialInputNotModified() {
        BatchProcessor<String, String> processor = new BatchProcessor<>();
        List<String> input = List.of("a", "b");
        processor.processSequentially(input, (String s) -> s);
        assertEquals(List.of("a", "b"), input);
    }

    // --- Конкурентная версия ---

    @Test
    void testConcurrentEmpty() throws InterruptedException {
        BatchProcessor<String, String> processor = new BatchProcessor<>();
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<String>> results = processor.processConcurrently(
                    List.of(),
                    (String input) -> input.toUpperCase(),
                    executor
            );
            assertTrue(results.isEmpty());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void testConcurrentSuccess() throws InterruptedException {
        BatchProcessor<String, String> processor = new BatchProcessor<>();
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<String>> results = processor.processConcurrently(
                    List.of("a", "b", "c"),
                    (String input) -> input.toUpperCase(),
                    executor
            );
            assertEquals(3, results.size());
            assertTrue(results.stream().allMatch(TaskResult::isSuccess));
            assertEquals("A", results.get(0).value());
            assertEquals("B", results.get(1).value());
            assertEquals("C", results.get(2).value());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void testConcurrentOneError() throws InterruptedException {
        BatchProcessor<String, Integer> processor = new BatchProcessor<>();
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<Integer>> results = processor.processConcurrently(
                    List.of("1", "bad", "3"),
                    (String input) -> Integer.parseInt(input),
                    executor
            );
            assertEquals(3, results.size());
            assertTrue(results.get(0).isSuccess());
            assertFalse(results.get(1).isSuccess());
            assertNotNull(results.get(1).error());
            assertTrue(results.get(2).isSuccess());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void testConcurrentInputNotModified() throws InterruptedException {
        BatchProcessor<String, String> processor = new BatchProcessor<>();
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<String> input = List.of("a", "b");
            processor.processConcurrently(input, (String s) -> s, executor);
            assertEquals(List.of("a", "b"), input);
        } finally {
            executor.shutdown();
        }
    }

    // --- Профильный тест (файлы) ---

    @Test
    void testFileProcessing() throws Exception {
        Path file1 = tempDir.resolve("f1.txt");
        Path file2 = tempDir.resolve("f2.txt");
        Files.write(file1, List.of("line1", "line2"), StandardCharsets.UTF_8);
        Files.write(file2, List.of("line1", "", "line3"), StandardCharsets.UTF_8);

        BatchProcessor<Path, Integer> processor = new BatchProcessor<>();
        FileTaskFunction function = new FileTaskFunction();
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<Integer>> results = processor.processConcurrently(
                    List.of(file1, file2),
                    function,
                    executor
            );
            assertEquals(2, results.size());
            assertTrue(results.get(0).isSuccess());
            assertEquals(2, results.get(0).value());
            assertTrue(results.get(1).isSuccess());
            assertEquals(2, results.get(1).value());
        } finally {
            executor.shutdown();
        }
    }
}