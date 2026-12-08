package com.deadline.app.domain;

import static org.junit.Assert.*;

import com.deadline.app.data.local.ChecklistProgress;

import java.util.ArrayList;
import java.util.List;
import org.junit.Test;

public class ChecklistSummaryTest {
    private ChecklistProgress p(String step, boolean done) {
        ChecklistProgress c = new ChecklistProgress(); c.itemId = "i"; c.stepId = step; c.done = done; return c;
    }

    @Test public void nothing_done() { assertEquals(0, ChecklistSummary.doneCount(7, new ArrayList<>())); }
    @Test public void null_progress_is_zero() { assertEquals(0, ChecklistSummary.doneCount(3, null)); }
    @Test public void counts_only_done_rows() {
        List<ChecklistProgress> l = new ArrayList<>();
        l.add(p("step-0", true)); l.add(p("step-1", false)); l.add(p("step-2", true));
        assertEquals(2, ChecklistSummary.doneCount(7, l));
        assertTrue(ChecklistSummary.isDone(0, l));
        assertFalse(ChecklistSummary.isDone(1, l));
        assertFalse(ChecklistSummary.isDone(3, l));
    }
    @Test public void rows_for_steps_that_no_longer_exist_are_ignored() {
        List<ChecklistProgress> l = new ArrayList<>();
        l.add(p("step-5", true));
        assertEquals(0, ChecklistSummary.doneCount(3, l));
    }
}
