package org.example.fibheap;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class FibonacciHeapTest {

    private String findLog(List<String> log, String prefix) {
        return log.stream()
                .filter(s -> s.startsWith(prefix))
                .findFirst()
                .orElse(null);
    }

    // Тест 1: Порядок вставки
    @Test
    void testInsertOrder() {
        FibonacciHeap heap = new FibonacciHeap();
        heap.insert(1);
        heap.insert(2);
        heap.insert(3);

        List<String> log = heap.getLog();

        assertTrue(log.contains("INSERT 1"));
        assertTrue(log.contains("INSERT 2"));
        assertTrue(log.contains("INSERT 3"));

        String lastStructure = log.get(log.size() - 1);
        assertTrue(lastStructure.contains("B0<-min"),
                "min должен быть помечен как <-min");
        assertTrue(lastStructure.contains("B0<-min") && lastStructure.contains("1"),
                "Минимальный элемент должен быть 1");
    }

    // Тест 2: Структура после INSERT 1, 2, 3
    @Test
    void testStructureAfterThreeInserts() {
        FibonacciHeap heap = new FibonacciHeap();
        heap.insert(1);
        heap.insert(2);
        heap.insert(3);

        List<String> log = heap.getLog();
        String structure = log.get(log.size() - 1);

        long b0count = structure.lines()
                .filter(l -> l.startsWith("STRUCTURE:"))
                .mapToLong(l -> l.chars().filter(c -> c == '0').count())
                .sum();
        assertTrue(b0count >= 3, "Должно быть минимум три B0 в заголовке");
        assertTrue(structure.contains("B0<-min"), "Минимум (1) должен быть помечен");
    }

    // Тест 3: RemoveMin возвращает минимум и выполняет консолидацию
    @Test
    void testRemoveMinReturnsMinAndConsolidates() {
        FibonacciHeap heap = new FibonacciHeap();
        heap.insert(5);
        heap.insert(2);
        heap.insert(8);

        assertEquals(2, heap.removeMin());

        List<String> log = heap.getLog();
        assertTrue(log.contains("REMOVE_MIN 2"), "Лог должен содержать REMOVE_MIN 2");

        String structure = log.get(log.size() - 1);
        assertTrue(structure.contains("B1"), "После consolidate из 2 узлов должно быть B1");

        boolean correctOrder = structure.contains("5 8");
        assertTrue(correctOrder, "Неверный порядок элементов");
    }

    // Тест 4: Корректный порядок извлечений
    @Test
    void testCorrectExtractionOrder() {
        FibonacciHeap heap = new FibonacciHeap();
        heap.insert(10);
        heap.insert(1);
        heap.insert(3);

        assertEquals(1, heap.removeMin());
        assertEquals(3, heap.removeMin());
        assertEquals(10, heap.removeMin());
    }

    // Тест 5: Пустая куча бросает исключение
    @Test
    void testEmptyHeapThrows() {
        FibonacciHeap heap = new FibonacciHeap();
        assertThrows(IllegalStateException.class, heap::removeMin);
        assertTrue(heap.getLog().contains("REMOVE_MIN EMPTY"));
    }

    // Тест 6: Последовательность лога соответствует операциям
    @Test
    void testLogSequence() {
        FibonacciHeap heap = new FibonacciHeap();
        heap.insert(4);
        heap.insert(7);
        heap.insert(2);
        heap.removeMin();

        List<String> log = heap.getLog();

        List<String> ops = log.stream()
                .filter(s -> s.startsWith("INSERT") || s.startsWith("REMOVE_MIN"))
                .toList();

        assertEquals("INSERT 4",     ops.get(0));
        assertEquals("INSERT 7",     ops.get(1));
        assertEquals("INSERT 2",     ops.get(2));
        assertEquals("REMOVE_MIN 2", ops.get(3));
    }

    // Тест 7: Структура после RemoveMin с 4 элементами
    @Test
    void testStructureAfterRemoveMin4Elements() {
        FibonacciHeap heap = new FibonacciHeap();
        heap.insert(1);
        heap.insert(2);
        heap.insert(3);
        heap.insert(4);
        heap.removeMin();

        List<String> log = heap.getLog();
        String structure = log.get(log.size() - 1);

        assertTrue(structure.contains("B1"), "Должно быть B1: " + structure);
        assertTrue(structure.contains("B0"), "Должно быть B0: " + structure);
        assertFalse(structure.contains("B2"), "B2 не должно быть при 3 узлах: " + structure);
    }

    // Тест 8: Структура после RemoveMin с 9 элементами
    @Test
    void testStructureAfterRemove9Elements() {
        FibonacciHeap heap = new FibonacciHeap();
        heap.insert(1);
        heap.insert(2);
        heap.insert(3);
        heap.insert(4);
        heap.insert(0);
        heap.insert(6);
        heap.insert(8);
        heap.insert(5);
        heap.insert(7);
        heap.removeMin();

        List<String> log = heap.getLog();
        String structure = log.get(log.size() - 1);

        assertTrue(structure.contains("B3<-min"),
                "Ожидается B3<-min:\n" + structure);

        String treeLine = structure.lines()
                .filter(l -> !l.startsWith("STRUCTURE"))
                .findFirst()
                .orElse("");
        assertEquals("1 7 5 2 8 3 4 6", treeLine,
                "Порядок не совпадает:\n" + treeLine);
    }

    // Тест 9: Визуализация дерева
    @Test
    void testTreeVisualization() {
        FibonacciHeap heap = new FibonacciHeap();
        heap.insert(1);
        heap.insert(2);
        heap.insert(3);
        heap.insert(4);
        heap.insert(5);
        heap.removeMin();

        List<String> log = heap.getLog();
        String structure = log.get(log.size() - 1);

        assertTrue(structure.contains("B2<-min"),
                "После removeMin из 5 элементов ожидается B2<-min:\n" + structure);

        boolean hasAllNodes = structure.contains("2") &&
                structure.contains("3") &&
                structure.contains("4") &&
                structure.contains("5");
        assertTrue(hasAllNodes,
                "Все узлы должны присутствовать в структуре:\n" + structure);

        boolean noIndents = structure.lines()
                .filter(l -> !l.startsWith("STRUCTURE"))
                .noneMatch(l -> l.startsWith("  "));
        assertTrue(noIndents,
                "Вывод не должен содержать отступов:\n" + structure);
    }

    // Тест 10: Вставка Integer.MAX_VALUE и Integer.MIN_VALUE
    @Test
    void testExtremeValues() {
        FibonacciHeap heap = new FibonacciHeap();
        heap.insert(Integer.MAX_VALUE);
        heap.insert(Integer.MIN_VALUE);
        heap.insert(0);

        // MIN_VALUE должен быть минимумом
        assertEquals(Integer.MIN_VALUE, heap.removeMin());
        assertEquals(0, heap.removeMin());
        assertEquals(Integer.MAX_VALUE, heap.removeMin());
    }

    // Тест 11: Вставка одинаковых значений (дубликаты)
    @Test
    void testDuplicateValues() {
        FibonacciHeap heap = new FibonacciHeap();
        heap.insert(5);
        heap.insert(5);
        heap.insert(5);

        // Все три должны извлечься без ошибок
        assertEquals(5, heap.removeMin());
        assertEquals(5, heap.removeMin());
        assertEquals(5, heap.removeMin());

        // После этого куча пуста
        assertThrows(IllegalStateException.class, heap::removeMin);
    }

    // Тест 12: Отрицательные значения
    @Test
    void testNegativeValues() {
        FibonacciHeap heap = new FibonacciHeap();
        heap.insert(-1);
        heap.insert(-100);
        heap.insert(-50);
        heap.insert(0);

        assertEquals(-100, heap.removeMin());
        assertEquals(-50, heap.removeMin());
        assertEquals(-1, heap.removeMin());
        assertEquals(0, heap.removeMin());
    }

    // Тест 13: Глубина дерева — 64 элемента дают B5 B4 B3 B2 B1 B0 после одного removeMin
    // 2^6 = 64, после удаления минимума из 64 узлов -> 63 узла
    @Test
    void testDepthWith64Elements() {
        FibonacciHeap heap = new FibonacciHeap();

        // Вставляем 64 элемента, минимум = 0
        for (int i = 63; i >= 1; i--) {
            heap.insert(i);
        }
        heap.insert(0);

        // Удаляем минимум — консолидация 63 узлов даёт B6 (2^6 = 64, -1 = 63)
        heap.removeMin();

        List<String> log = heap.getLog();
        String structure = log.get(log.size() - 1);

        // 63 = 32 + 16 + 8 + 4 + 2 + 1 = 2^5 + 2^4 + 2^3 + 2^2 + 2^1 + 2^0
        // Значит должны быть деревья B5 B4 B3 B2 B1 B0
        assertTrue(structure.contains("B5"), "Должно быть B5: " + structure);
        assertTrue(structure.contains("B4"), "Должно быть B4: " + structure);
        assertTrue(structure.contains("B3"), "Должно быть B3: " + structure);
        assertTrue(structure.contains("B2"), "Должно быть B2: " + structure);
        assertTrue(structure.contains("B1"), "Должно быть B1: " + structure);
        assertTrue(structure.contains("B0"), "Должно быть B0: " + structure);
    }

    // Тест 14: 65 элементов — после removeMin одно дерево B6
    // 2^0 + 2^1 + ... + 2^5 + 1 = 64, после удаления min из 65 → B6
    @Test
    void testDepthWith65Elements() {
        FibonacciHeap heap = new FibonacciHeap();

        for (int i = 64; i >= 1; i--) {
            heap.insert(i);
        }
        heap.insert(0);

        heap.removeMin(); // удаляем 0, остаётся 64 узла

        List<String> log = heap.getLog();
        String structure = log.get(log.size() - 1);

        // 64 = 2^6 → одно дерево B6
        assertTrue(structure.contains("B6<-min"),
                "После removeMin из 65 элементов ожидается одно дерево B6<-min:\n" + structure);

        // Убеждаемся что других деревьев нет
        String header = structure.lines()
                .filter(l -> l.startsWith("STRUCTURE:"))
                .findFirst()
                .orElse("");
        assertEquals("STRUCTURE: B6<-min", header.trim(),
                "Должно быть ровно одно дерево B6:\n" + header);
    }

    // Тест 15: Глубокое дерево — все узлы достижимы после многих removeMin
    @Test
    void testDeepTreeAllNodesReachable() {
        FibonacciHeap heap = new FibonacciHeap();
        int n = 65;

        for (int i = n; i >= 0; i--) {
            heap.insert(i);
        }

        // Извлекаем все элементы и проверяем порядок
        for (int i = 0; i <= n; i++) {
            assertEquals(i, heap.removeMin(),
                    "Нарушен порядок извлечения на шаге " + i);
        }

        // После извлечения всех — куча пуста
        assertThrows(IllegalStateException.class, heap::removeMin);
    }
}