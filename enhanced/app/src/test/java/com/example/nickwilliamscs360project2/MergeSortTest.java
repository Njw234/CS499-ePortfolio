package com.example.nickwilliamscs360project2;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.example.nickwilliamscs360project2.algorithms.MergeSort;
import com.example.nickwilliamscs360project2.algorithms.SortOption;
import com.example.nickwilliamscs360project2.model.Item;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class MergeSortTest {

    @Test
    public void emptyAndSingleLists_areReturnedUnchanged() {
        assertTrue(MergeSort.sort(new ArrayList<Integer>(), Comparator.naturalOrder()).isEmpty());
        assertEquals(Collections.singletonList(7),
                MergeSort.sort(Collections.singletonList(7), Comparator.<Integer>naturalOrder()));
    }

    @Test
    public void randomLists_matchJavaLibrarySort() {
        Random random = new Random(42);   // fixed seed keeps the test repeatable
        for (int size : new int[] {2, 3, 10, 101, 1000}) {
            List<Integer> values = new ArrayList<>();
            for (int i = 0; i < size; i++) values.add(random.nextInt(500) - 250);
            List<Integer> expected = new ArrayList<>(values);
            Collections.sort(expected);
            assertEquals(expected, MergeSort.sort(values, Comparator.<Integer>naturalOrder()));
        }
    }

    @Test
    public void inputListIsNotModified() {
        List<Integer> values = new ArrayList<>(Arrays.asList(3, 1, 2));
        MergeSort.sort(values, Comparator.<Integer>naturalOrder());
        assertEquals(Arrays.asList(3, 1, 2), values);
    }

    @Test
    public void sortIsStable_tiesKeepTheirOriginalOrder() {
        // Same quantity, different ids. Sorting by quantity only must keep id order 1, 2, 3.
        List<Item> items = Arrays.asList(new Item(1, "C", 5), new Item(2, "A", 5),
                new Item(3, "B", 5), new Item(4, "D", 1));
        List<Item> sorted = MergeSort.sort(items, Comparator.comparingInt(Item::getQuantity));
        assertEquals(4, sorted.get(0).getId());
        assertEquals(1, sorted.get(1).getId());
        assertEquals(2, sorted.get(2).getId());
        assertEquals(3, sorted.get(3).getId());
    }

    @Test
    public void sortOptions_orderItemsAsLabelled() {
        List<Item> items = Arrays.asList(new Item(1, "bolts", 9), new Item(2, "Anchors", 2),
                new Item(3, "Clamps", 9));
        assertEquals("Anchors", MergeSort.sort(items, SortOption.NAME_A_TO_Z.comparator()).get(0).getName());
        assertEquals("Clamps", MergeSort.sort(items, SortOption.NAME_Z_TO_A.comparator()).get(0).getName());
        assertEquals("Anchors", MergeSort.sort(items, SortOption.QUANTITY_LOW_TO_HIGH.comparator()).get(0).getName());
        // Tie on 9: name breaks the tie, so bolts comes before Clamps
        List<Item> high = MergeSort.sort(items, SortOption.QUANTITY_HIGH_TO_LOW.comparator());
        assertEquals("bolts", high.get(0).getName());
        assertEquals("Clamps", high.get(1).getName());
    }
}
