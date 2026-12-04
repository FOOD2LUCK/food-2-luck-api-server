package com.example.food2luck.user.dto;

import com.example.food2luck.customer.entity.CustomerProfile;
import com.example.food2luck.owner.entity.OwnerProfile;
import com.example.food2luck.truck.entity.Truck;
import com.example.food2luck.user.entity.User;

public class UserResponse {

    public Long userId;
    public String role;
    /** True until the member finishes the owner or customer sign-up form. */
    public boolean needsSignup;
    /** Nickname for customers, owner name for owners. */
    public String displayName;
    public Object profile;
    // OWNER only
    public Long truckId;
    public String truckName;

    public static UserResponse customer(User user, CustomerProfile profile) {
        UserResponse res = new UserResponse();
        res.userId = user.getUserId();
        res.role = "CUSTOMER";
        res.profile = profile;
        res.needsSignup = profile == null;
        res.displayName = profile == null ? null : profile.getNickname();
        return res;
    }

    public static UserResponse owner(User user, OwnerProfile profile, Truck truck) {
        UserResponse res = new UserResponse();
        res.userId = user.getUserId();
        res.role = "OWNER";
        res.profile = profile;
        res.needsSignup = profile == null || truck == null;
        res.displayName = profile == null ? null : profile.getOwnerName();
        if (truck != null) {
            res.truckId = truck.getTruckId();
            res.truckName = truck.getTruckName();
        }
        return res;
    }
}
