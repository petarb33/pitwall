package com.example.f1app.ui.calendar;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.f1app.R;
import com.example.f1app.model.Race;

import java.util.List;

public class RaceAdapter extends RecyclerView.Adapter<RaceAdapter.RaceViewHolder> {

    private List<Race> races;
    private OnRaceClickListener listener;

    public interface OnRaceClickListener {
        void onAddToCalendar(Race race);
    }

    public RaceAdapter(List<Race> races, OnRaceClickListener listener){

        this.races = races;
        this.listener = listener;
    }

    @NonNull
    @Override
    public RaceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_race, parent, false);
        return new RaceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RaceViewHolder holder, int position) {
        Race race = races.get(position);
        holder.tvRound.setText(String.valueOf(race.getRound()));
        holder.tvRaceName.setText(race.getRaceName());
        holder.tvCircuit.setText(race.getCircuit() + " • " + race.getCountry());
        holder.tvDate.setText(race.getDate());
        holder.tvFlag.setText(race.getFlag());

        holder.btnAddCalendar.setOnClickListener(v -> listener.onAddToCalendar(race));
    }

    @Override
    public int getItemCount() {
        return races.size();
    }

    public void updateRaces(List<Race> newRaces) {
        this.races = newRaces;
        notifyDataSetChanged();
    }

    static class RaceViewHolder extends RecyclerView.ViewHolder {
        TextView tvRound, tvRaceName, tvCircuit, tvDate, tvFlag;
        ImageButton btnAddCalendar;

        RaceViewHolder(View itemView) {
            super(itemView);
            tvRound = itemView.findViewById(R.id.tv_round);
            tvRaceName = itemView.findViewById(R.id.tv_race_name);
            tvCircuit = itemView.findViewById(R.id.tv_circuit);
            tvDate = itemView.findViewById(R.id.tv_date);
            tvFlag = itemView.findViewById(R.id.tv_flag);
            btnAddCalendar = itemView.findViewById(R.id.btn_add_calendar);
        }
    }
}
