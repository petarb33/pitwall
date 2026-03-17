package com.example.f1app.model;

import com.google.gson.annotations.SerializedName;

public class Circuit {
    @SerializedName("name")
    private String name;

    @SerializedName("country")
    private String country;

    @SerializedName("lat")
    private double lat;

    @SerializedName("lng")
    private double lng;

    @SerializedName("flag")
    private String flag;

    public String getName() { return name; }
    public String getCountry() { return country; }
    public double getLat() { return lat; }
    public double getLng() { return lng; }
    public String getFlag() { return flag; }
}