package com.campus.smartcampus.model;

public interface Bookable {
    int getMaxBookingHours();
    boolean requiresAdminApproval();
    String getResourceType();
}
