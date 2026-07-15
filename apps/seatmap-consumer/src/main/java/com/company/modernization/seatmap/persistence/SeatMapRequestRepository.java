package com.company.modernization.seatmap.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SeatMapRequestRepository
        extends JpaRepository<SeatMapRequestEntity, String> {

}
