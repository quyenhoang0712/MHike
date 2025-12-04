package com.example.mhike;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mhike.model.Hike;

import java.util.ArrayList;
import java.util.List;

public class HikeAdapter extends RecyclerView.Adapter<HikeAdapter.HikeViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(Hike hike);
        void onItemLongClick(Hike hike);
    }

    private List<Hike> hikes;
    private List<Hike> fullList;

    private OnItemClickListener listener;

    public HikeAdapter(List<Hike> hikes, OnItemClickListener listener) {
        this.listener = listener;
        // tạo copy để tránh bị sửa từ bên ngoài
        this.hikes = new ArrayList<>(hikes);
        this.fullList = new ArrayList<>(hikes);
    }

    public void setHikes(List<Hike> newHikes) {
        this.hikes.clear();
        this.hikes.addAll(newHikes);

        this.fullList.clear();
        this.fullList.addAll(newHikes);

        notifyDataSetChanged();
    }

    public void filter(String text) {
        hikes.clear();

        if (text == null || text.trim().isEmpty()) {
            hikes.addAll(fullList);
        } else {
            String search = text.toLowerCase().trim();
            for (Hike h : fullList) {
                String name = h.getName() != null ? h.getName().toLowerCase() : "";
                if (name.contains(search)) {
                    hikes.add(h);
                }
            }
        }

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public HikeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_hike, parent, false);
        return new HikeViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull HikeViewHolder holder, int position) {
        Hike h = hikes.get(position);
        holder.bind(h, listener);
    }

    @Override
    public int getItemCount() {
        return hikes == null ? 0 : hikes.size();
    }

    static class HikeViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvLocation, tvInfo;

        public HikeViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            tvInfo = itemView.findViewById(R.id.tvInfo);
        }

        void bind(Hike h, OnItemClickListener listener) {
            tvName.setText(h.getName());
            tvLocation.setText(h.getLocation());
            String info = "Date: " + h.getDate()
                    + " | Length: " + h.getLength()
                    + " km | " + h.getDifficulty();
            tvInfo.setText(info);

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onItemClick(h);
            });

            itemView.setOnLongClickListener(v -> {
                if (listener != null) listener.onItemLongClick(h);
                return true;
            });
        }
    }
}
