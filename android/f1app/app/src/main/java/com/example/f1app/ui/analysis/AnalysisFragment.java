package com.example.f1app.ui.analysis;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.f1app.R;
import com.example.f1app.data.remote.ApiService;
import com.example.f1app.data.remote.RetrofitClient;
import com.example.f1app.model.RaceResult;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AnalysisFragment extends Fragment {

    private Spinner spinnerYear, spinnerRound;
    private Button btnLoad;
    private ProgressBar progressBar;
    private RecyclerView recyclerView;
    private RaceResultAdapter adapter;
    private TextView tvConstructorWinner, tvFastestLap, tvTotalDrivers;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_analysis, container, false);

        spinnerYear = view.findViewById(R.id.spinner_year);
        spinnerRound = view.findViewById(R.id.spinner_round);
        btnLoad = view.findViewById(R.id.btn_load);
        progressBar = view.findViewById(R.id.progress_bar);
        recyclerView = view.findViewById(R.id.rv_results);

        tvConstructorWinner = view.findViewById(R.id.tv_winner_constructor);
        tvFastestLap = view.findViewById(R.id.tv_fastest_lap);
        //tvTotalDrivers = view.findViewById(R.id.tv_total_drivers);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new RaceResultAdapter(new ArrayList<>());
        recyclerView.setAdapter(adapter);

        setupSpinners();
        btnLoad.setOnClickListener(v -> loadResults());

        return view;
    }

    private void setupSpinners() {
        // Year spinner
        List<String> years = new ArrayList<>();
        for (int y = 2024; y >= 2018; y--) {
            years.add(String.valueOf(y));
        }
        ArrayAdapter<String> yearAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                years);
        yearAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerYear.setAdapter(yearAdapter);

        // Round spinner
        List<String> rounds = new ArrayList<>();
        for (int r = 1; r <= 24; r++) {
            rounds.add("Round " + r);
        }
        ArrayAdapter<String> roundAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                rounds);
        roundAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRound.setAdapter(roundAdapter);
    }

    private void loadResults() {
        int year = Integer.parseInt(spinnerYear.getSelectedItem().toString());
        int round = spinnerRound.getSelectedItemPosition() + 1;

        progressBar.setVisibility(View.VISIBLE);
        btnLoad.setEnabled(false);
        adapter.updateResults(new ArrayList<>());

        ApiService apiService = RetrofitClient.getInstance().getApiService();
        apiService.getRaceResults(year, round).enqueue(new Callback<List<RaceResult>>() {
            @Override
            public void onResponse(@NonNull Call<List<RaceResult>> call,
                                   @NonNull Response<List<RaceResult>> response) {
                progressBar.setVisibility(View.GONE);
                btnLoad.setEnabled(true);
                if (response.isSuccessful() && response.body() != null) {
                    List<RaceResult> results = response.body();
                    adapter.updateResults(results);

                    if (tvConstructorWinner != null && !results.isEmpty()) {
                        RaceResult winner = results.get(0);
                        tvConstructorWinner.setText("Winning Constructor: " + winner.getTeam());
                        tvFastestLap.setText("Fastest Lap: " + winner.getFastestLap());
                        //tvTotalDrivers.setText("Drivers: " + results.size());
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<RaceResult>> call,
                                  @NonNull Throwable t) {
                progressBar.setVisibility(View.GONE);
                btnLoad.setEnabled(true);
                Toast.makeText(getContext(),
                        "Greška: " + t.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}