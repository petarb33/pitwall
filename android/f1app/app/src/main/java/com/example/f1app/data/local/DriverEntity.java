package com.example.f1app.data.local;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.annotation.NonNull;

@Entity(tableName = "drivers")
public class DriverEntity {

    @PrimaryKey
    @NonNull
    public String code;

    @NonNull
    public String firstName;

    @NonNull
    public String lastName;

    @NonNull
    public String team;

    @NonNull
    public String teamColor;

    @NonNull
    public String number;

    public DriverEntity(@NonNull String code, String firstName, String lastName,
                        String team, String teamColor, String number) {
        this.code = code;
        this.firstName = firstName;
        this.lastName = lastName;
        this.team = team;
        this.teamColor = teamColor;
        this.number = number;
    }
}