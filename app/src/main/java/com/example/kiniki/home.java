package com.example.kiniki;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.widget.Toolbar;
import androidx.appcompat.widget.SearchView;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;
import android.util.Log;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

import com.example.kiniki.Adapter.ProductoAdapter;
import com.example.kiniki.Modelos.Producto;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;

import androidx.annotation.NonNull;
import java.util.ArrayList;
import java.util.List;

public class home extends AppCompatActivity {

    private static final String TAG = "HomeActivity";

    private RecyclerView recyclerView;
    private FloatingActionButton fabPublicar;
    private BottomNavigationView bottomNav;
    private Toolbar toolbar;
    private SearchView searchViewProductos;

    private ProductoAdapter productoAdapter;
    private DatabaseReference databaseRef;
    private List<Producto> listaProductosActual;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // ======== TOOLBAR ========
        toolbar = findViewById(R.id.toolbar_home);
        setSupportActionBar(toolbar);

        // ======== VISTAS ========
        recyclerView = findViewById(R.id.rv_productos);
        fabPublicar = findViewById(R.id.fab_publicar);
        searchViewProductos = findViewById(R.id.search_view_productos);
        bottomNav = findViewById(R.id.bottom_navigation_view);

        // ======== FIREBASE ========
        databaseRef = FirebaseDatabase.getInstance().getReference("productos");
        listaProductosActual = new ArrayList<>();

        configurarRecyclerView();
        configurarBuscador();

        // ======== FAB PUBLICAR ========
        fabPublicar.setOnClickListener(v -> {
            Intent intent = new Intent(home.this, publicar.class);
            startActivity(intent);
        });

        // ======== BOTÓN HOME ACTIVO ========
        MenuItem homeItem = bottomNav.getMenu().findItem(R.id.navigation_home);
        if (homeItem != null) homeItem.setChecked(true);

        bottomNav.setLabelVisibilityMode(NavigationBarView.LABEL_VISIBILITY_LABELED);

        // ======== NAVEGACIÓN ========
        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.navigation_chats) {
                startActivity(new Intent(home.this, ChatActivity.class));
                return true;

            } else if (itemId == R.id.navigation_account) {
                startActivity(new Intent(home.this, CuentaActivity.class));
                return true;

            } else if (itemId == R.id.navigation_ads) {
                startActivity(new Intent(home.this, AnunciosActivity.class));
                return true;

            } else if (itemId == R.id.navigation_home) {
                return true;
            }

            return false;
        });

        // ======== CARGA FIREBASE ========
        cargarProductosDesdeFirebase();
    }

    // ================= BUSCADOR =================
    private void configurarBuscador() {
        if (searchViewProductos != null) {
            searchViewProductos.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                @Override
                public boolean onQueryTextSubmit(String query) {
                    return false;
                }

                @Override
                public boolean onQueryTextChange(String newText) {
                    if (productoAdapter != null) {
                        productoAdapter.filtrar(newText);
                    }
                    return true;
                }
            });
        }
    }

    // ================= RECYCLERVIEW =================
    private void configurarRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        // mostrarOpciones = false → no mostrar botones en Home
        productoAdapter = new ProductoAdapter(this, listaProductosActual, false);
        recyclerView.setAdapter(productoAdapter);
    }

    // ================= FIREBASE =================
    private void cargarProductosDesdeFirebase() {
        databaseRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                listaProductosActual.clear();

                for (DataSnapshot productSnapshot : snapshot.getChildren()) {
                    try {
                        Producto producto = productSnapshot.getValue(Producto.class);

                        if (producto != null) {
                            producto.setId(productSnapshot.getKey());
                            listaProductosActual.add(producto);
                        }

                    } catch (Exception e) {
                        Log.e("HOME_ERROR", "Producto corrupto en Firebase", e);
                    }
                }

                if (productoAdapter != null) {
                    productoAdapter.actualizarProductos(listaProductosActual);
                }

                Log.d(TAG, "Productos cargados correctamente: " + listaProductosActual.size());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Error cargando productos: " + error.getMessage());
                Toast.makeText(home.this,
                        "Error al cargar productos",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ================= MENU =================
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.menu_logout) {
            irALogin();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public void irALogin() {
        Intent intent = new Intent(home.this, login.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
