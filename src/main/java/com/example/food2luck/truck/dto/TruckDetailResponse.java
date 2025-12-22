package com.example.food2luck.truck.dto;

import java.util.List;

import com.example.food2luck.menu.dto.MenuItemResponse;
import com.example.food2luck.truck.entity.Truck;

public class TruckDetailResponse {

    public TruckInfo truck;
    public List<MenuItemResponse> menus;

    public TruckDetailResponse(TruckInfo truck, List<MenuItemResponse> menus) {
        this.truck = truck;
        this.menus = menus;
    }

    public static class TruckInfo {
        public Long truck_id;
        public String truck_name;
        public String description;
        public String truck_main_image;
        public String category;

        public TruckInfo(Truck truck) {
            this.truck_id = truck.getTruckId();
            this.truck_name = truck.getTruckName();
            this.description = truck.getDescription();
            this.truck_main_image = truck.getTruckMainImage();
            this.category = truck.getCategory();
        }
    }
}
