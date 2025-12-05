package com.example.kiniki;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kiniki.Adapter.MensajeAdapter;
import com.example.kiniki.Modelos.Mensaje;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChatActivity extends AppCompatActivity {

    private String CURRENT_USER_ID;
    private String CONTACT_ID;
    private String CONTACT_NOMBRE;
    private String chatId;

    private FirebaseFirestore db;
    private RecyclerView recyclerView;
    private EditText etMensaje;
    private ImageButton btnEnviarMensaje, btnBack;
    private TextView tvNombreChat;

    private MensajeAdapter mensajeAdapter;
    private List<Mensaje> listaMensajes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            finish();
            return;
        }

        CURRENT_USER_ID = FirebaseAuth.getInstance().getUid();
        CONTACT_ID = getIntent().getStringExtra("contactoId");
        CONTACT_NOMBRE = getIntent().getStringExtra("contactoNombre");

        if (CONTACT_ID == null || CONTACT_ID.isEmpty()) {
            Toast.makeText(this, "Error: usuario inválido", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        db = FirebaseFirestore.getInstance();
        chatId = generarChatId(CURRENT_USER_ID, CONTACT_ID);

        recyclerView = findViewById(R.id.recyclerViewChat);
        etMensaje = findViewById(R.id.editTextMensaje);
        btnEnviarMensaje = findViewById(R.id.btnEnviar);
        btnBack = findViewById(R.id.btnBack);
        tvNombreChat = findViewById(R.id.tvContactName);

        listaMensajes = new ArrayList<>();
        mensajeAdapter = new MensajeAdapter(this, listaMensajes, CURRENT_USER_ID);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(mensajeAdapter);

        btnBack.setOnClickListener(v -> finish());
        tvNombreChat.setText((CONTACT_NOMBRE != null && !CONTACT_NOMBRE.isEmpty()) ? CONTACT_NOMBRE : "Vendedor");

        btnEnviarMensaje.setOnClickListener(v -> enviarMensajeFirebase());
        escucharMensajesFirebase();
    }

    private String generarChatId(String u1, String u2) {
        return (u1.compareTo(u2) < 0) ? u1 + "_" + u2 : u2 + "_" + u1;
    }

    private void enviarMensajeFirebase() {
        String texto = etMensaje.getText().toString().trim();
        if (texto.isEmpty()) return;

        String mensajeId = db.collection("chats").document().getId();

        Map<String, Object> mensaje = new HashMap<>();
        mensaje.put("senderId", CURRENT_USER_ID);
        mensaje.put("receiverId", CONTACT_ID);
        mensaje.put("mensaje", texto);
        mensaje.put("timestamp", System.currentTimeMillis());

        db.collection("chats")
                .document(chatId)
                .collection("mensajes")
                .document(mensajeId)
                .set(mensaje)
                .addOnSuccessListener(a -> {
                    etMensaje.setText("");
                    etMensaje.requestFocus();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error al enviar mensaje", Toast.LENGTH_SHORT).show()
                );
    }

    private void escucharMensajesFirebase() {
        db.collection("chats")
                .document(chatId)
                .collection("mensajes")
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null || value == null) return;

                    for (DocumentChange dc : value.getDocumentChanges()) {
                        if (dc.getType() == DocumentChange.Type.ADDED) {
                            Mensaje m = dc.getDocument().toObject(Mensaje.class);
                            listaMensajes.add(m);
                            mensajeAdapter.notifyItemInserted(listaMensajes.size() - 1);
                            recyclerView.scrollToPosition(listaMensajes.size() - 1);
                        }
                    }
                });
    }
}
