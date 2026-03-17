package com.example.f1app.data.local;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.annotation.NonNull;

@Entity(tableName = "races")
public class RaceEntity {

    @PrimaryKey
    public int round;

    @NonNull
    public String raceName;

    @NonNull
    public String circuit;

    @NonNull
    public String country;

    @NonNull
    public String date;

    @NonNull
    public String flag;

    public RaceEntity(int round, String raceName, String circuit,
                      String country, String date, String flag) {
        this.round = round;
        this.raceName = raceName;
        this.circuit = circuit;
        this.country = country;
        this.date = date;
        this.flag = flag;
    }
}