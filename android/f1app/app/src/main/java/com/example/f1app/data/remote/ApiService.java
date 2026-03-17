package com.example.f1app.data.remote;

import com.example.f1app.model.Circuit;
import com.example.f1app.model.Driver;
import com.example.f1app.model.DriverStanding;
import com.example.f1app.model.Race;
import com.example.f1app.model.RaceResult;
//import com.example.f1app.model.Race;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;

public interface ApiService {

    @GET("calendar/{year}")
    Call<List<Race>> getCalendar(@Path("year") int year);

    @GET("standings/drivers/{year}")
    Call<List<DriverStanding>> getDriverStandings(@Path("year") int year);

    @GET("drivers/{year}")
    Call<List<Driver>> getDrivers(@Path("year") int year);

    @GET("circuits")
    Call<List<Circuit>> getCircuits();

    @GET("race/{year}/{round}/results")
    Call<List<RaceResult>> getRaceResults(@Path("year") int year, @Path("round") int round);

    @GET("next_race")
    Call<Race> getNextRace();

}