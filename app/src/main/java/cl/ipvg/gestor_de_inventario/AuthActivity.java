package cl.ipvg.gestor_de_inventario;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class AuthActivity extends AppCompatActivity {

    private EditText inputEmail, inputPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_auth);

        inputEmail = findViewById(R.id.editEmail);
        inputPassword = findViewById(R.id.editPassword);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Configurar los botones de tu layout
        findViewById(R.id.btnIniciarSesion).setOnClickListener(v -> {
            if (validacionBasica()) {
                Toast.makeText(AuthActivity.this, "Datos válidos, iniciando sesión...", Toast.LENGTH_SHORT).show();
                // Aquí se debería hacer una consulta a la base de datos para
                // verificar que el usuario exista en realidad y determinar su rol.
                // Si el usuario existe se redirigirá a la pantalla principal
                Intent intent = new Intent(this, MainActivity.class);
                startActivity(intent);

            }
        });

        findViewById(R.id.btnRegistrarse).setOnClickListener(v -> {
            if (validacionBasica()) {
                Toast.makeText(AuthActivity.this, "Datos válidos, registrando usuario...", Toast.LENGTH_SHORT).show();
                // Aquí se debería registrar en la base de datos
            }
        });
    }

    private boolean validacionBasica() {
        String email = inputEmail.getText() != null ? inputEmail.getText().toString().trim() : "";
        String password = inputPassword.getText() != null ? inputPassword.getText().toString().trim() : "";

        // Validar correo
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(AuthActivity.this, "Debe ingresar un correo electrónico válido", Toast.LENGTH_SHORT).show();
            inputEmail.setError("Correo inválido");
            return false;
        }

        // Validar contraseña
        if (password.length() < 8 || password.length() > 20) {
            Toast.makeText(AuthActivity.this, "La contraseña debe tener entre 8 y 20 caracteres", Toast.LENGTH_SHORT).show();
            inputPassword.setError("Contraseña inválida (8 a 20 caracteres)");
            return false;
        }

        return true;
    }
}