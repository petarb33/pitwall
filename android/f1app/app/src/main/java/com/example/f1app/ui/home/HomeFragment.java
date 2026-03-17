package com.example.f1app.ui.home;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.f1app.R;
import com.example.f1app.data.remote.ApiService;
import com.example.f1app.data.remote.RetrofitClient;
import com.example.f1app.model.DriverStanding;
import com.example.f1app.model.Race;

import org.w3c.dom.Text;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment {

    private TextView tvRaceName, tvRaceDate, tvCountdown, tvStandings;
    private CountDownTimer countDownTimer;
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_home, container, false);

        tvRaceName = view.findViewById(R.id.tv_race_name);
        tvRaceDate = view.findViewById(R.id.tv_race_date);
        tvCountdown = view.findViewById(R.id.tv_countdown);
        tvStandings = view.findViewById(R.id.tv_standings);

        loadNextRace();
        loadStandings();

        return view;
    }

    private void loadNextRace(){
        ApiService apiService = RetrofitClient.getInstance().getApiService();
        apiService.getNextRace().enqueue(new Callback<Race>() {
            @Override
            public void onResponse(@NonNull Call<Race> call, @NonNull Response<Race> response) {
                if (response.isSuccessful() && response.body() != null){
                    Race race = response.body();
                    tvRaceName.setText(race.getFlag() + " " + race.getRaceName());
                    tvRaceDate.setText(race.getDate() + " " + race.getCircuit());
                    startCountdown(race.getDate());
                }
            }

            @Override
            public void onFailure(Call<Race> call, Throwable t) {
                tvRaceName.setText("No connection");
            }
        });
    }

    private void loadStandings(){
        ApiService apiService = RetrofitClient.getInstance().getApiService();
        Calendar calendar = Calendar.getInstance();
        int currentYear = calendar.get(Calendar.YEAR);
        apiService.getDriverStandings(currentYear).enqueue(new Callback<List<DriverStanding>>() {
            @Override
            public void onResponse(Call<List<DriverStanding>> call, Response<List<DriverStanding>> response) {
                if(response.isSuccessful() && response.body() != null){
                    List<DriverStanding> standings = response.body();
                    StringBuilder sb = new StringBuilder();

                    for(int i = 0; i < 22; i++){
                        DriverStanding s = standings.get(i);
                        sb.append(String.format("%-3s %-4s %-25s %s pts\n",
                                s.getPosition(),
                                s.getCode(),
                                s.getFirstName() + " " + s.getDriver(),
                                s.getPoints()));
                    }
                    tvStandings.setText(sb.toString());
                }
            }

            @Override
            public void onFailure(Call<List<DriverStanding>> call, Throwable t) {
                tvStandings.setText("No connection");
            }
        });
    }
    private void startCountdown(String date){
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        Date raceDate = null;
        try {
            raceDate = sdf.parse(date);
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
        if(raceDate == null) return;

        long millisUntilRace = raceDate.getTime() - System.currentTimeMillis();

        if(millisUntilRace > 0){
            countDownTimer = new CountDownTimer(millisUntilRace, 1000) {
                @Override
                public void onTick(long millisUntilFinished) {
                    long days = TimeUnit.MILLISECONDS.toDays(millisUntilFinished);
                    long hours = TimeUnit.MILLISECONDS.toHours(millisUntilFinished) % 24;
                    long minutes = TimeUnit.MILLISECONDS.toMinutes(millisUntilFinished) % 60;
                    long seconds = TimeUnit.MILLISECONDS.toSeconds(millisUntilFinished) % 60;

                    tvCountdown.setText(String.format("%d days %02d:%02d:%02d",
                            days, hours, minutes, seconds));
                }

                @Override
                public void onFinish() {
                    tvCountdown.setText("RACE DAY! 🏎️");
                }
            }.start();
        }else{
            tvCountdown.setText("Season has started!");
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }

}
