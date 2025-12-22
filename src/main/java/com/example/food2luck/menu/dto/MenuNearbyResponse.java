package com.example.food2luck.menu.dto;

import java.util.List;

public class MenuNearbyResponse { // /menus/nearby API 전체 응답 포맷

    public Center center;
    public double radius_km;
    public List<TruckMenuGroupResponse> trucks;

    public MenuNearbyResponse() {} // 기본 생성자 정의

    // nearby 결과가 비어 있을 때
    public static MenuNearbyResponse empty(double lat, double lon, double radiusKm) {
        MenuNearbyResponse r = new MenuNearbyResponse();
        r.center = new Center(lat, lon);
        r.radius_km = radiusKm;
        r.trucks = List.of();
        return r;
    }

    // 정상 결과
    public MenuNearbyResponse(Center center,
                              double radiusKm,
                              List<TruckMenuGroupResponse> trucks) {
        this.center = center;
        this.radius_km = radiusKm;
        this.trucks = trucks;
    }

    // ===== inner DTO =====
    public static class Center {
        public double lat;
        public double lon;

        public Center(double lat, double lon) {
            this.lat = lat;
            this.lon = lon;
        }
    }
}
