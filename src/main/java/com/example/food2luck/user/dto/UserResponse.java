package com.example.food2luck.user.dto;

import com.example.food2luck.user.entity.User;
import com.example.food2luck.owner.entity.OwnerProfile;
import com.example.food2luck.customer.entity.CustomerProfile;
import com.example.food2luck.truck.entity.Truck;

public class UserResponse {

    public Long userId;
    public String role;
    public Object profile;

    // OWNER 전용
    public Truck truck;

    public static UserResponse customer(User user, CustomerProfile profile) {
        UserResponse res = new UserResponse();
        res.userId = user.getUserId();
        res.role = "CUSTOMER";
        res.profile = profile;
        return res;
    }

    public static UserResponse owner(
            User user,
            OwnerProfile profile,
            Truck truck
    ) {
        UserResponse res = new UserResponse();
        res.userId = user.getUserId();
        res.role = "OWNER";
        res.profile = profile;
        res.truck = truck;
        return res;
    }
}

