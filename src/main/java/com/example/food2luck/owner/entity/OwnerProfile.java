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
        BUNSIK("분식류"), CAFE("카페 / 베이커리류"), MEAT("고기류"), FRIED("튀김류"), SEAFOOD("해산물류");

        private final String label;

        Category(String label) { this.label = label; }

        public String getLabel() { return label; }

        /** Accepts the enum name (BUNSIK) or the label shown in the app (분식류). */
        public static Category from(String value) {
            if (value == null || value.isBlank()) throw new IllegalArgumentException("업종 카테고리를 골라 주세요.");
            for (Category c : values()) {
                if (c.name().equalsIgnoreCase(value.trim()) || c.label.equals(value.trim())) return c;
            }
            throw new IllegalArgumentException("알 수 없는 업종 카테고리입니다: " + value);
        }
    }
}
