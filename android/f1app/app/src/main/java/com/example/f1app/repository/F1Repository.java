package com.example.f1app.repository;

import android.content.Context;

import com.example.f1app.data.local.AppDatabase;
import com.example.f1app.data.local.DriverDao;
import com.example.f1app.data.local.DriverEntity;
import com.example.f1app.data.local.RaceDao;
import com.example.f1app.data.local.RaceEntity;
import com.example.f1app.data.remote.ApiService;
import com.example.f1app.data.remote.RetrofitClient;
import com.example.f1app.model.Driver;
import com.example.f1app.model.Race;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class F1Repository {

    private static F1Repository instance;
    private final RaceDao raceDao;
    private final DriverDao driverDao;
    private final ApiService apiService;
    private final ExecutorService executorService;

    public interface DataCallback<T>{
        void onSuccess(T data);
        void onError(String error);
    }

    private F1Repository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        raceDao = db.raceDao();
        driverDao = db.driverDao();
        apiService = RetrofitClient.getInstance().getApiService();
        executorService = Executors.newSingleThreadExecutor();
    }

    public static synchronized F1Repository getInstance(Context context) {
        if (instance == null) {
            instance = new F1Repository(context);
        }
        return instance;
    }

    public void getDrivers(int year, DataCallback<List<Driver>> callback){
        apiService.getDrivers(year).enqueue(new Callback<List<Driver>>() {
            @Override
            public void onResponse(Call<List<Driver>> call, Response<List<Driver>> response) {
                if(response.isSuccessful() && response.body() != null){
                    List<Driver> drivers = response.body();

                    executorService.execute(() -> {
                        List<DriverEntity> entities = new ArrayList<>();
                        for(Driver driver: drivers){
                            entities.add(new DriverEntity(
                                    driver.getCode(),
                                    driver.getFirstName(),
                                    driver.getLastName(),
                                    driver.getTeam(),
                                    driver.getTeamColor(),
                                    driver.getNumber()
                            ));
                        }
                        driverDao.deleteAll();
                        driverDao.insertAll(entities);
                    });
                    callback.onSuccess(drivers);
                }
            }

            @Override
            public void onFailure(Call<List<Driver>> call, Throwable t) {
                executorService.execute(() -> {
                    List<DriverEntity> entities = driverDao.getAllDrivers();
                    List<Driver> drivers = new ArrayList<>();
                    for(DriverEntity entity: entities){
                        Driver driver = new Driver(
                                entity.code,
                                entity.firstName,
                                entity.lastName,
                                entity.team,
                                entity.teamColor,
                                entity.number
                        );
                        drivers.add(driver);
                    }
                    callback.onSuccess(drivers);
                });
            }
        });
    }
    public void getCalendar(int year, DataCallback<List<Race>> callback) {
        apiService.getCalendar(year).enqueue(new Callback<List<Race>>() {
            @Override
            public void onResponse(Call<List<Race>> call, Response<List<Race>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Race> races = response.body();

                    executorService.execute(() -> {
                        List<RaceEntity> entities = new ArrayList<>();
                        for (Race race : races) {
                            entities.add(new RaceEntity(
                                    race.getRound(),
                                    race.getRaceName(),
                                    race.getCircuit(),
                                    race.getCountry(),
                                    race.getDate(),
                                    race.getFlag()
                            ));
                        }
                        raceDao.deleteAll();
                        raceDao.insertAll(entities);
                    });

                    callback.onSuccess(races);
                }
            }

            @Override
            public void onFailure(Call<List<Race>> call, Throwable t) {
                executorService.execute(() -> {
                    List<RaceEntity> entities = raceDao.getAllRaces();
                    List<Race> races = new ArrayList<>();
                    for (RaceEntity entity : entities) {
                        races.add(new Race(
                                entity.round,
                                entity.raceName,
                                entity.circuit,
                                entity.country,
                                entity.date,
                                entity.flag
                        ));
                    }
                    callback.onSuccess(races);
                });
            }
        });
    }

}
