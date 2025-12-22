package com.example.food2luck.menu.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class MenuCreateResponse {

    @JsonProperty("menu_id")
    public Long menuId;

    public MenuCreateResponse(Long menuId) {
        this.menuId = menuId;
    }
}
