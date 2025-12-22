package com.example.food2luck.option.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class OptionGroupCreateResponse {

    @JsonProperty("option_group_id")
    public Long optionGroupId;

    public OptionGroupCreateResponse(Long optionGroupId) {
        this.optionGroupId = optionGroupId;
    }
}