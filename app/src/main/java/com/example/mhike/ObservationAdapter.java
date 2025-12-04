package com.example.mhike;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mhike.model.Observation;

import java.util.List;

public class ObservationAdapter extends RecyclerView.Adapter<ObservationAdapter.ObsViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(Observation o);
        void onItemLongClick(Observation o);
    }

    private List<Observation> data;
    private OnItemClickListener listener;

    public ObservationAdapter(List<Observation> data, OnItemClickListener listener) {
        this.data = data;
        this.listener = listener;
    }

    public void setData(List<Observation> data) {
        this.data = data;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ObsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_observation, parent, false);
        return new ObsViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ObsViewHolder holder, int position) {
        Observation o = data.get(position);
        holder.bind(o, listener);
    }

    @Override
    public int getItemCount() {
        return data == null ? 0 : data.size();
    }

    static class ObsViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvTime, tvComment;

        public ObsViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvObsTitle);
            tvTime = itemView.findViewById(R.id.tvObsTime);
            tvComment = itemView.findViewById(R.id.tvObsComment);
        }

        void bind(Observation o, OnItemClickListener listener) {
            tvTitle.setText(o.getObservationText());
            tvTime.setText(o.getTime());
            tvComment.setText(o.getComments());

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onItemClick(o);
            });

            itemView.setOnLongClickListener(v -> {
                if (listener != null) listener.onItemLongClick(o);
                return true;
            });
        }
    }
}
