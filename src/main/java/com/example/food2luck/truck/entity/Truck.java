package com.example.food2luck.truck.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "truck")
public class Truck {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "truck_id")
    private Long truckId;

    @Column(name = "owner_id", nullable = false)
    private Long ownerId;

    @Column(name = "truck_name", nullable = false, length = 255)
    private String truckName;

    @Column(name = "description", length = 1000)
    private String description;

    @Column(name = "truck_main_image", length = 500)
    private String truckMainImage;

    @Column(name = "category", length = 50)
    private String category;

    @Column(name = "latitude")
    private Double latitude;

    @Column(name = "longitude")
    private Double longitude;

    protected Truck() {
        // JPA 기본 생성자
    }

    public Truck(Long ownerId, String truckName, String description, String truckMainImage, String category) {
        this.ownerId = ownerId;
        this.truckName = truckName;
        this.description = description;
        this.truckMainImage = truckMainImage;
        this.category = category;
    }

    // ===== Getter =====
    public Long getTruckId()          { return truckId;        }
    public Long getOwnerId()          { return ownerId;        }
    public String getTruckName()      { return truckName;      }
    public String getDescription()    { return description;    }
    public String getTruckMainImage() { return truckMainImage; }
    public String getCategory()       { return category;       }
    public Double getLatitude()       { return latitude;       }
    public Double getLongitude()      { return longitude;      }

    // ===== 수정 메서드 (PATCH에 최적) =====
    public void update(String truckName, String description, String truckMainImage) {
        if (truckName != null) this.truckName = truckName;
        if (description != null) this.description = description;
        if (truckMainImage != null) this.truckMainImage = truckMainImage;
    }

    /** The truck's last known spot, updated when the owner opens for business. */
    public void moveTo(Double latitude, Double longitude) {
        this.latitude = latitude;
        this.longitude = longitude;
    }
}
