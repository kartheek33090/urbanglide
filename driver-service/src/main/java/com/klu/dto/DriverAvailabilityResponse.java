
package com.klu.dto;

public class DriverAvailabilityResponse {

    private Long id;
    private String name;
    private String vehicleType;
    private double latitude;
    private double longitude;

    public DriverAvailabilityResponse() {
    }

    public DriverAvailabilityResponse(
            Long id,
            String name,
            String vehicleType,
            double latitude,
            double longitude) {

        this.id = id;
        this.name = name;
        this.vehicleType = vehicleType;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }
}
