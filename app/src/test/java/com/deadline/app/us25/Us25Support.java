package com.deadline.app.us25;

import com.deadline.app.data.local.ExpirationItem;
import com.deadline.app.reminders.ReminderPlanner;

import org.junit.rules.TestWatcher;
import org.junit.runner.Description;

import java.io.File;
import java.io.FileWriter;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Outils communs des tests US-25 : planificateur espion, élément d'exemple, enregistrement des résultats. */
final class Us25Support {
    private Us25Support() {}

    /** Planificateur qui note les appels : sert à vérifier le contrat avec les rappels d'Arij (US-14). */
    static final class RecordingPlanner implements ReminderPlanner {
        final List<String> calls = new ArrayList<>();
        ExpirationItem lastScheduled;
        @Override public void schedule(ExpirationItem item) { calls.add("schedule:" + item.id); lastScheduled = item; }
        @Override public void schedule(ExpirationItem item, boolean resetReminderProgramming) {
            calls.add("schedule:" + item.id + ":reset=" + resetReminderProgramming);
            lastScheduled = item;
        }
        @Override public void cancel(String itemId) { calls.add("cancel:" + itemId); }
        @Override public void rescheduleAll(String userId) { calls.add("rescheduleAll:" + userId); }
        @Override public void onRenewalStarted(String itemId) { calls.add("onRenewalStarted:" + itemId); }
    }

    static ExpirationItem item(String uid, String title, String category, LocalDate date) {
        ExpirationItem i = new ExpirationItem();
        i.userId = uid; i.type = "DOCUMENT"; i.title = title; i.category = category;
        i.expirationDate = date; i.reminderDays = 7;
        String now = Instant.now().toString(); i.createdAt = now; i.updatedAt = now;
        return i;
    }

    /** Ecrit une ligne par test dans app/build/us25-results.txt (lue pour remplir le tableau de tests). */
    static TestWatcher recorder() {
        return new TestWatcher() {
            private void write(Description d, String r, Throwable t) {
                try {
                    File f = new File("build/us25-results.txt"); f.getParentFile().mkdirs();
                    try (FileWriter w = new FileWriter(f, true)) {
                        String msg = t == null ? "" : " | " + String.valueOf(t.getMessage()).replace('\n', ' ');
                        w.write(d.getMethodName() + " " + r + msg + "\n");
                    }
                } catch (Exception ignored) { }
            }
            @Override protected void succeeded(Description d) { write(d, "PASS", null); }
            @Override protected void failed(Throwable t, Description d) { write(d, "FAIL", t); }
            @Override protected void skipped(org.junit.AssumptionViolatedException t, Description d) { write(d, "SKIP", t); }
        };
    }
}
