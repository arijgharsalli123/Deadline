package com.deadline.app;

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
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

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
    }

    @Override
    protected void onStart() {
        super.onStart();

        if (userIdProvider != null) {
            userIdProvider.startListening();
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