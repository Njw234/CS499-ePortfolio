package com.example.nickwilliamscs360project2.algorithms;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Array-backed binary min-heap.
 *
 * The smallest element (by the comparator) is always at index 0.
 * For a node at index i, its children are at 2i + 1 and 2i + 2,
 * and its parent is at (i - 1) / 2.
 *
 *   add / poll:        O(log n)
 *   peek / size:       O(1)
 *   build from a list: O(n) using bottom-up heapify
 */
public final class MinHeap<T> {

    private final List<T> heap;
    private final Comparator<? super T> comparator;

    public MinHeap(Comparator<? super T> comparator) {
        this.comparator = comparator;
        this.heap = new ArrayList<>();
    }

    /**
     * Builds a heap from existing values in O(n).
     * Calling add() n times would cost O(n log n) instead.
     */
    public MinHeap(Collection<? extends T> values, Comparator<? super T> comparator) {
        this.comparator = comparator;
        this.heap = new ArrayList<>(values);
        // Leaves are already valid heaps, so start at the last parent and sift each one down
        for (int i = heap.size() / 2 - 1; i >= 0; i--) {
            siftDown(i);
        }
    }

    public void add(T value) {
        heap.add(value);
        siftUp(heap.size() - 1);
    }

    /** Returns the smallest element without removing it, or null if empty. */
    public T peek() {
        return heap.isEmpty() ? null : heap.get(0);
    }

    /** Removes and returns the smallest element. */
    public T poll() {
        if (heap.isEmpty()) {
            throw new NoSuchElementException("Heap is empty");
        }
        T min = heap.get(0);
        T last = heap.remove(heap.size() - 1);
        if (!heap.isEmpty()) {
            heap.set(0, last);
            siftDown(0);
        }
        return min;
    }

    public int size() { return heap.size(); }

    public boolean isEmpty() { return heap.isEmpty(); }

    private void siftUp(int index) {
        while (index > 0) {
            int parent = (index - 1) / 2;
            if (comparator.compare(heap.get(index), heap.get(parent)) >= 0) {
                return;
            }
            swap(index, parent);
            index = parent;
        }
    }

    private void siftDown(int index) {
        int size = heap.size();
        while (true) {
            int left = 2 * index + 1;
            int right = left + 1;
            int smallest = index;
            if (left < size && comparator.compare(heap.get(left), heap.get(smallest)) < 0) {
                smallest = left;
            }
            if (right < size && comparator.compare(heap.get(right), heap.get(smallest)) < 0) {
                smallest = right;
            }
            if (smallest == index) {
                return;
            }
            swap(index, smallest);
            index = smallest;
        }
    }

    private void swap(int a, int b) {
        T temp = heap.get(a);
        heap.set(a, heap.get(b));
        heap.set(b, temp);
    }
}
