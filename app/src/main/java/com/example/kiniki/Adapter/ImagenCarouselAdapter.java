package com.example.kiniki.Adapter;

import android.content.Context;
import android.view.*;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class ImagenCarouselAdapter extends RecyclerView.Adapter<ImagenCarouselAdapter.ViewHolder> {

    private List<String> imagenes;
    private Context context;

    public ImagenCarouselAdapter(Context context, List<String> imagenes) {
        this.context = context;
        this.imagenes = imagenes;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ImageView img = new ImageView(parent.getContext());
        img.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        img.setScaleType(ImageView.ScaleType.CENTER_CROP);
        return new ViewHolder(img);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Glide.with(context).load(imagenes.get(position)).into(holder.imageView);
    }

    @Override
    public int getItemCount() {
        return imagenes.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        ViewHolder(@NonNull ImageView iv) {
            super(iv);
            imageView = iv;
        }
    }
}
