package com.uth.directorioempleados;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.Locale;

public class MapaSelectorActivity extends AppCompatActivity implements OnMapReadyCallback {

    private static final LatLng CENTRO_POR_DEFECTO = new LatLng(14.0723, -87.1921);

    private GoogleMap mapa;
    private Marker marcador;
    private LatLng seleccion;
    private TextView tvCoords;
    private Button btnUsar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mapa_selector);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        tvCoords = findViewById(R.id.tvCoords);
        btnUsar = findViewById(R.id.btnUsar);
        btnUsar.setOnClickListener(v -> devolverSeleccion());

        SupportMapFragment frag = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.mapaSelector);
        if (frag != null) frag.getMapAsync(this);
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mapa = googleMap;
        mapa.getUiSettings().setZoomControlsEnabled(true);

        double latIni = getIntent().getDoubleExtra("latitud", Double.NaN);
        double lngIni = getIntent().getDoubleExtra("longitud", Double.NaN);
        if (!Double.isNaN(latIni) && !Double.isNaN(lngIni)) {
            colocarMarcador(new LatLng(latIni, lngIni), 15f);
        } else {
            mapa.moveCamera(CameraUpdateFactory.newLatLngZoom(CENTRO_POR_DEFECTO, 8f));
        }

        mapa.setOnMapClickListener(pos -> colocarMarcador(pos, 0f));
    }

    private void colocarMarcador(LatLng pos, float zoom) {
        seleccion = pos;
        if (marcador == null) {
            marcador = mapa.addMarker(new MarkerOptions().position(pos).title("Ubicación del empleado"));
        } else {
            marcador.setPosition(pos);
        }
        if (zoom > 0) {
            mapa.animateCamera(CameraUpdateFactory.newLatLngZoom(pos, zoom));
        } else {
            mapa.animateCamera(CameraUpdateFactory.newLatLng(pos));
        }
        tvCoords.setText(String.format(Locale.US, "%.6f, %.6f", pos.latitude, pos.longitude));
        btnUsar.setEnabled(true);
    }

    private void devolverSeleccion() {
        if (seleccion == null) {
            Toast.makeText(this, "Toca el mapa para elegir la ubicación", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent data = new Intent();
        data.putExtra("latitud", seleccion.latitude);
        data.putExtra("longitud", seleccion.longitude);
        setResult(Activity.RESULT_OK, data);
        finish();
    }
}
