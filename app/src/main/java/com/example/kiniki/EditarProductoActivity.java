package com.example.kiniki;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.example.kiniki.Modelos.Producto;
import com.google.firebase.database.*;

public class EditarProductoActivity extends AppCompatActivity {

    private EditText etNombre, etPrecio, etDescripcion;
    private Button btnGuardar;
    private String productoId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editar_producto);

        etNombre = findViewById(R.id.et_nombre);
        etPrecio = findViewById(R.id.et_precio);
        etDescripcion = findViewById(R.id.et_descripcion);
        btnGuardar = findViewById(R.id.btn_guardar);

        // ✅ RECIBE ID CORRECTAMENTE
        productoId = getIntent().getStringExtra("productoId");

        if (productoId == null || productoId.isEmpty()) {
            Toast.makeText(this, "ID del producto inválido", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // ✅ CARGAR PRODUCTO
        FirebaseDatabase.getInstance().getReference("productos")
                .child(productoId)
                .addListenerForSingleValueEvent(new ValueEventListener() {

                    @Override
                    public void onDataChange(DataSnapshot snapshot) {

                        if (!snapshot.exists()) {
                            Toast.makeText(EditarProductoActivity.this,
                                    "Producto no encontrado",
                                    Toast.LENGTH_SHORT).show();
                            finish();
                            return;
                        }

                        Producto p = snapshot.getValue(Producto.class);

                        if (p == null) {
                            Toast.makeText(EditarProductoActivity.this,
                                    "Error al cargar producto",
                                    Toast.LENGTH_SHORT).show();
                            finish();
                            return;
                        }

                        etNombre.setText(p.getNombre() != null ? p.getNombre() : "");
                        etDescripcion.setText(p.getDescripcion() != null ? p.getDescripcion() : "");
                        etPrecio.setText(p.getPrecio() != null ? p.getPrecio() : "0");
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {
                        Toast.makeText(EditarProductoActivity.this,
                                "Error de Firebase",
                                Toast.LENGTH_SHORT).show();
                    }
                });

        // ✅ GUARDAR CAMBIOS SIN CRASH
        btnGuardar.setOnClickListener(v -> {

            String nombre = etNombre.getText().toString().trim();
            String descripcion = etDescripcion.getText().toString().trim();
            String precio = etPrecio.getText().toString().trim();

            if (nombre.isEmpty() || descripcion.isEmpty() || precio.isEmpty()) {
                Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }

            DatabaseReference ref = FirebaseDatabase.getInstance()
                    .getReference("productos")
                    .child(productoId);

            ref.child("nombre").setValue(nombre);
            ref.child("descripcion").setValue(descripcion);
            ref.child("precio").setValue(precio);

            Toast.makeText(this, "Producto actualizado correctamente", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
