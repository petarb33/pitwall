package com.example.f1app.ui.calendar;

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
import com.example.f1app.data.CalendarHelper;
import com.example.f1app.data.remote.ApiService;
import com.example.f1app.data.remote.RetrofitClient;
import com.example.f1app.model.Race;
import com.example.f1app.repository.F1Repository;

import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CalendarFragment extends Fragment {

    private RecyclerView recyclerView;
    private RaceAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_calendar, container, false);

        recyclerView = view.findViewById(R.id.recycleViewCalendar);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new RaceAdapter(new ArrayList<>(), race -> {
            CalendarHelper.addRaceToCalendar(requireActivity(), race);
        });
        recyclerView.setAdapter(adapter);

        loadCalendar();

        return view;
    }

    private void loadCalendar() {
        F1Repository repository = F1Repository.getInstance(requireContext());
        repository.getCalendar(2026, new F1Repository.DataCallback<List<Race>>() {
            @Override
            public void onSuccess(List<Race> data) {
                requireActivity().runOnUiThread(() -> {
                    adapter.updateRaces(data);
                });
            }

            @Override
            public void onError(String error) {
                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "Greška: " + error, Toast.LENGTH_SHORT).show();
                });
            }
        });
    }
}