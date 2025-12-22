package com.example.food2luck.option.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class OptionGroupCreateRequest {

    public String title;

    @JsonProperty("is_required")
    public Boolean isRequired;
}
