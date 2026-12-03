package com.campus.smartcampus.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("SEMINAR_HALL")
public class SeminarHall extends CampusResource {

    public SeminarHall() {}

    public SeminarHall(String name, String location, int capacity, String description) {
        super(name, location, capacity, description);
    }

    @Override
    public int getMaxBookingHours() { return 4; }

    @Override
    public boolean requiresAdminApproval() { return false; }

    @Override
    public String getResourceType() { return "SEMINAR_HALL"; }
}
