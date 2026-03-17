package com.example.f1app.ui.analysis;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.f1app.R;
import com.example.f1app.model.RaceResult;
import java.util.List;

public class RaceResultAdapter extends RecyclerView.Adapter<RaceResultAdapter.ResultViewHolder> {

    private List<RaceResult> results;

    public RaceResultAdapter(List<RaceResult> results) {
        this.results = results;
    }

    @NonNull
    @Override
    public ResultViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_result, parent, false);
        return new ResultViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ResultViewHolder holder, int position) {
        RaceResult result = results.get(position);

        holder.tvPosition.setText(result.getPosition());
        holder.tvDriverName.setText(result.getFirstName() + " " + result.getLastName());
        holder.tvTeam.setText(result.getTeam());
        holder.tvPoints.setText(result.getPoints() + " pts");

        try {
            int color = Color.parseColor(result.getTeamColor());
            holder.tvPosition.setBackgroundColor(color);
        } catch (Exception e) {
            holder.tvPosition.setBackgroundColor(Color.parseColor("#e10600"));
        }
    }

    @Override
    public int getItemCount() {
        return results.size();
    }

    public void updateResults(List<RaceResult> newResults) {
        this.results = newResults;
        notifyDataSetChanged();
    }

    static class ResultViewHolder extends RecyclerView.ViewHolder {
        TextView tvPosition, tvDriverName, tvTeam, tvTime, tvPoints;

        ResultViewHolder(View itemView) {
            super(itemView);
            tvPosition = itemView.findViewById(R.id.tv_position);
            tvDriverName = itemView.findViewById(R.id.tv_driver_name);
            tvTeam = itemView.findViewById(R.id.tv_team);
            tvPoints = itemView.findViewById(R.id.tv_points);
        }
    }
}