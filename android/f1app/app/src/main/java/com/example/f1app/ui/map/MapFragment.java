package com.example.f1app.ui.map;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.f1app.R;
import com.example.f1app.data.remote.ApiService;
import com.example.f1app.data.remote.RetrofitClient;
import com.example.f1app.model.Circuit;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MapFragment extends Fragment {

    private MapView mapView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_map, container, false);

        Configuration.getInstance().setUserAgentValue(
                requireActivity().getPackageName());

        mapView = view.findViewById(R.id.map);
        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setMultiTouchControls(true);

        mapView.getController().setZoom(2.5);
        mapView.getController().setCenter(new GeoPoint(20.0, 0.0));

        loadCircuits();

        return view;
    }

    private void loadCircuits() {
        ApiService apiService = RetrofitClient.getInstance().getApiService();
        apiService.getCircuits().enqueue(new Callback<List<Circuit>>() {
            @Override
            public void onResponse(@NonNull Call<List<Circuit>> call,
                                   @NonNull Response<List<Circuit>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    addMarkersToMap(response.body());
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Circuit>> call,
                                  @NonNull Throwable t) {
            }
        });
    }

    private void addMarkersToMap(List<Circuit> circuits) {
        for (Circuit circuit : circuits) {
            Marker marker = new Marker(mapView);
            marker.setPosition(new GeoPoint(circuit.getLat(), circuit.getLng()));
            marker.setTitle(circuit.getFlag() + " " + circuit.getName());
            marker.setSnippet(circuit.getCountry());
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
            mapView.getOverlays().add(marker);
        }
        mapView.invalidate();
    }

    @Override
    public void onResume() {
        super.onResume();
        mapView.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
        mapView.onPause();
    }
}