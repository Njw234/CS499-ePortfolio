package com.example.nickwilliamscs360project2;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import com.example.nickwilliamscs360project2.algorithms.InventoryIndex;
import com.example.nickwilliamscs360project2.model.Item;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class InventoryIndexTest {

    private InventoryIndex index;

    @Before
    public void setUp() {
        index = InventoryIndex.build(Arrays.asList(
                new Item(1, "Bolts", 10),
                new Item(2, "washers", 4),
                new Item(3, "Bolt Cutters", 1),
                new Item(4, "Anchors", 8),
                new Item(5, "Brackets", 3)));
    }

    private static List<String> names(List<Item> items) {
        List<String> out = new ArrayList<>();
        for (Item item : items) out.add(item.getName());
        return out;
    }

    @Test
    public void findById_andFindByName_useTheHashMaps() {
        assertEquals("Brackets", index.findById(5).getName());
        assertNull(index.findById(99));
        assertEquals(2, index.findByName("WASHERS").getId());   // case-insensitive
        assertEquals(2, index.findByName("  washers ").getId()); // trimmed
        assertTrue(index.containsName("anchors"));
        assertFalse(index.containsName("nails"));
    }

    @Test
    public void searchByPrefix_returnsOnlyMatchesInNameOrder() {
        assertEquals(Arrays.asList("Bolt Cutters", "Bolts"), names(index.searchByPrefix("bol")));
        assertEquals(Arrays.asList("Bolt Cutters", "Bolts", "Brackets"), names(index.searchByPrefix("B")));
        assertEquals(Collections.singletonList("washers"), names(index.searchByPrefix("Wash")));
    }

    @Test
    public void searchByPrefix_noMatchOrPastEnd_returnsEmpty() {
        assertTrue(index.searchByPrefix("nails").isEmpty());
        assertTrue(index.searchByPrefix("zzz").isEmpty());   // binary search lands past the last item
        assertTrue(index.searchByPrefix("aa").isEmpty());    // lands before the first item
    }

    @Test
    public void blankPrefix_returnsEverythingSortedByName() {
        assertEquals(Arrays.asList("Anchors", "Bolt Cutters", "Bolts", "Brackets", "washers"),
                names(index.searchByPrefix("  ")));
    }

    @Test
    public void emptyInput_usesSharedEmptyIndex() {
        assertSame(InventoryIndex.EMPTY, InventoryIndex.build(Collections.<Item>emptyList()));
        assertSame(InventoryIndex.EMPTY, InventoryIndex.build(null));
        assertEquals(0, InventoryIndex.EMPTY.size());
        assertTrue(InventoryIndex.EMPTY.searchByPrefix("a").isEmpty());
    }
}
