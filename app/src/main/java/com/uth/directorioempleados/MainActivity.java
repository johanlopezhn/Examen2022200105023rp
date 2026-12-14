package com.uth.directorioempleados;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private final List<Empleado> lista = new ArrayList<>();
    private EmpleadoAdapter adapter;
    private DatabaseReference ref;
    private ValueEventListener listener;
    private TextView tvVacio;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            irALogin();
            return;
        }

        setContentView(R.layout.activity_main);
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        setTitle("Empleados");

        TextView tvUsuario = findViewById(R.id.tvUsuario);
        tvUsuario.setText("Sesión: " + user.getEmail());
        tvVacio = findViewById(R.id.tvVacio);

        RecyclerView rv = findViewById(R.id.rvEmpleados);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new EmpleadoAdapter(lista, new EmpleadoAdapter.Acciones() {
            @Override
            public void onEditar(Empleado e) {
                Intent i = new Intent(MainActivity.this, EmpleadoActivity.class);
                i.putExtra("id", e.getId());
                i.putExtra("nombre", e.getNombre());
                i.putExtra("cargo", e.getCargo());
                i.putExtra("latitud", e.getLatitud());
                i.putExtra("longitud", e.getLongitud());
                startActivity(i);
            }

            @Override
            public void onEliminar(Empleado e) {
                confirmarEliminar(e);
            }
        });
        rv.setAdapter(adapter);

        ref = FirebaseDatabase.getInstance().getReference("empleados");

        Button btnNuevo = findViewById(R.id.btnNuevo);
        Button btnMapa = findViewById(R.id.btnMapa);
        Button btnDemo = findViewById(R.id.btnDemo);
        Button btnSalir = findViewById(R.id.btnSalir);

        btnNuevo.setOnClickListener(v -> startActivity(new Intent(this, EmpleadoActivity.class)));
        btnMapa.setOnClickListener(v -> startActivity(new Intent(this, MapaActivity.class)));
        btnDemo.setOnClickListener(v -> cargarEmpleadosDePrueba());
        btnSalir.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            irALogin();
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (ref == null) return;
        listener = new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                lista.clear();
                for (DataSnapshot hijo : snapshot.getChildren()) {
                    Empleado e = hijo.getValue(Empleado.class);
                    if (e != null) {
                        e.setId(hijo.getKey());
                        lista.add(e);
                    }
                }
                adapter.notifyDataSetChanged();
                tvVacio.setVisibility(lista.isEmpty() ? TextView.VISIBLE : TextView.GONE);
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(MainActivity.this,
                        "Acceso denegado: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        };
        ref.addValueEventListener(listener);
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (ref != null && listener != null) ref.removeEventListener(listener);
    }

    private void confirmarEliminar(Empleado e) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar empleado")
                .setMessage("¿Eliminar a " + e.getNombre() + "?")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Eliminar", (d, w) ->
                        ref.child(e.getId()).removeValue()
                                .addOnSuccessListener(x -> Toast.makeText(this, "Empleado eliminado", Toast.LENGTH_SHORT).show())
                                .addOnFailureListener(ex -> Toast.makeText(this, "Error: " + ex.getMessage(), Toast.LENGTH_LONG).show()))
                .show();
    }

    // Tres empleados ficticios con coordenadas guardadas en Realtime Database
    private void cargarEmpleadosDePrueba() {
        Empleado[] demo = {
                new Empleado("demo1", "Ana Pérez", "Gerente de ventas", 14.0723, -87.1921),
                new Empleado("demo2", "Carlos Mejía", "Técnico de soporte", 15.5000, -88.0333),
                new Empleado("demo3", "Lucía Flores", "Analista de datos", 15.7835, -86.7822)
        };
        for (Empleado e : demo) {
            ref.child(e.getId()).setValue(e)
                    .addOnFailureListener(ex -> Toast.makeText(this, "Error: " + ex.getMessage(), Toast.LENGTH_LONG).show());
        }
        Toast.makeText(this, "Empleados de prueba cargados", Toast.LENGTH_SHORT).show();
    }

    private void irALogin() {
        Intent i = new Intent(this, LoginActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }
}
