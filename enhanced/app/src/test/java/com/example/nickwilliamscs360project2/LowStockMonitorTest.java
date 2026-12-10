package com.example.nickwilliamscs360project2;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.example.nickwilliamscs360project2.algorithms.LowStockMonitor;
import com.example.nickwilliamscs360project2.model.Item;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class LowStockMonitorTest {

    private final LowStockMonitor monitor = new LowStockMonitor(5);

    private final List<Item> items = Arrays.asList(
            new Item(1, "Bolts", 40),
            new Item(2, "Springs", 3),
            new Item(3, "Hinges", 0),
            new Item(4, "Anchors", 5),     // exactly at the threshold counts as low
            new Item(5, "Clamps", 6),      // one above does not
            new Item(6, "Brackets", 3));

    @Test
    public void mostUrgent_returnsLowestFirst_withNameTieBreak() {
        List<Item> urgent = monitor.mostUrgent(items, 10);
        assertEquals(4, urgent.size());
        assertEquals("Hinges", urgent.get(0).getName());
        assertEquals("Brackets", urgent.get(1).getName());   // 3, ties with Springs, B before S
        assertEquals("Springs", urgent.get(2).getName());
        assertEquals("Anchors", urgent.get(3).getName());
    }

    @Test
    public void mostUrgent_respectsTheLimit() {
        List<Item> urgent = monitor.mostUrgent(items, 2);
        assertEquals(2, urgent.size());
        assertEquals("Hinges", urgent.get(0).getName());
    }

    @Test
    public void countLow_countsEveryItemAtOrBelowThreshold() {
        assertEquals(4, monitor.countLow(items));
    }

    @Test
    public void emptyOrNoLowItems_returnsEmptyList() {
        assertTrue(monitor.mostUrgent(Collections.<Item>emptyList(), 3).isEmpty());
        assertTrue(monitor.mostUrgent(null, 3).isEmpty());
        assertTrue(monitor.mostUrgent(Collections.singletonList(new Item(1, "Bolts", 50)), 3).isEmpty());
        assertTrue(monitor.mostUrgent(items, 0).isEmpty());
    }

    @Test
    public void negativeThreshold_isRejected() {
        assertThrows(IllegalArgumentException.class, () -> new LowStockMonitor(-1));
    }
}
