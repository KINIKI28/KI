package com.example.kiniki.Adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.kiniki.DetalleProducto;
import com.example.kiniki.EditarProductoActivity;
import com.example.kiniki.R;
import com.example.kiniki.Modelos.Producto;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.List;

public class ProductoAdapter extends RecyclerView.Adapter<ProductoAdapter.ProductoViewHolder> {

    private final Context context;
    private final List<Producto> listaProductos;
    private final List<Producto> listaOriginal;
    private final boolean mostrarOpciones;

    public ProductoAdapter(Context context, List<Producto> lista, boolean mostrarOpciones) {
        this.context = context;
        this.listaProductos = new ArrayList<>(lista);
        this.listaOriginal = new ArrayList<>(lista);
        this.mostrarOpciones = mostrarOpciones;
    }

    @NonNull
    @Override
    public ProductoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_producto, parent, false);
        return new ProductoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductoViewHolder holder, int position) {
        Producto producto = listaProductos.get(position);

        holder.tvNombre.setText(producto.getNombre());
        holder.tvPrecio.setText("$" + producto.getPrecio());

        if (producto.getImagenes() != null && !producto.getImagenes().isEmpty()) {
            Glide.with(context)
                    .load(producto.getImagenes().get(0))
                    .placeholder(R.drawable.agregar_img)
                    .error(R.drawable.agregar_img)
                    .into(holder.ivImagenProducto);
        } else {
            holder.ivImagenProducto.setImageResource(R.drawable.agregar_img);
        }

        holder.btnEditar.setVisibility(mostrarOpciones ? View.VISIBLE : View.GONE);
        holder.btnEliminar.setVisibility(mostrarOpciones ? View.VISIBLE : View.GONE);

        // Abrir detalle
        holder.itemView.setOnClickListener(v -> {
            if (producto.getId() != null) {
                Intent intent = new Intent(context, DetalleProducto.class);
                intent.putExtra("productoId", producto.getId());
                context.startActivity(intent);
            }
        });

        // Editar
        holder.btnEditar.setOnClickListener(v -> {
            if (producto.getId() != null) {
                Intent intent = new Intent(context, EditarProductoActivity.class);
                intent.putExtra("productoId", producto.getId());
                context.startActivity(intent);
            }
        });

        // Eliminar
        holder.btnEliminar.setOnClickListener(v -> {
            if (producto.getId() != null) {
                FirebaseDatabase.getInstance()
                        .getReference("productos")
                        .child(producto.getId())
                        .removeValue()
                        .addOnSuccessListener(aVoid -> {
                            int pos = holder.getAdapterPosition();
                            if (pos != RecyclerView.NO_POSITION) {
                                listaProductos.remove(pos);
                                listaOriginal.remove(producto);
                                notifyItemRemoved(pos);
                                Toast.makeText(context, "Producto eliminado", Toast.LENGTH_SHORT).show();
                            }
                        });
            }
        });
    }

    @Override
    public int getItemCount() {
        return listaProductos.size();
    }

    public void filtrar(String texto) {
        listaProductos.clear();
        if (texto.isEmpty()) {
            listaProductos.addAll(listaOriginal);
        } else {
            texto = texto.toLowerCase();
            for (Producto producto : listaOriginal) {
                if (producto.getNombre().toLowerCase().contains(texto)) {
                    listaProductos.add(producto);
                }
            }
        }
        notifyDataSetChanged();
    }

    public void actualizarProductos(List<Producto> nuevaLista) {
        listaProductos.clear();
        listaProductos.addAll(nuevaLista);
        listaOriginal.clear();
        listaOriginal.addAll(nuevaLista);
        notifyDataSetChanged();
    }

    public static class ProductoViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImagenProducto;
        TextView tvNombre, tvPrecio;
        Button btnEditar, btnEliminar;

        public ProductoViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImagenProducto = itemView.findViewById(R.id.iv_producto_imagen);
            tvNombre = itemView.findViewById(R.id.tv_producto_titulo);
            tvPrecio = itemView.findViewById(R.id.tv_producto_precio);
            btnEditar = itemView.findViewById(R.id.btn_editar);
            btnEliminar = itemView.findViewById(R.id.btn_eliminar);
        }
    }
}
