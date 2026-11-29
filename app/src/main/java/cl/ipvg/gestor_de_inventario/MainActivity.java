package cl.ipvg.gestor_de_inventario;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.navigation.NavController;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import androidx.navigation.fragment.NavHostFragment;

import cl.ipvg.gestor_de_inventario.databinding.ActivityMainBinding;

import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    private AppBarConfiguration appBarConfiguration;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        ActivityMainBinding binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            binding.appBar.setPadding(0, systemBars.top, 0, 0);
            binding.contentMain.bottomNavigation.setPadding(0, 0, 0, systemBars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
        setSupportActionBar(binding.toolbar);

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment_content_main);

        if (navHostFragment != null) {
            NavController navController = navHostFragment.getNavController();

            appBarConfiguration = new AppBarConfiguration.Builder(
                    R.id.ResumenFragment,
                    R.id.CatalogoFragment,
                    R.id.CarritoFragment,
                    R.id.RegistrarProductoFragment
            ).build();
            NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);

            NavigationUI.setupWithNavController(binding.contentMain.bottomNavigation, navController);

            Worker workerActual = UserSession.getInstancia().getWorkerActual();
            int levelAccess = (workerActual != null && workerActual.getRol() != null) ? workerActual.getRol().get_level() : 0;

            if (levelAccess < 3) {
                binding.contentMain.bottomNavigation.getMenu()
                        .findItem(R.id.RegistrarProductoFragment)
                        .setVisible(false);
            }

            if (levelAccess < 2) {
                binding.contentMain.bottomNavigation.getMenu()
                        .findItem(R.id.CarritoFragment)
                        .setVisible(false);
            }
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }
    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        MenuItem itemRoles = menu.findItem(R.id.action_admin_roles_top);

        if (itemRoles != null) {
            Worker workerActual = UserSession.getInstancia().getWorkerActual();
            boolean esAdmin = (workerActual != null && workerActual.getRol() != null && workerActual.getRol().get_level() == 3);

            // Si es Admin muestra el apartado de 'Roles'; si no, permanecera oculto
            itemRoles.setVisible(esAdmin);
        }
        return super.onPrepareOptionsMenu(menu);
    }
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_toggle_theme) {
            int currentNightMode = getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
            if (currentNightMode == android.content.res.Configuration.UI_MODE_NIGHT_YES) {
                androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO);
            } else {
                androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES);
            }
            return true;
        } else if (id == R.id.action_logout_top){
            // Se limpia la sesion en local y la de firebase Auth
            com.google.firebase.auth.FirebaseAuth.getInstance().signOut();
            UserSession.getInstancia().cerrarSesion();

            Intent intent = new Intent(MainActivity.this, AuthActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return true;
        } else if (id == R.id.action_admin_roles_top){
            Worker workerActual = UserSession.getInstancia().getWorkerActual();

            if (workerActual != null && workerActual.getRol() != null && workerActual.getRol().get_level() == 3) {
                NavHostFragment hostFragment = (NavHostFragment) getSupportFragmentManager()
                        .findFragmentById(R.id.nav_host_fragment_content_main);
                if (hostFragment != null) {
                    hostFragment.getNavController().navigate(R.id.RolesFragment);
                }
            } else {
                Toast.makeText(this, "Acceso restringido: Requiere permisos de Administrador.", Toast.LENGTH_SHORT).show();
            }
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onSupportNavigateUp() {
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment_content_main);
        boolean handled = false;
        if (navHostFragment != null) {
            NavController navController = navHostFragment.getNavController();
            handled = NavigationUI.navigateUp(navController, appBarConfiguration);
        }
        return handled || super.onSupportNavigateUp();
    }
}
