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

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class AuthActivity extends AppCompatActivity {

    private EditText inputEmail, inputPassword;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_auth);

        inputEmail = findViewById(R.id.editEmail);
        inputPassword = findViewById(R.id.editPassword);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        findViewById(R.id.btnIniciarSesion).setOnClickListener(v -> {
            if (validarCamposBasicos()) {
                iniciarSesionConFirebase();
            }
        });

        findViewById(R.id.btnRegistrarse).setOnClickListener(v -> {
            Intent intent = new Intent(AuthActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onStart() {
        super.onStart();

        if (mAuth.getCurrentUser() != null) {
            String uid = mAuth.getCurrentUser().getUid();
            db.collection("Worker").document(uid).get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            Worker workerLogueado = documentSnapshot.toObject(Worker.class);
                            UserSession.getInstancia().setWorkerActual(workerLogueado);

                            Intent intent = new Intent(AuthActivity.this, MainActivity.class);
                            startActivity(intent);
                            finish();
                        }
                    });
        }
    }

    private boolean validarCamposBasicos() {
        String email = inputEmail.getText() != null ? inputEmail.getText().toString().trim() : "";
        String password = inputPassword.getText() != null ? inputPassword.getText().toString().trim() : "";

        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(AuthActivity.this, "Debe ingresar un correo electrónico válido", Toast.LENGTH_SHORT).show();
            inputEmail.setError("Correo inválido");
            return false;
        }

        if (password.length() < 8 || password.length() > 20) {
            Toast.makeText(AuthActivity.this, "La contraseña debe tener entre 8 y 20 caracteres", Toast.LENGTH_SHORT).show();
            inputPassword.setError("Contraseña inválida (8 a 20 caracteres)");
            return false;
        }

        return true;
    }

    private void iniciarSesionConFirebase() {
        String email = inputEmail.getText().toString().trim();
        String password = inputPassword.getText().toString().trim();

        Toast.makeText(this, "Iniciando sesión...", Toast.LENGTH_SHORT).show();

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, authTask -> {
                    if (authTask.isSuccessful() && authTask.getResult().getUser() != null) {

                        String uid = authTask.getResult().getUser().getUid();

                        db.collection("Worker")
                                .document(uid)
                                .get()
                                .addOnSuccessListener(documentSnapshot -> {
                                    if (documentSnapshot.exists()) {
                                        Worker workerLogueado = documentSnapshot.toObject(Worker.class);

                                        // El usuario se guarda en una instancia global para utilizar sus datos en las demás pantallas
                                        UserSession.getInstancia().setWorkerActual(workerLogueado);

                                        String nombreUsuario = workerLogueado != null ? workerLogueado.get_first_name() : "";
                                        Toast.makeText(AuthActivity.this, "Bienvenido/a " + nombreUsuario, Toast.LENGTH_SHORT).show();

                                        Intent intent = new Intent(AuthActivity.this, MainActivity.class);
                                        startActivity(intent);
                                        finish();
                                    } else {
                                        Toast.makeText(AuthActivity.this, "Error: No se encontró la información del trabajador en la base de datos.", Toast.LENGTH_LONG).show();
                                    }
                                })
                                .addOnFailureListener(e -> Toast.makeText(AuthActivity.this, "Error al consultar la base de datos: " + e.getLocalizedMessage(), Toast.LENGTH_LONG).show());

                    } else {
                        String errorMsg = authTask.getException() != null ? authTask.getException().getLocalizedMessage() : "Credenciales incorrectas";
                        Toast.makeText(AuthActivity.this, "Error de autenticación: " + errorMsg, Toast.LENGTH_LONG).show();
                    }
                });
    }
}
