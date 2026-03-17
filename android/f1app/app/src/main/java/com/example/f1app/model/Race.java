package com.example.f1app.model;

import com.google.gson.annotations.SerializedName;

public class Race {
    @SerializedName("round")
    private int round;

    @SerializedName("raceName")
    private String raceName;

    @SerializedName("circuit")
    private String circuit;

    @SerializedName("country")
    private String country;

    @SerializedName("date")
    private String date;

    @SerializedName("flag")
    private String flag;

    public Race(int round, String raceName, String circuit, String country, String date, String flag) {
        this.round = round;
        this.raceName = raceName;
        this.circuit = circuit;
        this.country = country;
        this.date = date;
        this.flag = flag;
    }

    public int getRound() { return round; }
    public String getRaceName() { return raceName; }
    public String getCircuit() { return circuit; }
    public String getCountry() { return country; }
    public String getDate() { return date; }
    public String getFlag() { return flag; }
}