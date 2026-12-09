package com.deadline.app.reminders;

import static org.junit.Assert.assertEquals;

import android.view.View;

import androidx.fragment.app.testing.FragmentScenario;
import androidx.fragment.app.FragmentFactory;

import com.deadline.app.BuildConfig;
import com.deadline.app.R;
import com.deadline.app.TestApplication;
import com.deadline.app.ui.settings.SettingsFragment;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, application = TestApplication.class)
public class ReminderSettingsUiTest {

    @Test
    public void reminder_test_button_is_limited_to_debug_builds() {
        try (FragmentScenario<SettingsFragment> scenario =
                     FragmentScenario.launchInContainer(
                             SettingsFragment.class,
                             null,
                             R.style.Theme_Deadline,
                             (FragmentFactory) null
                     )) {
            scenario.onFragment(fragment -> assertEquals(
                    BuildConfig.DEBUG ? View.VISIBLE : View.GONE,
                    fragment.requireView()
                            .findViewById(R.id.button_test_reminder)
                            .getVisibility()
            ));
        }
    }
}
