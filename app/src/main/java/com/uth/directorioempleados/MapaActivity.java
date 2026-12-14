package com.uth.directorioempleados;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class MapaActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mapa;
    private DatabaseReference ref;
    private ValueEventListener listener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mapa);
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
        setTitle("Ubicación de empleados");

        ref = FirebaseDatabase.getInstance().getReference("empleados");
        SupportMapFragment frag = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.mapa);
        if (frag != null) frag.getMapAsync(this);
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mapa = googleMap;
        mapa.getUiSettings().setZoomControlsEnabled(true);

        listener = new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                mapa.clear();
                LatLngBounds.Builder bounds = new LatLngBounds.Builder();
                int n = 0;
                for (DataSnapshot hijo : snapshot.getChildren()) {
                    Empleado e = hijo.getValue(Empleado.class);
                    if (e == null) continue;
                    LatLng pos = new LatLng(e.getLatitud(), e.getLongitud());
                    // El título del marcador identifica al empleado por nombre
                    mapa.addMarker(new MarkerOptions().position(pos).title(e.getNombre()).snippet(e.getCargo()));
                    bounds.include(pos);
                    n++;
                }
                if (n == 0) {
                    Toast.makeText(MapaActivity.this, "No hay empleados para mostrar", Toast.LENGTH_SHORT).show();
                } else if (n == 1) {
                    mapa.moveCamera(CameraUpdateFactory.newLatLngZoom(bounds.build().getCenter(), 12));
                } else {
                    mapa.moveCamera(CameraUpdateFactory.newLatLngBounds(bounds.build(), 120));
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(MapaActivity.this, "Acceso denegado: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        };
        ref.addValueEventListener(listener);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (ref != null && listener != null) ref.removeEventListener(listener);
    }
}
