package com.example.f1app.model;

import com.google.gson.annotations.SerializedName;

public class RaceResult {
    @SerializedName("position")
    private String position;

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

    @SerializedName("points")
    private String points;

    @SerializedName("status")
    private String status;

    @SerializedName("time")
    private String time;

    @SerializedName("fastest_lap")
    private String fastestLap;

    public String getPosition() { return position; }
    public String getCode() { return code; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getTeam() { return team; }
    public String getTeamColor() { return teamColor; }
    public String getPoints() { return points; }
    public String getStatus() { return status; }
    public String getTime() { return time; }
    public String getFastestLap() {return fastestLap;}
}