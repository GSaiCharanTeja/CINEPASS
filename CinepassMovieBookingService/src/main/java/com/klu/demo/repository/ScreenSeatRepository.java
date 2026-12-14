package com.klu.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.klu.demo.entity.ScreenSeat;

public interface ScreenSeatRepository
        extends JpaRepository<ScreenSeat, Long> {

    List<ScreenSeat> findByScreenNumberOrderByRowLabelAscSeatPositionAsc(
            Integer screenNumber
    );
}