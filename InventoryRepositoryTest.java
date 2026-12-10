package com.example.nickwilliamscs360project2;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.example.nickwilliamscs360project2.data.ErrorHandler;
import com.example.nickwilliamscs360project2.data.InventoryRepository;
import com.example.nickwilliamscs360project2.data.RepositoryCallback;
import com.example.nickwilliamscs360project2.fakes.FakeInventoryDataSource;
import com.example.nickwilliamscs360project2.model.Item;
import com.example.nickwilliamscs360project2.validation.ValidationException;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

public class InventoryRepositoryTest {

    @Rule
    public InstantTaskExecutorRule instantRule = new InstantTaskExecutorRule();

    private FakeInventoryDataSource dataSource;
    private InventoryRepository repository;
    private String lastError;
    private Item lastSuccess;

    private final RepositoryCallback<Item> callback = new RepositoryCallback<Item>() {
        @Override public void onSuccess(Item result) { lastSuccess = result; }
        @Override public void onError(String message) { lastError = message; }
    };

    @Before
    public void setUp() {
        dataSource = new FakeInventoryDataSource();
        // Runnable::run executes work immediately so tests are deterministic
        repository = new InventoryRepository(dataSource, Runnable::run);
    }

    @Test
    public void addItem_validInput_updatesLiveData() throws ValidationException {
        repository.addItem("  Bolts ", 10, callback);
        assertEquals(1, repository.getItems().getValue().size());
        assertEquals("Bolts", repository.getItems().getValue().get(0).getName());
        assertEquals("Bolts", lastSuccess.getName());
        assertNull(lastError);
    }

    @Test
    public void addItem_invalidInput_neverReachesDatabase() {
        assertThrows(ValidationException.class, () -> repository.addItem("", 5, callback));
        assertThrows(ValidationException.class, () -> repository.addItem("Nuts", -3, callback));
        assertEquals(0, dataSource.insertCalls);
    }

    @Test
    public void updateQuantity_negativeIsRejected() throws ValidationException {
        repository.addItem("Washers", 1, callback);
        Item item = repository.getItems().getValue().get(0);
        assertThrows(ValidationException.class, () -> repository.updateQuantity(item, -1, callback));
    }

    @Test
    public void updateQuantity_reloadsList() throws ValidationException {
        repository.addItem("Washers", 1, callback);
        Item item = repository.getItems().getValue().get(0);
        repository.updateQuantity(item, 7, callback);
        assertEquals(7, repository.getItems().getValue().get(0).getQuantity());
    }

    @Test
    public void deleteItem_removesFromList() throws ValidationException {
        repository.addItem("Screws", 3, callback);
        Item item = repository.getItems().getValue().get(0);
        repository.deleteItem(item, callback);
        assertEquals(0, repository.getItems().getValue().size());
    }

    @Test
    public void databaseFailure_isMappedToSafeMessage() throws ValidationException {
        dataSource.throwOnWrite = true;
        repository.addItem("Hinges", 2, callback);
        assertEquals(ErrorHandler.GENERIC_MESSAGE, lastError);
    }

    // --- Milestone Three: HashMap index ---

    @Test
    public void addItem_duplicateName_isRejectedCaseInsensitive() throws ValidationException {
        repository.addItem("Bolts", 5, callback);
        assertThrows(ValidationException.class, () -> repository.addItem("  BOLTS ", 2, callback));
        assertEquals(1, dataSource.insertCalls);   // the duplicate never reached the database
    }

    @Test
    public void index_staysInSyncWithEveryWrite() throws ValidationException {
        repository.addItem("Gears", 4, callback);
        Item gears = repository.getIndex().findByName("gears");
        assertEquals(4, gears.getQuantity());
        assertEquals(gears, repository.findById(gears.getId()));

        repository.updateQuantity(gears, 9, callback);
        assertEquals(9, repository.findById(gears.getId()).getQuantity());

        repository.deleteItem(repository.findById(gears.getId()), callback);
        assertNull(repository.findById(gears.getId()));
        assertEquals(0, repository.getIndex().size());
    }

    @Test
    public void deletedName_canBeAddedAgain() throws ValidationException {
        repository.addItem("Nuts", 1, callback);
        repository.deleteItem(repository.getIndex().findByName("Nuts"), callback);
        repository.addItem("Nuts", 2, callback);
        assertEquals(2, repository.getIndex().findByName("nuts").getQuantity());
    }
}
