package com.example.food2luck.truck.dto;

public class TruckPatchRequest {

    private String truckName;
    private String description;
    private String truckMainImage;

    public TruckPatchRequest() { }

    public String getTruckName() { return truckName; }
    public String getDescription() { return description; }
    public String getTruckMainImage() { return truckMainImage; }

    public void setTruckName(String truckName) { this.truckName = truckName; }
    public void setDescription(String description) { this.description = description; }
    public void setTruckMainImage(String truckMainImage) { this.truckMainImage = truckMainImage; }
}
