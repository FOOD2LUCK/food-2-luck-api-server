package com.example.food2luck.owner.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "owner_profile")
public class OwnerProfile {

    @Id
    @Column(name = "user_id")
    private Long userId;

    private String businessName;
    private String ownerName;
    private String businessNumber;
    private String businessImage;

    @Enumerated(EnumType.STRING)
    private Category category;

    private Boolean verified;
    private Boolean privacyAgreed;

    protected OwnerProfile() {}

    public OwnerProfile(Long userId, String businessName, String ownerName,
                        String businessNumber, String businessImage,
                        Category category, Boolean privacyAgreed) {

        this.userId = userId;
        this.businessName = businessName;
        this.ownerName = ownerName;
        this.businessNumber = businessNumber;
        this.businessImage = businessImage;
        this.category = category;
        this.privacyAgreed = privacyAgreed;
        this.verified = false;
    }

    public Long getUserId() { return userId; }
    public String getBusinessName() { return businessName; }
    public String getOwnerName() { return ownerName; }
    public String getBusinessNumber() { return businessNumber; }
    public String getBusinessImage() { return businessImage; }
    public Category getCategory() { return category; }
    public Boolean getVerified() { return verified; }

    public enum Category {
        BUNSIK, CAFE, MEAT, FRIED, SEAFOOD
    }
}
