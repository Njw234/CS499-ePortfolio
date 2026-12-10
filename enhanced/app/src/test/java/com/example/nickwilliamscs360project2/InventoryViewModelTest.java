package com.example.nickwilliamscs360project2;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.example.nickwilliamscs360project2.data.InventoryRepository;
import com.example.nickwilliamscs360project2.fakes.FakeInventoryDataSource;
import com.example.nickwilliamscs360project2.model.Item;
import com.example.nickwilliamscs360project2.ui.inventory.InventoryViewModel;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import com.example.nickwilliamscs360project2.algorithms.SortOption;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class InventoryViewModelTest {

    @Rule
    public InstantTaskExecutorRule instantRule = new InstantTaskExecutorRule();

    private InventoryViewModel viewModel;

    @Before
    public void setUp() {
        InventoryRepository repository = new InventoryRepository(new FakeInventoryDataSource(), Runnable::run);
        viewModel = new InventoryViewModel(repository);
    }

    private Item firstItem() {
        return viewModel.getItems().getValue().get(0);
    }

    @Test
    public void onAddItem_validInput_addsItemAndPostsMessage() {
        viewModel.onAddItem("Gears", "4");
        assertEquals(1, viewModel.getItems().getValue().size());
        assertEquals("Gears added", viewModel.getMessage().getValue().peekContent());
    }

    @Test
    public void onAddItem_badQuantity_postsValidationError() {
        viewModel.onAddItem("Gears", "four");
        assertEquals(0, viewModel.getItems().getValue().size());
        assertEquals("Quantity must be a whole number", viewModel.getMessage().getValue().peekContent());
    }

    @Test
    public void onDecrement_toZero_firesOutOfStockEvent() {
        viewModel.onAddItem("Springs", "1");
        viewModel.onDecrement(firstItem());
        assertEquals(0, firstItem().getQuantity());
        assertNotNull(viewModel.getOutOfStock().getValue());
        assertEquals("Springs", viewModel.getOutOfStock().getValue().peekContent().getName());
    }

    @Test
    public void onDecrement_atZero_doesNotGoNegative() {
        viewModel.onAddItem("Springs", "0");
        viewModel.onDecrement(firstItem());
        assertEquals(0, firstItem().getQuantity());
        assertEquals("Springs is already out of stock", viewModel.getMessage().getValue().peekContent());
    }

    @Test
    public void onIncrement_increasesQuantity() {
        viewModel.onAddItem("Bolts", "2");
        viewModel.onIncrement(firstItem());
        assertEquals(3, firstItem().getQuantity());
        assertNull(viewModel.getOutOfStock().getValue());
    }

    @Test
    public void event_isOnlyHandledOnce() {
        viewModel.onAddItem("Bolts", "2");
        assertEquals("Bolts added", viewModel.getMessage().getValue().getContentIfNotHandled());
        assertNull(viewModel.getMessage().getValue().getContentIfNotHandled());
    }

    // --- Milestone Three: search, sort and low-stock ---

    /** MediatorLiveData only updates while observed, the same as on a real screen. */
    private <T> void observe(androidx.lifecycle.LiveData<T> live) {
        live.observeForever(value -> { });
    }

    private static List<String> names(List<Item> items) {
        List<String> out = new ArrayList<>();
        for (Item item : items) out.add(item.getName());
        return out;
    }

    private void addSample() {
        viewModel.onAddItem("Bolts", "12");
        viewModel.onAddItem("Anchors", "2");
        viewModel.onAddItem("Brackets", "30");
        viewModel.onAddItem("Washers", "4");
    }

    @Test
    public void visibleItems_defaultToNameOrder() {
        observe(viewModel.getVisibleItems());
        addSample();
        assertEquals(Arrays.asList("Anchors", "Bolts", "Brackets", "Washers"),
                names(viewModel.getVisibleItems().getValue()));
    }

    @Test
    public void search_thenSort_filtersAndReorders() {
        observe(viewModel.getVisibleItems());
        addSample();
        viewModel.onSearchChanged("b");
        assertEquals(Arrays.asList("Bolts", "Brackets"), names(viewModel.getVisibleItems().getValue()));
        viewModel.onSortSelected(SortOption.QUANTITY_HIGH_TO_LOW);
        assertEquals(Arrays.asList("Brackets", "Bolts"), names(viewModel.getVisibleItems().getValue()));
        viewModel.onSearchChanged("");
        assertEquals(Arrays.asList("Brackets", "Bolts", "Washers", "Anchors"),
                names(viewModel.getVisibleItems().getValue()));
    }

    @Test
    public void lowStock_updatesAfterEveryChange() {
        observe(viewModel.getLowStock());
        addSample();
        assertEquals(Arrays.asList("Anchors", "Washers"), names(viewModel.getLowStock().getValue()));

        Item bolts = null;
        for (Item item : viewModel.getItems().getValue()) if (item.getName().equals("Bolts")) bolts = item;
        for (int i = 0; i < 12; i++) {
            viewModel.onDecrement(bolts);
            for (Item item : viewModel.getItems().getValue()) if (item.getName().equals("Bolts")) bolts = item;
        }
        assertEquals(Arrays.asList("Bolts", "Anchors", "Washers"), names(viewModel.getLowStock().getValue()));
    }

    @Test
    public void crossingThreshold_postsRunningLowMessage() {
        viewModel.onAddItem("Springs", "6");
        viewModel.onDecrement(firstItem());
        assertEquals("Springs is running low (5 left)", viewModel.getMessage().getValue().peekContent());
    }

    @Test
    public void duplicateAdd_postsFriendlyMessage() {
        viewModel.onAddItem("Gears", "4");
        viewModel.onAddItem("gears", "1");
        assertEquals(1, viewModel.getItems().getValue().size());
        assertEquals("Gears already exists. Use + and - to change its quantity.",
                viewModel.getMessage().getValue().peekContent());
    }
}
