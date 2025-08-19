package com.company.travel.dto;

import com.company.travel.domain.Trip;
import com.company.travel.domain.TripStatus;

import java.time.LocalDate;

public class TripResponse {
    private Long id;
    private String city;
    private LocalDate startDate;
    private LocalDate endDate;
    private String reason;
    private TripStatus status;

    public TripResponse() {}

    public TripResponse(Trip t) {
        this.id = t.getId();
        this.city = t.getCity();
        this.startDate = t.getStartDate();
        this.endDate = t.getEndDate();
        this.reason = t.getReason();
        this.status = t.getStatus();
    }

    public Long getId() { return id; }
    public String getCity() { return city; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public String getReason() { return reason; }
    public TripStatus getStatus() { return status; }
}
