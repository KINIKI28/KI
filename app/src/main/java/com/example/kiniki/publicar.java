package com.example.kiniki;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import com.example.kiniki.Adapter.GaleriaImagenesAdapter;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class publicar extends AppCompatActivity implements GaleriaImagenesAdapter.OnImageInteractionListener {

    private static final int MAX_IMAGES = 10;

    // 🔹 Firebase
    private FirebaseAuth mAuth;
    private StorageReference storageRef;
    private DatabaseReference databaseRef;

    // 🔹 Vistas
    private ImageView ivPublicarImagenPlaceholder;
    private RecyclerView rvGaleriaImagenes;
    private TextInputEditText etNombre, etPrecio, etDireccion, etDescripcion, etMarca;
    private TextInputEditText etNombreVendedor, etEmailVendedor, etTelefonoVendedor;
    private Spinner etCategoria, etCondicion;
    private Button btnPublicar;

    // 🔹 Galería
    private GaleriaImagenesAdapter galeriaImagenAdapter;
    private List<Uri> listaImagenesUri;

    // ✅ Selector de imágenes
    private final ActivityResultLauncher<Intent> imagePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {

                if (result.getResultCode() == RESULT_OK && result.getData() != null) {

                    boolean imagesAdded = false;

                    if (result.getData().getClipData() != null) {
                        int count = result.getData().getClipData().getItemCount();

                        for (int i = 0; i < count; i++) {
                            if (listaImagenesUri.size() < MAX_IMAGES) {
                                Uri imageUri = result.getData().getClipData().getItemAt(i).getUri();
                                listaImagenesUri.add(imageUri);
                                imagesAdded = true;
                            }
                        }

                    } else if (result.getData().getData() != null) {
                        if (listaImagenesUri.size() < MAX_IMAGES) {
                            Uri imageUri = result.getData().getData();
                            listaImagenesUri.add(imageUri);
                            imagesAdded = true;
                        }
                    }

                    if (imagesAdded) {
                        galeriaImagenAdapter.notifyDataSetChanged();
                    }

                } else {
                    Toast.makeText(this, "Selección cancelada", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_publicar);

        // 🔹 Enlaces XML
        ivPublicarImagenPlaceholder = findViewById(R.id.iv_publicar_imagen_placeholder);
        rvGaleriaImagenes = findViewById(R.id.rv_galeria_imagenes);

        etNombre = findViewById(R.id.et_publicar_nombre);
        etPrecio = findViewById(R.id.et_publicar_precio);
        etDireccion = findViewById(R.id.et_publicar_direccion);
        etDescripcion = findViewById(R.id.et_publicar_descripcion);
        etMarca = findViewById(R.id.et_publicar_marca);

        etNombreVendedor = findViewById(R.id.et_nombre_vendedor);
        etEmailVendedor = findViewById(R.id.et_email_vendedor);
        etTelefonoVendedor = findViewById(R.id.et_telefono_vendedor);

        etCategoria = findViewById(R.id.spinner_categoria);
        etCondicion = findViewById(R.id.spinner_condicion);

        btnPublicar = findViewById(R.id.btn_publicar_producto);

        // 🔹 Firebase
        storageRef = FirebaseStorage.getInstance().getReference().child("productos_imagenes");
        databaseRef = FirebaseDatabase.getInstance().getReference("productos");
        mAuth = FirebaseAuth.getInstance();

        // 🔹 Galería
        listaImagenesUri = new ArrayList<>();
        galeriaImagenAdapter = new GaleriaImagenesAdapter(this, listaImagenesUri, this);
        rvGaleriaImagenes.setLayoutManager(new GridLayoutManager(this, 4));
        rvGaleriaImagenes.setAdapter(galeriaImagenAdapter);

        // ✅ SPINNERS
        ArrayAdapter<String> adaptadorCategoria = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                Constantes.categorias
        );
        adaptadorCategoria.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        etCategoria.setAdapter(adaptadorCategoria);

        ArrayAdapter<String> adaptadorCondicion = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                Constantes.condiciones
        );
        adaptadorCondicion.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        etCondicion.setAdapter(adaptadorCondicion);

        // ✅ Eventos
        ivPublicarImagenPlaceholder.setOnClickListener(v -> abrirGaleria());

        btnPublicar.setOnClickListener(v -> {
            if (validarCampos()) {
                FirebaseUser user = mAuth.getCurrentUser();
                if (user != null) {
                    publicarProducto(user.getUid());
                } else {
                    Toast.makeText(this, "Debes iniciar sesión", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void abrirGaleria() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        imagePickerLauncher.launch(intent);
    }

    @Override
    public void onRemoveImage(int position) {
        listaImagenesUri.remove(position);
        galeriaImagenAdapter.notifyDataSetChanged();
    }

    @Override
    public void onSelectMainImage(int position) {}

    private boolean validarCampos() {

        if (listaImagenesUri.isEmpty()) {
            Toast.makeText(this, "Selecciona al menos una imagen", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (TextUtils.isEmpty(etNombre.getText())) return false;
        if (TextUtils.isEmpty(etPrecio.getText())) return false;
        if (TextUtils.isEmpty(etDireccion.getText())) return false;
        if (TextUtils.isEmpty(etDescripcion.getText())) return false;

        if (TextUtils.isEmpty(etNombreVendedor.getText())) return false;
        if (TextUtils.isEmpty(etEmailVendedor.getText())) return false;
        if (TextUtils.isEmpty(etTelefonoVendedor.getText())) return false;

        return true;
    }

    private void publicarProducto(String userId) {

        btnPublicar.setEnabled(false);

        List<String> imageUrls = new ArrayList<>();
        AtomicInteger uploaded = new AtomicInteger(0);

        for (Uri uri : listaImagenesUri) {

            StorageReference ref = storageRef.child(System.currentTimeMillis() + ".jpg");

            ref.putFile(uri).addOnSuccessListener(taskSnapshot ->
                    ref.getDownloadUrl().addOnSuccessListener(downloadUri -> {

                        imageUrls.add(downloadUri.toString());

                        if (uploaded.incrementAndGet() == listaImagenesUri.size()) {
                            guardarProductoConDatosUsuario(imageUrls, userId);
                        }

                    })
            ).addOnFailureListener(e -> {
                Toast.makeText(this, "Error subiendo imagen", Toast.LENGTH_SHORT).show();
                btnPublicar.setEnabled(true);
            });
        }
    }

    private void guardarProductoConDatosUsuario(List<String> imageUrls, String userId) {

        Map<String, Object> producto = new HashMap<>();

        producto.put("nombre", etNombre.getText().toString());
        producto.put("precio", etPrecio.getText().toString());
        producto.put("direccion", etDireccion.getText().toString());
        producto.put("descripcion", etDescripcion.getText().toString());
        producto.put("categoria", etCategoria.getSelectedItem().toString());
        producto.put("condicion", etCondicion.getSelectedItem().toString());
        producto.put("marca", etMarca.getText().toString());
        producto.put("imagenes", imageUrls);

        producto.put("vendedorId", userId);
        producto.put("nombreVendedor", etNombreVendedor.getText().toString());
        producto.put("emailVendedor", etEmailVendedor.getText().toString());
        producto.put("telefono", etTelefonoVendedor.getText().toString());

        databaseRef.push().setValue(producto)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Producto publicado correctamente", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error al guardar producto", Toast.LENGTH_SHORT).show();
                    btnPublicar.setEnabled(true);
                });
    }
}
