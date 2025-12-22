package com.example.food2luck.user.service;

import com.example.food2luck.user.entity.User;
import com.example.food2luck.user.repository.UserRepository;
import com.example.food2luck.owner.repository.OwnerProfileRepository;
import com.example.food2luck.customer.repository.CustomerProfileRepository;
import com.example.food2luck.truck.repository.TruckRepository;
import com.example.food2luck.user.dto.UserResponse;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepo;
    private final OwnerProfileRepository ownerRepo;
    private final CustomerProfileRepository customerRepo;
    private final TruckRepository truckRepo;

    public UserService(UserRepository userRepo,
                       OwnerProfileRepository ownerRepo,
                       CustomerProfileRepository customerRepo,
                       TruckRepository truckRepo) {
        this.userRepo = userRepo;
        this.ownerRepo = ownerRepo;
        this.customerRepo = customerRepo;
        this.truckRepo = truckRepo;
    }

    public UserResponse getMyInfo(Long userId) {
        User user = userRepo.findById(userId).orElseThrow();

        if (user.getRole() == User.Role.CUSTOMER) {
            return UserResponse.customer(
                    user,
                    customerRepo.findById(userId).orElse(null)
            );
        }

        return UserResponse.owner(
                user,
                ownerRepo.findById(userId).orElse(null),
                truckRepo.findByOwnerId(userId).orElse(null)
        );

    }
}
