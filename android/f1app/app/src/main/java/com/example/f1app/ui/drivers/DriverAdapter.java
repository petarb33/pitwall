package com.example.f1app.ui.drivers;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.f1app.R;
import com.example.f1app.model.Driver;
import java.util.List;

public class DriverAdapter extends RecyclerView.Adapter<DriverAdapter.DriverViewHolder> {

    private List<Driver> drivers;

    public DriverAdapter(List<Driver> drivers) {
        this.drivers = drivers;
    }

    @NonNull
    @Override
    public DriverViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_driver, parent, false);
        return new DriverViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DriverViewHolder holder, int position) {
        Driver driver = drivers.get(position);
        holder.tvName.setText(driver.getFirstName() + " " + driver.getLastName());
        holder.tvTeam.setText(driver.getTeam());
        holder.tvCode.setText(driver.getCode());
        holder.tvNumber.setText(driver.getNumber());

        // Boja tima
        try {
            int color = Color.parseColor(driver.getTeamColor());
            holder.tvNumber.setBackgroundColor(color);
        } catch (Exception e) {
            holder.tvNumber.setBackgroundColor(Color.parseColor("#e10600"));
        }
    }

    @Override
    public int getItemCount() {
        return drivers.size();
    }

    public void updateDrivers(List<Driver> newDrivers) {
        this.drivers = newDrivers;
        notifyDataSetChanged();
    }

    static class DriverViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvTeam, tvCode, tvNumber;

        DriverViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_driver_name);
            tvTeam = itemView.findViewById(R.id.tv_driver_team);
            tvCode = itemView.findViewById(R.id.tv_driver_code);
            tvNumber = itemView.findViewById(R.id.tv_driver_number);
        }
    }
}