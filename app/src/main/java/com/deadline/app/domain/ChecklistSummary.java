package com.deadline.app.domain;

import com.deadline.app.data.local.ChecklistProgress;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Progression de la checklist (US-17, F-64) : « 3 sur 7 ». Aucune classe Android. */
public final class ChecklistSummary {
    private ChecklistSummary() {}

    /** Identifiant stable d'une étape : sa position dans la fiche. Ne pas réordonner les étapes d'une fiche publiée. */
    public static String stepId(int index) { return "step-" + index; }

    /** Nombre d'étapes cochées parmi les étapes actuelles de la fiche (les anciennes lignes sont ignorées). */
    public static int doneCount(int stepCount, List<ChecklistProgress> progress) {
        Set<String> done = new HashSet<>();
        if (progress != null) for (ChecklistProgress p : progress) if (p.done) done.add(p.stepId);
        int n = 0;
        for (int i = 0; i < stepCount; i++) if (done.contains(stepId(i))) n++;
        return n;
    }

    public static boolean isDone(int index, List<ChecklistProgress> progress) {
        if (progress != null) for (ChecklistProgress p : progress) if (p.done && stepId(index).equals(p.stepId)) return true;
        return false;
    }
}
