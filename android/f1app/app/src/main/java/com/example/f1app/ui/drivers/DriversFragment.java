package com.example.f1app.ui.drivers;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.f1app.R;
import com.example.f1app.data.remote.ApiService;
import com.example.f1app.data.remote.RetrofitClient;
import com.example.f1app.model.Driver;
import com.example.f1app.repository.F1Repository;

import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DriversFragment extends Fragment {

    private RecyclerView recyclerView;
    private DriverAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_drivers, container, false);

        recyclerView = view.findViewById(R.id.recyclerViewDrivers);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new DriverAdapter(new ArrayList<>());
        recyclerView.setAdapter(adapter);

        loadDrivers();

        return view;
    }

    private void loadDrivers() {
        F1Repository repository = F1Repository.getInstance(requireContext());
        repository.getDrivers(2026, new F1Repository.DataCallback<List<Driver>>() {
            @Override
            public void onSuccess(List<Driver> data) {
                requireActivity().runOnUiThread(() -> {
                    adapter.updateDrivers(data);
                });
            }

            @Override
            public void onError(String error) {
                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "Greska: " + error, Toast.LENGTH_SHORT).show();
                });
            }
        });
    }
}