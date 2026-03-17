package com.example.f1app.model;

import com.google.gson.annotations.SerializedName;

public class Driver {
    @SerializedName("code")
    private String code;

    @SerializedName("firstName")
    private String firstName;

    @SerializedName("lastName")
    private String lastName;

    @SerializedName("team")
    private String team;

    @SerializedName("teamColor")
    private String teamColor;

    @SerializedName("number")
    private String number;

    public Driver(String code, String firstName, String lastName, String team, String teamColor, String number) {
        this.code = code;
        this.firstName = firstName;
        this.lastName = lastName;
        this.team = team;
        this.teamColor = teamColor;
        this.number = number;
    }

    public String getCode() { return code; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getTeam() { return team; }
    public String getTeamColor() { return teamColor; }
    public String getNumber() { return number; }
}