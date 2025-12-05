package com.example.kiniki;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import com.example.kiniki.Adapter.ProductoAdapter;
import com.example.kiniki.Modelos.Producto;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class AnunciosActivity extends AppCompatActivity {

    private RecyclerView rvMisAnuncios;
    private TextView tvNoAnuncios;
    private ImageButton btnBack;

    private FirebaseAuth mAuth;
    private DatabaseReference productosRef;

    private List<Producto> listaProductos;
    private ProductoAdapter productoAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_anuncios);

        // Vistas
        rvMisAnuncios = findViewById(R.id.rv_mis_productos);
        tvNoAnuncios = findViewById(R.id.tv_no_anuncios);
        btnBack = findViewById(R.id.btnBack);

        // Firebase
        mAuth = FirebaseAuth.getInstance();
        productosRef = FirebaseDatabase.getInstance().getReference("productos");

        // RecyclerView
        listaProductos = new ArrayList<>();
        productoAdapter = new ProductoAdapter(this, listaProductos, true);

        rvMisAnuncios.setLayoutManager(new LinearLayoutManager(this));
        rvMisAnuncios.setHasFixedSize(true);
        rvMisAnuncios.setAdapter(productoAdapter);

        // Botón volver
        btnBack.setOnClickListener(v -> finish());

        // Cargar anuncios
        cargarMisAnuncios();
    }

    private void cargarMisAnuncios() {
        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser == null) {
            Toast.makeText(this, "Debes iniciar sesión", Toast.LENGTH_SHORT).show();
            mostrarMensajeNoAnuncios(true);
            return;
        }

        String userId = currentUser.getUid();
        Query query = productosRef.orderByChild("vendedorId").equalTo(userId);

        query.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                listaProductos.clear();

                if (snapshot.exists()) {
                    for (DataSnapshot snap : snapshot.getChildren()) {
                        Producto producto = snap.getValue(Producto.class);
                        if (producto != null) {
                            producto.setId(snap.getKey());
                            listaProductos.add(producto);
                        }
                    }
                }

                if (listaProductos.isEmpty()) {
                    mostrarMensajeNoAnuncios(true);
                } else {
                    mostrarMensajeNoAnuncios(false);
                }

                productoAdapter.actualizarProductos(listaProductos);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(AnunciosActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                mostrarMensajeNoAnuncios(true);
            }
        });
    }

    private void mostrarMensajeNoAnuncios(boolean mostrar) {
        if (mostrar) {
            tvNoAnuncios.setVisibility(View.VISIBLE);
            rvMisAnuncios.setVisibility(View.GONE);
        } else {
            tvNoAnuncios.setVisibility(View.GONE);
            rvMisAnuncios.setVisibility(View.VISIBLE);
        }
    }
}
