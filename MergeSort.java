package com.example.nickwilliamscs360project2.algorithms;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Stable, top-down merge sort.
 *
 * Time:  O(n log n) in the best, average and worst case.
 * Space: O(n) for one shared buffer, allocated once per sort.
 *
 * Stability matters here: when two items tie on the sort key (for example the same
 * quantity), they keep their previous order, so rows do not jump around on screen.
 * The input list is never modified; a new sorted list is returned.
 */
public final class MergeSort {

    private MergeSort() { }

    public static <T> List<T> sort(List<T> input, Comparator<? super T> comparator) {
        int n = input.size();
        List<T> result = new ArrayList<>(input);
        if (n < 2) {
            return result;
        }
        // One working array and one buffer, reused through the whole recursion
        @SuppressWarnings("unchecked")
        T[] data = (T[]) result.toArray();
        @SuppressWarnings("unchecked")
        T[] buffer = (T[]) new Object[n];
        sortRange(data, buffer, 0, n - 1, comparator);

        result.clear();
        for (T value : data) {
            result.add(value);
        }
        return result;
    }

    private static <T> void sortRange(T[] data, T[] buffer, int low, int high,
                                      Comparator<? super T> comparator) {
        if (low >= high) {
            return;
        }
        int mid = low + (high - low) / 2;   // avoids int overflow on very large ranges
        sortRange(data, buffer, low, mid, comparator);
        sortRange(data, buffer, mid + 1, high, comparator);

        // Halves already in order: skip the merge. Makes sorting an already sorted list O(n).
        if (comparator.compare(data[mid], data[mid + 1]) <= 0) {
            return;
        }
        merge(data, buffer, low, mid, high, comparator);
    }

    private static <T> void merge(T[] data, T[] buffer, int low, int mid, int high,
                                  Comparator<? super T> comparator) {
        System.arraycopy(data, low, buffer, low, high - low + 1);
        int left = low;
        int right = mid + 1;
        int out = low;
        while (left <= mid && right <= high) {
            // "<= 0" takes from the left half on ties, which is what keeps the sort stable
            if (comparator.compare(buffer[left], buffer[right]) <= 0) {
                data[out++] = buffer[left++];
            } else {
                data[out++] = buffer[right++];
            }
        }
        while (left <= mid) {
            data[out++] = buffer[left++];
        }
        // Anything left in the right half is already in place
    }
}
