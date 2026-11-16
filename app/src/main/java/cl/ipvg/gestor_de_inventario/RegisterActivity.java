package cl.ipvg.gestor_de_inventario;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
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

public class RegisterActivity extends AppCompatActivity {

    private EditText editFirstName, editSecondName, editRun, editEmail, editPassword;
    private EditText editPhone, editCity, editRegion, editCountry, editAddress;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        editFirstName = findViewById(R.id.editFirstName);
        editSecondName = findViewById(R.id.editSecondName);
        editRun = findViewById(R.id.editRun);
        editEmail = findViewById(R.id.editRegisterEmail);
        editPassword = findViewById(R.id.editRegisterPassword);
        editPhone = findViewById(R.id.editPhone);
        editCity = findViewById(R.id.editCity);
        editRegion = findViewById(R.id.editRegion);
        editCountry = findViewById(R.id.editCountry);
        editAddress = findViewById(R.id.editAddress);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        findViewById(R.id.btnConfirmarRegistro).setOnClickListener(v -> registrarTrabajador());
        findViewById(R.id.btnVolverLogin).setOnClickListener(v -> finish());
    }

    private void registrarTrabajador() {
        String firstName = editFirstName.getText() != null ? editFirstName.getText().toString().trim() : "";
        String secondName = editSecondName.getText() != null ? editSecondName.getText().toString().trim() : "";
        String run = editRun.getText() != null ? editRun.getText().toString().trim() : "";
        String email = editEmail.getText() != null ? editEmail.getText().toString().trim() : "";
        String password = editPassword.getText() != null ? editPassword.getText().toString().trim() : "";
        String phone = editPhone.getText() != null ? editPhone.getText().toString().trim() : "";
        String city = editCity.getText() != null ? editCity.getText().toString().trim() : "";
        String region = editRegion.getText() != null ? editRegion.getText().toString().trim() : "";
        String country = editCountry.getText() != null ? editCountry.getText().toString().trim() : "";
        String address = editAddress.getText() != null ? editAddress.getText().toString().trim() : "";

        if (TextUtils.isEmpty(firstName)) {
            editFirstName.setError(getString(R.string.err_campo_requerido));
            return;
        }

        if (TextUtils.isEmpty(run)) {
            editRun.setError(getString(R.string.err_campo_requerido));
            return;
        }

        if (run.length() < 9 || run.length() > 10 || run.charAt(run.length() - 2) != '-') {
            editRun.setError("Formato de RUT inválido. Ejemplo: 12345678-9");
            Toast.makeText(this, "Ingrese un RUT válido con guión (ej: 12345678-9)", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            editEmail.setError("Ingrese un correo válido");
            return;
        }

        if (password.length() < 8 || password.length() > 20) {
            editPassword.setError("La contraseña debe tener entre 8 y 20 caracteres");
            return;
        }

        Toast.makeText(this, "Registrando trabajador...", Toast.LENGTH_SHORT).show();

        // Autenticacion del trabajador
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, authTask -> {
                    if (authTask.isSuccessful() && authTask.getResult().getUser() != null) {
                        // De momento el rol por defecto será el de administrador para poder probar todas las funcionalidades disponibles
                        Role defaultRole = new Role("Administrador", "Acceso a todas las funcionalidades de la app", 3, "ADMINISTRADOR");

                        Worker newWorker = new Worker(firstName, secondName, city, region, country, run, address, phone, defaultRole);
                        // Se utilizará el id generado por firebase Auth para acceder a cada registro de FireStore
                        String uid = authTask.getResult().getUser().getUid();

                        db.collection("Worker")
                                .document(uid)
                                .set(newWorker)
                                .addOnSuccessListener(aVoid -> {
                                    // Establecer el usuario recién registrado en la sesión global
                                    UserSession.getInstancia().setWorkerActual(newWorker);

                                    Toast.makeText(RegisterActivity.this, "Trabajador registrado con éxito", Toast.LENGTH_SHORT).show();
                                    Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
                                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                    startActivity(intent);
                                    finish();
                                })
                                .addOnFailureListener(e -> Toast.makeText(RegisterActivity.this, "Error al guardar trabajador: " + e.getLocalizedMessage(), Toast.LENGTH_LONG).show());
                    } else {
                        String errorMsg = authTask.getException() != null ? authTask.getException().getLocalizedMessage() : "Error en autenticación";
                        Toast.makeText(RegisterActivity.this, "Error al crear usuario: " + errorMsg, Toast.LENGTH_LONG).show();
                    }
                });
    }
}
