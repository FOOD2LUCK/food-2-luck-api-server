package com.example.food2luck.festival.dto;

import java.util.List;

public class FestivalListResponse {

    public List<FestivalResponse> festivals;
    public int page;
    public int size;
    public long total;

    public FestivalListResponse(List<FestivalResponse> festivals, int page, int size, long total) {
        this.festivals = festivals;
        this.page = page;
        this.size = size;
        this.total = total;
    }
}
