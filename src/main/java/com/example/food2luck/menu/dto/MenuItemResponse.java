package com.example.food2luck.menu.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

public class MenuItemResponse { // 메뉴 하나를 API 응답용으로 표현한 객체

    @JsonIgnore
    public Long truckId; // grouping 용도 (JSON 미노출)

    @JsonProperty("menu_id")
    public Long menuId;

    @JsonProperty("menu_name")
    public String menuName;

    public int price;

    @JsonProperty("menu_image")
    public String menuImage;

    @JsonProperty("is_available")
    public boolean isAvailable;

    public MenuItemResponse(Long truckId,
                            Long menuId,
                            String menuName,
                            int price,
                            String menuImage,
                            boolean isAvailable) {
        this.truckId = truckId;
        this.menuId = menuId;
        this.menuName = menuName;
        this.price = price;
        this.menuImage = menuImage;
        this.isAvailable = isAvailable;
    }
}
