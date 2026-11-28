package com.klu.demo.repository;

import com.klu.demo.entity.ShowSeat;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

public interface ShowSeatRepository
        extends JpaRepository<ShowSeat, Long> {

    List<ShowSeat> findByShowId(Long showId);

    List<ShowSeat> findByShowIdAndStatus(
            Long showId,
            String status
    );

    Optional<ShowSeat> findByShowIdAndSeatNumber(
            Long showId,
            String seatNumber
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<ShowSeat> findWithLockByShowIdAndSeatNumber(
            Long showId,
            String seatNumber
    );
}