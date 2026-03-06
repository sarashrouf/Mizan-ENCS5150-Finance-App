package birzeit.edu.a1220481_1220686_courseproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.View;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.navigation.NavController;
import androidx.navigation.NavOptions;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.google.android.material.navigation.NavigationView;
import com.google.android.material.snackbar.Snackbar;

import birzeit.edu.a1220481_1220686_courseproject.database.DatabaseHelper;
import birzeit.edu.a1220481_1220686_courseproject.databinding.ActivityMainBinding;
import birzeit.edu.a1220481_1220686_courseproject.utils.SessionManager;
import birzeit.edu.a1220481_1220686_courseproject.utils.SettingsManager;

public class MainActivity extends AppCompatActivity {

    private AppBarConfiguration mAppBarConfiguration;
    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        // ✅ Apply dark/light BEFORE super.onCreate()
        SettingsManager settings = new SettingsManager(this);
        AppCompatDelegate.setDefaultNightMode(
                settings.isDarkMode()
                        ? AppCompatDelegate.MODE_NIGHT_YES
                        : AppCompatDelegate.MODE_NIGHT_NO
        );

        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Toolbar
        setSupportActionBar(binding.appBarMain.toolbar);

        // FAB


        DrawerLayout drawerLayout = binding.drawerLayout;
        NavigationView navigationView = binding.navView;

        // Top-level destinations
        mAppBarConfiguration = new AppBarConfiguration.Builder(
                R.id.nav_home,
                R.id.nav_income,
                R.id.nav_expenses,
                //R.id.nav_settings,
                R.id.nav_budgets,
                R.id.nav_profile,
                R.id.nav_reports
        )
                .setOpenableLayout(drawerLayout)
                .build();

        NavController navController =
                Navigation.findNavController(this, R.id.nav_host_fragment_content_main);

        NavigationUI.setupActionBarWithNavController(this, navController, mAppBarConfiguration);
        NavigationUI.setupWithNavController(navigationView, navController);

        // ---------- Drawer Header ----------
        View headerView = navigationView.getHeaderView(0);
        android.widget.TextView tvName = headerView.findViewById(R.id.tvHeaderName);
        android.widget.TextView tvEmail = headerView.findViewById(R.id.textView);
        ImageView ivProfile = headerView.findViewById(R.id.imageView);

        SessionManager session = SessionManager.getInstance(this);
        DatabaseHelper db = new DatabaseHelper(this);

        String email = session.getLoggedInEmail();

        if (email != null && !email.isEmpty()) {
            birzeit.edu.a1220481_1220686_courseproject.models.User user = db.getUser(email);

            if (user != null) {
                tvName.setText(user.getFirstName() + " " + user.getLastName());
                tvEmail.setText(user.getEmail());

                if (user.getPhotoUri() != null && !user.getPhotoUri().isEmpty()) {
                    try {
                        ivProfile.setImageURI(android.net.Uri.parse(user.getPhotoUri()));
                    } catch (Exception e) {
                        ivProfile.setImageResource(R.mipmap.ic_launcher_round);
                    }
                } else {
                    ivProfile.setImageResource(R.mipmap.ic_launcher_round);
                }
            }
        } else {
            tvName.setText("Guest");
            tvEmail.setText("");
            ivProfile.setImageResource(R.mipmap.ic_launcher_round);
        }

        // ---------- Drawer item clicks ----------
        navigationView.setNavigationItemSelectedListener(item -> {

            if (item.getItemId() == R.id.nav_logout) {

                SessionManager.getInstance(this).logout();

                Intent intent = new Intent(
                        this,
                        birzeit.edu.a1220481_1220686_courseproject.activities.LoginActivity.class
                );
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                return true;
            }

            boolean handled = NavigationUI.onNavDestinationSelected(item, navController);

            if (handled) drawerLayout.closeDrawers();

            return handled;
        });
    }

    // ---------- Three dots menu ----------
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {

        if (item.getItemId() == R.id.action_settings) {

            NavController navController =
                    Navigation.findNavController(this, R.id.nav_host_fragment_content_main);

            NavOptions navOptions = new NavOptions.Builder()
                    .setPopUpTo(R.id.nav_home, false)
                    .setLaunchSingleTop(true)
                    .build();

            navController.navigate(R.id.nav_settings, null, navOptions);
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    // ---------- Up button ----------
    @Override
    public boolean onSupportNavigateUp() {
        NavController navController =
                Navigation.findNavController(this, R.id.nav_host_fragment_content_main);

        return NavigationUI.navigateUp(navController, mAppBarConfiguration)
                || super.onSupportNavigateUp();
    }
}
