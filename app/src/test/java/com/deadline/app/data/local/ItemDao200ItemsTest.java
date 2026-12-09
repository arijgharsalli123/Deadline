package com.deadline.app.data.local;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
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
public class ItemDao200ItemsTest {

    @Test
    public void insert_200_items_and_verify_ascending_expiration_order() {
        Context context = ApplicationProvider.getApplicationContext();

        AppDatabase database = Room.inMemoryDatabaseBuilder(
                context,
                AppDatabase.class
        ).allowMainThreadQueries().build();

        try {
            ItemDao dao = database.itemDao();
            LocalDate today = LocalDate.now();

            for (int i = 0; i < 200; i++) {
                ExpirationItem item = new ExpirationItem();
                item.userId = "test-user";
                item.type = "DOCUMENT";
                item.title = "Document test " + (i + 1);
                item.category = "Test";
                item.expirationDate = today.plusDays(200 - i);
                item.createdAt = today.toString();
                item.updatedAt = today.toString();

                dao.insert(item);
            }

            ExpirationItem otherUserItem = new ExpirationItem();
            otherUserItem.userId = "other-user";
            otherUserItem.type = "DOCUMENT";
            otherUserItem.title = "Autre utilisateur";
            otherUserItem.category = "Test";
            otherUserItem.expirationDate = today;
            otherUserItem.createdAt = today.toString();
            otherUserItem.updatedAt = today.toString();
            dao.insert(otherUserItem);

            List<ExpirationItem> items = dao.getAllSync("test-user");

            assertEquals("La liste doit contenir exactement 200 éléments",
                    200, items.size());

            assertFalse("La liste ne doit pas être vide", items.isEmpty());

            for (int i = 1; i < items.size(); i++) {
                assertTrue(
                        "Les dates doivent être classées par ordre croissant",
                        !items.get(i).expirationDate.isBefore(
                                items.get(i - 1).expirationDate
                        )
                );
            }

            assertEquals("Le premier élément doit avoir la date la plus proche",
                    today.plusDays(1), items.get(0).expirationDate);

            assertEquals("Le dernier élément doit avoir la date la plus éloignée",
                    today.plusDays(200),
                    items.get(items.size() - 1).expirationDate);

        } finally {
            database.close();
        }
    }
}