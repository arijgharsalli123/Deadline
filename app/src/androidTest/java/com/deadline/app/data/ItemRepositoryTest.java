package com.deadline.app.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.database.Cursor;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.deadline.app.data.auth.UserIdProvider;
import com.deadline.app.data.local.AppDatabase;
import com.deadline.app.data.local.ChecklistProgress;
import com.deadline.app.data.local.ExpirationItem;
import com.deadline.app.data.repository.ItemRepository;
import com.deadline.app.data.repository.ItemRepositoryImpl;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

@RunWith(AndroidJUnit4.class)
public class ItemRepositoryTest {

    static class FakeUserIdProvider implements UserIdProvider {
        String uid;

        @Override
        public String getCurrentUserId() {
            return uid;
        }
    }

    private AppDatabase db;
    private FakeUserIdProvider user;
    private ItemRepository repo;

    @Before
    public void setUp() {
        Context ctx = ApplicationProvider.getApplicationContext();
        db = Room.inMemoryDatabaseBuilder(ctx, AppDatabase.class)
                .allowMainThreadQueries()
                .build();

        user = new FakeUserIdProvider();
        user.uid = "userA";

        repo = new ItemRepositoryImpl(db.itemDao(), user, Runnable::run);
    }

    @After
    public void tearDown() {
        db.close();
    }

    private ExpirationItem newItem(String title) {
        ExpirationItem i = new ExpirationItem();
        i.type = "DOCUMENT";
        i.title = title;
        i.category = "IDENTITY";
        i.expirationDate = LocalDate.of(2027, 3, 15);
        i.createdAt = Instant.now().toString();
        i.updatedAt = i.createdAt;
        return i;
    }

    @SuppressWarnings("unchecked")
    private <T> T getValue(LiveData<T> live) throws InterruptedException {
        final Object[] box = new Object[1];
        CountDownLatch latch = new CountDownLatch(1);

        Observer<T> observer = t -> {
            box[0] = t;
            latch.countDown();
        };

        InstrumentationRegistry.getInstrumentation()
                .runOnMainSync(() -> live.observeForever(observer));

        assertTrue("LiveData sans valeur", latch.await(3, TimeUnit.SECONDS));

        InstrumentationRegistry.getInstrumentation()
                .runOnMainSync(() -> live.removeObserver(observer));

        return (T) box[0];
    }

    @Test
    public void insertThenReadViaRepository() throws Exception {
        repo.insert(newItem("Passeport"), r -> assertTrue(r.isSuccess()));

        List<ExpirationItem> list = getValue(repo.observeAll());

        assertEquals(1, list.size());
        assertEquals("Passeport", list.get(0).title);
        assertEquals(LocalDate.of(2027, 3, 15), list.get(0).expirationDate);
        assertEquals("userA", list.get(0).userId);
    }

    @Test
    public void twoUsersNeverSeeEachOthersData() throws Exception {
        ExpirationItem a1 = newItem("A1");
        repo.insert(a1, null);
        repo.insert(newItem("A2"), null);

        user.uid = "userB";

        assertEquals(0, getValue(repo.observeAll()).size());
        assertNull(getValue(repo.observeById(a1.id)));
        assertEquals(0, db.itemDao().getAllSync("userB").size());

        repo.insert(newItem("B1"), null);
        assertEquals(1, getValue(repo.observeAll()).size());

        user.uid = "userA";
        assertEquals(2, getValue(repo.observeAll()).size());
    }

    @Test
    public void insertWithoutUserFails() {
        user.uid = null;

        final boolean[] failed = {false};

        repo.insert(newItem("X"), r -> failed[0] = !r.isSuccess());

        assertTrue(failed[0]);
        assertEquals(0, db.itemDao().getAllSync("userA").size());
    }

    @Test
    public void deleteItemCascadesToChecklist() {
        ExpirationItem item = newItem("CIN");
        item.userId = "userA";

        db.itemDao().insert(item);

        ChecklistProgress p = new ChecklistProgress();
        p.itemId = item.id;
        p.stepId = "s1";
        p.done = true;

        db.checklistDao().upsert(p);

        assertEquals(1, countChecklistRows());

        db.itemDao().deleteById("userA", item.id);

        assertEquals(0, countChecklistRows());
    }

    private int countChecklistRows() {
        try (Cursor c = db.query("SELECT COUNT(*) FROM checklist_progress", null)) {
            c.moveToFirst();
            return c.getInt(0);
        }
    }
}