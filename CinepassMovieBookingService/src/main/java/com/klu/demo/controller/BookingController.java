
package com.klu.demo.controller;

import com.klu.demo.dto.BookingRequest;
import com.klu.demo.dto.ShowResponse;
import com.klu.demo.entity.Booking;
import com.klu.demo.entity.ShowSeat;
import com.klu.demo.service.BookingService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }
    @GetMapping("/{id}")
    public ResponseEntity<Booking> getBookingById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                bookingService.getBookingById(id)
        );
    }
    // Get all bookings
    @GetMapping
    public ResponseEntity<List<Booking>> getAllBookings() {
        return ResponseEntity.ok(
                bookingService.getAllBookings()
        );
    }

    // Check seat availability
    @GetMapping("/shows/{showId}/seats")
    public ResponseEntity<List<ShowSeat>> getSeats(
            @PathVariable Long showId) {

        return ResponseEntity.ok(
                bookingService.getSeats(showId)
        );
    }

    // Initialize seats
    @PostMapping("/shows/{showId}/initialize-seats")
    public ResponseEntity<String> initializeSeats(
            @PathVariable Long showId) {

        bookingService.initializeSeats(showId);

        return ResponseEntity.ok(
                "Seats initialized for show " + showId
        );
    }

    // Create booking
    @PostMapping
    public ResponseEntity<?> createBooking(
            @RequestBody BookingRequest request) {

        try {
            Booking booking =
                    bookingService.createBooking(request);

            return ResponseEntity.ok(booking);

        } catch (RuntimeException e) {
            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }
    @GetMapping("/shows/{showId}/details")
    public ResponseEntity<ShowResponse> getShowDetails(
            @PathVariable Long showId) {

        ShowResponse show = bookingService.getShowDetails(showId);
        return ResponseEntity.ok(show);
    }
}
