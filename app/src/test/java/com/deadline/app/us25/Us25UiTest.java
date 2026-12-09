package com.deadline.app.us25;

import static org.junit.Assert.*;

import android.app.Application;
import android.content.Context;
import android.os.Bundle;
import android.os.Looper;
import android.view.View;

import androidx.fragment.app.testing.FragmentScenario;
import androidx.test.core.app.ApplicationProvider;

import com.deadline.app.R;
import com.deadline.app.TestApplication;
import com.deadline.app.data.local.AppDatabase;
import com.deadline.app.data.local.ExpirationItem;
import com.deadline.app.ui.dashboard.DashboardFragment;
import com.deadline.app.ui.items.ItemDetailFragment;
import com.deadline.app.ui.items.ItemFormFragment;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TestWatcher;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import java.time.LocalDate;

/** US-25 : écrans réels dans Robolectric (simulation Android, pas un téléphone). Base réelle, utilisateur de test. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, application = TestApplication.class, qualifiers = "fr-w360dp-h780dp")
public class Us25UiTest {
    @Rule public TestWatcher rec = Us25Support.recorder();

    static void settle() throws Exception {
        for (int i = 0; i < 15; i++) { Shadows.shadowOf(Looper.getMainLooper()).idle(); Thread.sleep(100); }
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    static FragmentScenario<DashboardFragment> dash() {
        return FragmentScenario.launchInContainer(DashboardFragment.class, null, R.style.Theme_Deadline, (androidx.fragment.app.FragmentFactory) null);
    }

    @Test public void k01_aucun_document_etat_vide_avec_bouton_ajouter() throws Exception {
        Context c = ApplicationProvider.getApplicationContext();
        AppDatabase.writeExecutor.submit(() -> AppDatabase.getInstance(c).itemDao().deleteAllForUser("test-user")).get();
        try (FragmentScenario<DashboardFragment> s = dash()) {
            settle();
            s.onFragment(f -> {
                View v = f.requireView();
                assertEquals(View.VISIBLE, v.findViewById(R.id.dash_empty).getVisibility());
                assertEquals(View.VISIBLE, v.findViewById(R.id.dash_empty_add).getVisibility());
                assertNotEquals(View.VISIBLE, v.findViewById(R.id.dash_content).getVisibility());
            });
        }
    }

    @Test public void k02_formulaire_vide_refuse_et_indique_les_champs() throws Exception {
        try (FragmentScenario<ItemFormFragment> s = FragmentScenario.launchInContainer(ItemFormFragment.class, null, R.style.Theme_Deadline, (androidx.fragment.app.FragmentFactory) null)) {
            settle();
            s.onFragment(f -> f.requireView().findViewById(R.id.save_button).performClick());
            settle();
            s.onFragment(f -> {
                com.google.android.material.textfield.TextInputLayout name = f.requireView().findViewById(R.id.name_layout);
                assertNotNull("message d'erreur sur le nom", name.getError());
            });
        }
    }

    @Test public void k15_suppression_demande_une_confirmation() throws Exception {
        Context c = ApplicationProvider.getApplicationContext();
        ExpirationItem i = Us25Support.item("test-user", "A confirmer", "Identité", LocalDate.now().plusDays(40));
        AppDatabase.writeExecutor.submit(() -> AppDatabase.getInstance(c).itemDao().insert(i)).get();
        Bundle args = new Bundle(); args.putString("itemId", i.id);
        try (FragmentScenario<ItemDetailFragment> s = FragmentScenario.launchInContainer(ItemDetailFragment.class, args, R.style.Theme_Deadline, (androidx.fragment.app.FragmentFactory) null)) {
            settle();
            s.onFragment(f -> f.requireView().findViewById(R.id.delete_button).performClick());
            settle();
            assertNotNull("boîte de confirmation affichée", org.robolectric.shadows.ShadowDialog.getLatestDialog());
            assertTrue(org.robolectric.shadows.ShadowDialog.getLatestDialog().isShowing());
            assertNotNull("l'élément existe encore avant la confirmation",
                    AppDatabase.writeExecutor.submit(() -> AppDatabase.getInstance(c).itemDao().getByIdSync("test-user", i.id)).get());
        }
    }
}
