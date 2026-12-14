package com.uth.directorioempleados;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class EmpleadoAdapter extends RecyclerView.Adapter<EmpleadoAdapter.VH> {

    public interface Acciones {
        void onEditar(Empleado e);
        void onEliminar(Empleado e);
    }

    private final List<Empleado> datos;
    private final Acciones acciones;

    public EmpleadoAdapter(List<Empleado> datos, Acciones acciones) {
        this.datos = datos;
        this.acciones = acciones;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_empleado, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Empleado e = datos.get(position);
        String nombre = e.getNombre() == null ? "" : e.getNombre().trim();
        h.tvInicial.setText(nombre.isEmpty() ? "?" : nombre.substring(0, 1).toUpperCase());
        h.tvNombre.setText(e.getNombre());
        h.tvCargo.setText(e.getCargo());
        h.tvCoords.setText(String.format(Locale.US, "Lat: %.5f  |  Lng: %.5f", e.getLatitud(), e.getLongitud()));
        h.btnEditar.setOnClickListener(v -> acciones.onEditar(e));
        h.btnEliminar.setOnClickListener(v -> acciones.onEliminar(e));
    }

    @Override
    public int getItemCount() {
        return datos.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvInicial, tvNombre, tvCargo, tvCoords;
        Button btnEditar, btnEliminar;

        VH(@NonNull View itemView) {
            super(itemView);
            tvInicial = itemView.findViewById(R.id.tvInicial);
            tvNombre = itemView.findViewById(R.id.tvNombre);
            tvCargo = itemView.findViewById(R.id.tvCargo);
            tvCoords = itemView.findViewById(R.id.tvCoords);
            btnEditar = itemView.findViewById(R.id.btnEditar);
            btnEliminar = itemView.findViewById(R.id.btnEliminar);
        }
    }
}
