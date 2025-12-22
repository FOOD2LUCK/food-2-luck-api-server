package com.example.food2luck.order.dto;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonProperty;

public class OrderCreateRequest {

    @JsonProperty("session_id")
    public Long sessionId;

    @JsonProperty("menu_id")
    public Long menuId;
    
    public Integer quantity;

    public List<OptionSelection> options;

    public static class OptionSelection {

        @JsonProperty("option_group_id")
        public Long optionGroupId;

        @JsonProperty("option_item_id")
        public Long optionItemId;

        
    }
}
