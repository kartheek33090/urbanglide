package com.klu.dto;

public class DriverInternalResponse {

    private Long id;
    private Long authUserId;
    private boolean available;

    public DriverInternalResponse() {
    }

    public DriverInternalResponse(
            Long id,
            Long authUserId,
            boolean available) {
        this.id = id;
        this.authUserId = authUserId;
        this.available = available;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAuthUserId() {
        return authUserId;
    }

    public void setAuthUserId(Long authUserId) {
        this.authUserId = authUserId;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }
}