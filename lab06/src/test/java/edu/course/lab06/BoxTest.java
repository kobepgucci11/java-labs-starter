package edu.course.lab06;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BoxTest {

    @Test
    void testStringBox() {
        Box<String> box = new Box<>("Hello");
        assertEquals("Hello", box.get());
        box.set("World");
        assertEquals("World", box.get());
    }

    @Test
    void testIntegerBox() {
        Box<Integer> box = new Box<>(42);
        assertEquals(42, box.get());
        box.set(100);
        assertEquals(100, box.get());
    }

    // Некомпилируемая строка (для проверки типа):
    // Box<String> stringBox = new Box<>(123); // ошибка компиляции: int нельзя передать в Box<String>
}