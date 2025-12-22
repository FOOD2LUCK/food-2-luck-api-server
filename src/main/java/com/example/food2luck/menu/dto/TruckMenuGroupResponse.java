package com.example.food2luck.menu.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class TruckMenuGroupResponse { // 트럭 하나 + 그 트럭의 메뉴 목록

    @JsonProperty("truck_id")
    public Long truckId;

    @JsonProperty("truck_name")
    public String truckName;

    @JsonProperty("distance_km")
    public double distanceKm;

    public List<MenuItemResponse> menus;

    public TruckMenuGroupResponse(Long truckId,
                                  String truckName,
                                  double distanceKm,
                                  List<MenuItemResponse> menus) {
        this.truckId = truckId;
        this.truckName = truckName;
        this.distanceKm = distanceKm;
        this.menus = menus;
    }
}
