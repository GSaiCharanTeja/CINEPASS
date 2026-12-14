package com.klu.demo.entity;

import jakarta.persistence.*;

@Entity
@Table(
    name = "screen_seats",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {"screen_number", "seat_number"}
    )
)
public class ScreenSeat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "screen_number", nullable = false)
    private Integer screenNumber;

    @Column(name = "seat_number", nullable = false)
    private String seatNumber;

    @Column(name = "row_label", nullable = false)
    private String rowLabel;

    @Column(name = "seat_position", nullable = false)
    private Integer seatPosition;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false)
    private Double price;

    public ScreenSeat() {
    }

    // Generate getters and setters using
    // Source → Generate Getters and Setters in STS
}