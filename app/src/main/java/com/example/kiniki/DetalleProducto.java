package com.example.kiniki;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.util.Linkify;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.example.kiniki.Adapter.ImagenCarouselAdapter;
import com.example.kiniki.Modelos.Producto;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.database.*;

import java.util.Collections;
import java.util.List;

public class DetalleProducto extends AppCompatActivity {

    private ViewPager2 viewPagerImagenes;
    private TextView tvNombre, tvPrecio, tvDescripcion;
    private TextView tvVendedorNombre, tvVendedorEmail, tvVendedorTelefono;
    private TextView tvMarca, tvCategoria, tvCondicion, tvDireccion;
    private MaterialButton btnContactar, btnChatear;

    private String telefonoVendedor = "";
    private String vendedorId = "";
    private String nombreVendedor = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle_producto);

        // 🔹 Enlaces XML
        viewPagerImagenes = findViewById(R.id.viewPagerImagenes);
        tvNombre = findViewById(R.id.tv_detalle_titulo);
        tvPrecio = findViewById(R.id.tv_detalle_precio);
        tvDescripcion = findViewById(R.id.tv_detalle_descripcion);

        tvVendedorNombre = findViewById(R.id.tv_detalle_vendedor);
        tvVendedorEmail = findViewById(R.id.tv_vendedor_email);
        tvVendedorTelefono = findViewById(R.id.tv_vendedor_telefono);

        tvMarca = findViewById(R.id.tv_detalle_marca);
        tvCategoria = findViewById(R.id.tv_detalle_categoria);
        tvCondicion = findViewById(R.id.tv_detalle_condicion);
        tvDireccion = findViewById(R.id.tv_detalle_direccion);

        btnContactar = findViewById(R.id.fab_contactar);
        btnChatear = findViewById(R.id.btn_chatear);

        btnChatear.setEnabled(false);
        btnChatear.setVisibility(MaterialButton.GONE);

        // 🔹 Obtener ID del producto
        String productoId = getIntent().getStringExtra("productoId");
        if (productoId != null) {
            cargarProducto(productoId);
        } else {
            Toast.makeText(this, "Producto no válido", Toast.LENGTH_SHORT).show();
        }

        // 🔹 Botón de contactar por teléfono
        btnContactar.setOnClickListener(v -> {
            if (!telefonoVendedor.isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + telefonoVendedor));
                startActivity(intent);
            } else {
                Toast.makeText(this, "El vendedor no tiene teléfono", Toast.LENGTH_SHORT).show();
            }
        });

        // 🔹 Botón de chat
        btnChatear.setOnClickListener(v -> {
            if (!vendedorId.isEmpty()) {
                Intent intent = new Intent(DetalleProducto.this, ChatActivity.class);
                intent.putExtra("contactoId", vendedorId);
                intent.putExtra("contactoNombre", nombreVendedor);
                startActivity(intent);
            } else {
                Toast.makeText(this, "Vendedor no disponible para chat", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void cargarProducto(String productoId) {
        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("productos")
                .child(productoId);

        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                Producto producto = snapshot.getValue(Producto.class);

                if (producto != null) {
                    // Datos del vendedor
                    vendedorId = producto.getVendedorId() != null ? producto.getVendedorId() : "";
                    nombreVendedor = producto.getNombreVendedor() != null ? producto.getNombreVendedor() : "";
                    telefonoVendedor = producto.getTelefono() != null ? producto.getTelefono() : "";

                    // Habilitar chat
                    btnChatear.setText(!nombreVendedor.isEmpty() ? "Chatear con " + nombreVendedor : "Chatear");
                    btnChatear.setVisibility(MaterialButton.VISIBLE);
                    btnChatear.setEnabled(true);

                    // Datos del producto
                    tvNombre.setText(producto.getNombre() != null ? producto.getNombre() : "Sin nombre");
                    tvDescripcion.setText(producto.getDescripcion() != null ? producto.getDescripcion() : "Sin descripción");
                    tvPrecio.setText(producto.getPrecio() != null ? "$" + producto.getPrecio() : "Precio no disponible");

                    // 🔹 Configurar ViewPager2 con las imágenes
                    List<String> imagenes = producto.getImagenes();
                    if (imagenes != null && !imagenes.isEmpty()) {
                        ImagenCarouselAdapter adapter = new ImagenCarouselAdapter(DetalleProducto.this, imagenes);
                        viewPagerImagenes.setAdapter(adapter);
                    } else {
                        // Imagen por defecto si no hay
                        List<String> defaultImagen = Collections.singletonList("url_imagen_por_defecto_o_resource");
                        ImagenCarouselAdapter adapter = new ImagenCarouselAdapter(DetalleProducto.this, defaultImagen);
                        viewPagerImagenes.setAdapter(adapter);
                    }

                    // Especificaciones
                    tvMarca.setText("Marca: " + (producto.getMarca() != null ? producto.getMarca() : "No disponible"));
                    tvCategoria.setText("Categoría: " + (producto.getCategoria() != null ? producto.getCategoria() : "No disponible"));
                    tvCondicion.setText("Condición: " + (producto.getCondicion() != null ? producto.getCondicion() : "No disponible"));
                    tvDireccion.setText("Retiro en: " + (producto.getDireccion() != null ? producto.getDireccion() : "No disponible"));

                    // Información del vendedor
                    tvVendedorNombre.setText("Nombre: " + (!nombreVendedor.isEmpty() ? nombreVendedor : "No disponible"));
                    tvVendedorEmail.setText(producto.getEmailVendedor() != null ? "Correo: " + producto.getEmailVendedor() : "Correo: No disponible");
                    Linkify.addLinks(tvVendedorEmail, Linkify.EMAIL_ADDRESSES);

                    tvVendedorTelefono.setText(!telefonoVendedor.isEmpty() ? "Teléfono: " + telefonoVendedor : "Teléfono: No disponible");
                    Linkify.addLinks(tvVendedorTelefono, Linkify.PHONE_NUMBERS);

                } else {
                    Toast.makeText(DetalleProducto.this, "Producto no encontrado", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(DetalleProducto.this, "Error al cargar producto", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
