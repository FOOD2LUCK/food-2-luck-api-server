package com.example.food2luck.menu.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class MenuCreateRequest {

    @JsonProperty("truck_id")
    public Long truckId;

    @JsonProperty("menu_name")
    public String menuName;

    public int price;
    public String description;

    @JsonProperty("menu_image")
    public String menuImage;

    @JsonProperty("stock_quantity")
    public Integer stockQuantity; // 필수로 받을 거면 Integer 추천(널 체크)

    @JsonProperty("is_available")
    public Boolean isAvailable;   // menu의 판매 표시(선택)
}
