package com.example.kiniki.Adapter;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.kiniki.R;

import java.util.List;

public class GaleriaImagenesAdapter extends RecyclerView.Adapter<GaleriaImagenesAdapter.ImageViewHolder> {
    private final Context context;
    private final List<Uri> listaImagenesUri;
    private final OnImageInteractionListener listener;

    public interface OnImageInteractionListener {
        void onRemoveImage(int position);
        void onSelectMainImage(int position);
    }

    public GaleriaImagenesAdapter(Context context, List<Uri> listaImagenesUri,
                                OnImageInteractionListener listener) {
        this.context = context;
        this.listaImagenesUri = listaImagenesUri;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ImageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_galeria_imagen, parent, false);
        return new ImageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ImageViewHolder holder, int position) {

        Uri imageUri = listaImagenesUri.get(position);

        // Cargar imagen con Glide
        Glide.with(context)
                .load(imageUri)
                .centerCrop()
                .placeholder(R.drawable.item_imagen)
                .into(holder.ivThumbnail);

        // Listener ELIMINAR
        holder.ivRemoveImage.setOnClickListener(v -> {
            if (listener != null) {
                int pos = holder.getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    listener.onRemoveImage(pos);
                }
            }
        });

        // Listener SELECCIONAR IMAGEN PRINCIPAL
        holder.ivThumbnail.setOnClickListener(v -> {
            if (listener != null) {
                int pos = holder.getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    listener.onSelectMainImage(pos);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return listaImagenesUri.size();
    }

    public static class ImageViewHolder extends RecyclerView.ViewHolder {
        ImageView ivThumbnail;
        ImageView ivRemoveImage;

        public ImageViewHolder(@NonNull View itemView) {
            super(itemView);
            ivThumbnail = itemView.findViewById(R.id.item_imagen);
            ivRemoveImage = itemView.findViewById(R.id.cerrar_item);
        }
    }
}
