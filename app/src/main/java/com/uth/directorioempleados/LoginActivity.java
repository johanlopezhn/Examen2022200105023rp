package com.uth.directorioempleados;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {

    private FirebaseAuth auth;
    private EditText etCorreo, etClave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        auth = FirebaseAuth.getInstance();

        // Si ya hay sesión, ir directo al listado
        if (auth.getCurrentUser() != null) {
            irAlListado();
            return;
        }

        setContentView(R.layout.activity_login);
        etCorreo = findViewById(R.id.etCorreo);
        etClave = findViewById(R.id.etClave);
        Button btnLogin = findViewById(R.id.btnLogin);
        Button btnRegistro = findViewById(R.id.btnRegistro);

        btnLogin.setOnClickListener(v -> iniciarSesion());
        btnRegistro.setOnClickListener(v -> crearCuentaPrueba());
    }

    private boolean datosValidos(String correo, String clave) {
        if (TextUtils.isEmpty(correo) || !Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            etCorreo.setError("Correo inválido");
            return false;
        }
        if (TextUtils.isEmpty(clave) || clave.length() < 6) {
            etClave.setError("La contraseña debe tener al menos 6 caracteres");
            return false;
        }
        return true;
    }

    private void iniciarSesion() {
        String correo = etCorreo.getText().toString().trim();
        String clave = etClave.getText().toString();
        if (!datosValidos(correo, clave)) return;

        auth.signInWithEmailAndPassword(correo, clave)
                .addOnSuccessListener(r -> irAlListado())
                .addOnFailureListener(e -> Toast.makeText(this,
                        "Acceso fallido: correo o contraseña incorrectos", Toast.LENGTH_LONG).show());
    }

    // Conveniencia para crear una cuenta de prueba desde la app
    private void crearCuentaPrueba() {
        String correo = etCorreo.getText().toString().trim();
        String clave = etClave.getText().toString();
        if (!datosValidos(correo, clave)) return;

        auth.createUserWithEmailAndPassword(correo, clave)
                .addOnSuccessListener(r -> {
                    Toast.makeText(this, "Cuenta de prueba creada", Toast.LENGTH_SHORT).show();
                    irAlListado();
                })
                .addOnFailureListener(e -> Toast.makeText(this,
                        "No se pudo crear la cuenta: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void irAlListado() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
