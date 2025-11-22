package com.example.usoapis.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.usoapis.R;
import com.example.usoapis.model.DogBreed;
import java.util.List;

public class DogBreedAdapter extends RecyclerView.Adapter<DogBreedAdapter.ViewHolder> {
    private List<DogBreed> breeds;
    private Context context;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onEditClick(DogBreed breed, int position);
        void onDeleteClick(DogBreed breed, int position);
    }

    public DogBreedAdapter(List<DogBreed> breeds, Context context, OnItemClickListener listener) {
        this.breeds = breeds;
        this.context = context;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_dog_breed, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DogBreed breed = breeds.get(position);
        holder.breedName.setText(breed.getBreedName());

        holder.editBtn.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditClick(breed, position);
            }
        });

        holder.deleteBtn.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteClick(breed, position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return breeds.size();
    }

    public void updateList(List<DogBreed> newBreeds) {
        this.breeds = newBreeds;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView breedName;
        Button editBtn, deleteBtn;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            breedName = itemView.findViewById(R.id.breedName);
            editBtn = itemView.findViewById(R.id.editBtn);
            deleteBtn = itemView.findViewById(R.id.deleteBtn);
        }
    }
}