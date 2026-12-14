package com.uth.directorioempleados;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Locale;

public class EmpleadoActivity extends AppCompatActivity {

    private EditText etNombre, etCargo, etLatitud, etLongitud;
    private DatabaseReference ref;
    private String idEditando;
    private ActivityResultLauncher<Intent> selectorLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        selectorLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        double lat = result.getData().getDoubleExtra("latitud", 0);
                        double lng = result.getData().getDoubleExtra("longitud", 0);
                        etLatitud.setText(String.format(Locale.US, "%s", lat));
                        etLongitud.setText(String.format(Locale.US, "%s", lng));
                    }
                });

        setContentView(R.layout.activity_empleado);
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        etNombre = findViewById(R.id.etNombre);
        etCargo = findViewById(R.id.etCargo);
        etLatitud = findViewById(R.id.etLatitud);
        etLongitud = findViewById(R.id.etLongitud);
        Button btnGuardar = findViewById(R.id.btnGuardar);
        Button btnSeleccionarMapa = findViewById(R.id.btnSeleccionarMapa);

        ref = FirebaseDatabase.getInstance().getReference("empleados");

        idEditando = getIntent().getStringExtra("id");
        if (idEditando != null) {
            setTitle("Editar empleado");
            etNombre.setText(getIntent().getStringExtra("nombre"));
            etCargo.setText(getIntent().getStringExtra("cargo"));
            etLatitud.setText(String.format(Locale.US, "%s", getIntent().getDoubleExtra("latitud", 0)));
            etLongitud.setText(String.format(Locale.US, "%s", getIntent().getDoubleExtra("longitud", 0)));
        } else {
            setTitle("Nuevo empleado");
        }

        btnGuardar.setOnClickListener(v -> guardar());
        btnSeleccionarMapa.setOnClickListener(v -> abrirSelectorUbicacion());
    }

    private void abrirSelectorUbicacion() {
        Intent i = new Intent(this, MapaSelectorActivity.class);
        try {
            String sLat = etLatitud.getText().toString().trim();
            String sLng = etLongitud.getText().toString().trim();
            if (!sLat.isEmpty() && !sLng.isEmpty()) {
                double lat = Double.parseDouble(sLat);
                double lng = Double.parseDouble(sLng);
                if (lat >= -90 && lat <= 90 && lng >= -180 && lng <= 180) {
                    i.putExtra("latitud", lat);
                    i.putExtra("longitud", lng);
                }
            }
        } catch (NumberFormatException ignored) {
        }
        selectorLauncher.launch(i);
    }

    private void guardar() {
        String nombre = etNombre.getText().toString().trim();
        String cargo = etCargo.getText().toString().trim();
        String sLat = etLatitud.getText().toString().trim();
        String sLng = etLongitud.getText().toString().trim();

        // ---- Validación antes de guardar ----
        if (nombre.length() < 2 || nombre.length() > 60) {
            etNombre.setError("El nombre debe tener entre 2 y 60 caracteres");
            Toast.makeText(this, "Datos inválidos: revise el nombre", Toast.LENGTH_LONG).show();
            return;
        }
        if (cargo.length() < 2 || cargo.length() > 60) {
            etCargo.setError("El cargo debe tener entre 2 y 60 caracteres");
            Toast.makeText(this, "Datos inválidos: revise el cargo", Toast.LENGTH_LONG).show();
            return;
        }
        double lat, lng;
        try {
            lat = Double.parseDouble(sLat);
            if (lat < -90 || lat > 90) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            etLatitud.setError("Latitud inválida (-90 a 90)");
            Toast.makeText(this, "Datos inválidos: revise la latitud", Toast.LENGTH_LONG).show();
            return;
        }
        try {
            lng = Double.parseDouble(sLng);
            if (lng < -180 || lng > 180) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            etLongitud.setError("Longitud inválida (-180 a 180)");
            Toast.makeText(this, "Datos inválidos: revise la longitud", Toast.LENGTH_LONG).show();
            return;
        }

        String id = idEditando != null ? idEditando : ref.push().getKey();
        if (id == null) {
            Toast.makeText(this, "No se pudo generar el identificador", Toast.LENGTH_LONG).show();
            return;
        }

        Empleado e = new Empleado(id, nombre, cargo, lat, lng);
        ref.child(id).setValue(e)
                .addOnSuccessListener(x -> {
                    Toast.makeText(this, idEditando != null ? "Empleado actualizado" : "Empleado creado",
                            Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(ex -> Toast.makeText(this,
                        "No se pudo guardar: " + ex.getMessage(), Toast.LENGTH_LONG).show());
    }
}
