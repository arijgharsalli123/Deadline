package com.deadline.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.navigation.NavController;
import androidx.navigation.NavDestination;
import androidx.navigation.NavGraph;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.deadline.app.data.auth.FirebaseUserIdProvider;
import com.deadline.app.data.auth.UserIdProviderRegistry;
import com.deadline.app.data.preferences.ThemePreferences;
import com.deadline.app.reminders.NotificationHelper;
import com.deadline.app.reminders.WorkManagerReminderPlanner;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    enum ReminderNavigationAction {
        NONE,
        DETAIL,
        DETAIL_THEN_GUIDE,
        GUIDE
    }

    static ReminderNavigationAction reminderNavigationAction(
            String reminderType,
            boolean itemDetailDisplayed,
            boolean sameItemDetail,
            boolean guideDisplayed,
            boolean sameItemGuide
    ) {
        boolean start = "START".equals(reminderType);
        if (start && guideDisplayed && sameItemGuide) {
            return ReminderNavigationAction.NONE;
        }
        if (start && itemDetailDisplayed && sameItemDetail) {
            return ReminderNavigationAction.GUIDE;
        }
        if (itemDetailDisplayed && sameItemDetail) {
            return ReminderNavigationAction.NONE;
        }
        return start
                ? ReminderNavigationAction.DETAIL_THEN_GUIDE
                : ReminderNavigationAction.DETAIL;
    }

    private static final Set<Integer> TOP_LEVEL = new HashSet<>(Arrays.asList(
            R.id.dashboardFragment,
            R.id.itemListFragment,
            R.id.settingsFragment
    ));

    private static final Set<Integer> PRIVATE_DESTINATIONS = new HashSet<>(Arrays.asList(
            R.id.dashboardFragment,
            R.id.itemListFragment,
            R.id.settingsFragment,
            R.id.itemFormFragment,
            R.id.itemDetailFragment,
            R.id.guideFragment,
            R.id.typePickerFragment
    ));

    private NavController navController;
    private FirebaseUserIdProvider userIdProvider;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemePreferences.applySavedMode(this);
        super.onCreate(savedInstanceState);

        userIdProvider = new FirebaseUserIdProvider();
        UserIdProviderRegistry.set(userIdProvider);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        View root = findViewById(R.id.main);

        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars()
            );

            v.setPadding(
                    bars.left,
                    bars.top,
                    bars.right,
                    bars.bottom
            );

            return insets;
        });

        NavHostFragment host = (NavHostFragment)
                getSupportFragmentManager()
                        .findFragmentById(R.id.nav_host_fragment);

        if (host == null) {
            throw new IllegalStateException("NavHostFragment introuvable");
        }

        navController = host.getNavController();

        if (savedInstanceState == null) {
            NavGraph graph = navController.getNavInflater()
                    .inflate(R.navigation.nav_graph);

            boolean loggedIn =
                    FirebaseAuth.getInstance().getCurrentUser() != null;

            graph.setStartDestination(
                    loggedIn
                            ? R.id.dashboardFragment
                            : R.id.loginFragment
            );

            navController.setGraph(graph);
        }

        BottomNavigationView bottomNav = findViewById(R.id.bottom_nav);

        NavigationUI.setupWithNavController(
                bottomNav,
                navController
        );

        navController.addOnDestinationChangedListener(
                (controller, destination, args) ->
                        bottomNav.setVisibility(
                                TOP_LEVEL.contains(destination.getId())
                                        ? View.VISIBLE
                                        : View.GONE
                        )
        );

        handleReminderIntent(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleReminderIntent(intent);
    }

    private void handleReminderIntent(Intent intent) {
        if (intent == null || navController == null) {
            return;
        }
        String itemId = intent.getStringExtra(NotificationHelper.EXTRA_ITEM_ID);
        String reminderUserId = intent.getStringExtra(NotificationHelper.EXTRA_USER_ID);
        String reminderType = intent.getStringExtra(NotificationHelper.EXTRA_REMINDER_TYPE);
        intent.removeExtra(NotificationHelper.EXTRA_ITEM_ID);
        intent.removeExtra(NotificationHelper.EXTRA_USER_ID);
        intent.removeExtra(NotificationHelper.EXTRA_REMINDER_TYPE);

        if (itemId == null || reminderUserId == null) {
            return;
        }
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || !reminderUserId.equals(user.getUid())) {
            return;
        }

        NavDestination destination = navController.getCurrentDestination();
        String currentItemId = null;
        boolean itemDetailDisplayed = destination != null
                && destination.getId() == R.id.itemDetailFragment;
        boolean guideDisplayed = destination != null
                && destination.getId() == R.id.guideFragment;
        androidx.navigation.NavBackStackEntry entry =
                navController.getCurrentBackStackEntry();
        Bundle currentArguments = entry == null ? null : entry.getArguments();
        if (currentArguments != null) {
            currentItemId = currentArguments.getString("itemId");
        }
        boolean sameItemDetail = itemDetailDisplayed
                && itemId.equals(currentItemId);
        boolean sameItemGuide = guideDisplayed
                && itemId.equals(currentItemId);
        ReminderNavigationAction action = reminderNavigationAction(
                reminderType,
                itemDetailDisplayed,
                sameItemDetail,
                guideDisplayed,
                sameItemGuide
        );
        if (action == ReminderNavigationAction.NONE) {
            return;
        }
        if (action == ReminderNavigationAction.GUIDE) {
            Bundle guideArguments = new Bundle();
            guideArguments.putString("itemId", itemId);
            navController.navigate(R.id.guideFragment, guideArguments);
            return;
        }
        Bundle arguments = new Bundle();
        arguments.putString("itemId", itemId);
        if ("START".equals(reminderType)) {
            arguments.putBoolean("openGuide", true);
        }
        navController.navigate(R.id.itemDetailFragment, arguments);
    }

    @Override
    protected void onStart() {
        super.onStart();

        if (userIdProvider != null) {
            userIdProvider.startListening();
            String userId = userIdProvider.getCurrentUserId();
            if (userId != null && !userId.trim().isEmpty()) {
                new WorkManagerReminderPlanner(getApplicationContext()).rescheduleAll(userId);
            }
        }

        if (navController == null) return;

        NavDestination destination = navController.getCurrentDestination();

        boolean loggedIn =
                FirebaseAuth.getInstance().getCurrentUser() != null;

        if (!loggedIn
                && destination != null
                && PRIVATE_DESTINATIONS.contains(destination.getId())) {
            navController.navigate(R.id.action_global_to_login);
        }
    }

    @Override
    protected void onStop() {
        if (userIdProvider != null) {
            userIdProvider.stopListening();
        }
        super.onStop();
    }
}