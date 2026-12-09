package com.deadline.app.data.local;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;

import com.deadline.app.TestApplication;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.time.LocalDate;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, application = TestApplication.class)
public class ChecklistDaoUserIsolationTest {

    @Test
    public void checklist_writes_are_restricted_to_item_owner() {
        Context context = ApplicationProvider.getApplicationContext();

        AppDatabase database = Room.inMemoryDatabaseBuilder(
                context,
                AppDatabase.class
        ).allowMainThreadQueries().build();

        try {
            ItemDao itemDao = database.itemDao();
            ChecklistDao checklistDao = database.checklistDao();

            ExpirationItem itemA = createItem("user-a", "Document A");
            ExpirationItem itemB = createItem("user-b", "Document B");

            itemDao.insert(itemA);
            itemDao.insert(itemB);

            assertTrue(checklistDao.itemBelongsToUser(itemA.id, "user-a"));
            assertTrue(checklistDao.itemBelongsToUser(itemB.id, "user-b"));
            assertTrue(!checklistDao.itemBelongsToUser(itemA.id, "user-b"));
            assertTrue(!checklistDao.itemBelongsToUser(itemB.id, "user-a"));

            ChecklistProgress attemptedByB = new ChecklistProgress();
            attemptedByB.itemId = itemA.id;
            attemptedByB.stepId = "step-from-b";
            attemptedByB.done = true;

            checklistDao.upsertForUser(attemptedByB, "user-b");

            ChecklistProgress createdByA = new ChecklistProgress();
            createdByA.itemId = itemA.id;
            createdByA.stepId = "step-from-a";
            createdByA.done = true;

            checklistDao.upsertForUser(createdByA, "user-a");

            List<ChecklistProgress> result =
                    checklistDao.getForItemSync("user-a", itemA.id);

            assertEquals("A doit avoir exactement une etape", 1, result.size());
            assertEquals("step-from-a", result.get(0).stepId);
            assertTrue(result.get(0).done);

            assertTrue(
                    "B ne doit voir aucune checklist de l'item A",
                    checklistDao.getForItemSync("user-b", itemA.id).isEmpty()
            );

        } finally {
            database.close();
        }
    }

    private ExpirationItem createItem(String uid, String title) {
        LocalDate today = LocalDate.now();

        ExpirationItem item = new ExpirationItem();
        item.userId = uid;
        item.type = "DOCUMENT";
        item.title = title;
        item.category = "Test";
        item.expirationDate = today.plusDays(30);
        item.createdAt = today.toString();
        item.updatedAt = today.toString();

        return item;
    }
}