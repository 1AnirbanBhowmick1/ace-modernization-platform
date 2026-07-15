package com.company.modernization.seatmap.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "seatmap_requests")
public class SeatMapRequestEntity {

    @Id
    private String correlationId;

    private String flightNumber;

    private String departureDate;

    private String status;

    public SeatMapRequestEntity() {
    }

    public SeatMapRequestEntity(
            String correlationId,
            String flightNumber,
            String departureDate,
            String status) {

        this.correlationId = correlationId;
        this.flightNumber = flightNumber;
        this.departureDate = departureDate;
        this.status = status;
    }

    public String getCorrelationId() {
        return correlationId;
    }

    public void setCorrelationId(String correlationId) {
        this.correlationId = correlationId;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public void setFlightNumber(String flightNumber) {
        this.flightNumber = flightNumber;
    }

    public String getDepartureDate() {
        return departureDate;
    }

    public void setDepartureDate(String departureDate) {
        this.departureDate = departureDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
