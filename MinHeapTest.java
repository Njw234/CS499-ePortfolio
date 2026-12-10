package com.example.nickwilliamscs360project2;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.example.nickwilliamscs360project2.algorithms.MinHeap;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Random;

public class MinHeapTest {

    private static List<Integer> drain(MinHeap<Integer> heap) {
        List<Integer> out = new ArrayList<>();
        while (!heap.isEmpty()) out.add(heap.poll());
        return out;
    }

    @Test
    public void add_thenPoll_returnsValuesSmallestFirst() {
        MinHeap<Integer> heap = new MinHeap<>(Comparator.<Integer>naturalOrder());
        Random random = new Random(7);
        List<Integer> values = new ArrayList<>();
        for (int i = 0; i < 200; i++) {
            int v = random.nextInt(1000);
            values.add(v);
            heap.add(v);
        }
        Collections.sort(values);
        assertEquals(values, drain(heap));
    }

    @Test
    public void heapifyConstructor_producesValidHeap() {
        List<Integer> values = new ArrayList<>();
        for (int i = 50; i > 0; i--) values.add(i % 13);
        MinHeap<Integer> heap = new MinHeap<>(values, Comparator.<Integer>naturalOrder());
        Collections.sort(values);
        assertEquals(values.size(), heap.size());
        assertEquals(values, drain(heap));
    }

    @Test
    public void peek_doesNotRemove() {
        MinHeap<Integer> heap = new MinHeap<>(Comparator.<Integer>naturalOrder());
        heap.add(4);
        heap.add(1);
        assertEquals(Integer.valueOf(1), heap.peek());
        assertEquals(2, heap.size());
    }

    @Test
    public void emptyHeap_peekIsNullAndPollThrows() {
        MinHeap<Integer> heap = new MinHeap<>(Comparator.<Integer>naturalOrder());
        assertTrue(heap.isEmpty());
        assertNull(heap.peek());
        assertThrows(NoSuchElementException.class, heap::poll);
    }
}
