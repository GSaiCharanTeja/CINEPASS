package com.klu.demo.service;

import com.klu.demo.dto.BookingRequest;

import com.klu.demo.entity.Booking;
import com.klu.demo.entity.BookingSeat;
import com.klu.demo.entity.ShowSeat;
import com.klu.demo.repository.BookingRepository;
import com.klu.demo.repository.BookingSeatRepository;
import com.klu.demo.repository.ShowSeatRepository;

import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import com.klu.demo.dto.ShowResponse;
import org.springframework.web.client.RestTemplate;
import com.klu.demo.dto.ShowResponse;
@Service
public class BookingService {

    private final ShowSeatRepository showSeatRepository;
    private final BookingRepository bookingRepository;
    private final BookingSeatRepository bookingSeatRepository;
    private final RestTemplate restTemplate;
    public BookingService(
            ShowSeatRepository showSeatRepository,
            BookingRepository bookingRepository,
            BookingSeatRepository bookingSeatRepository,
            RestTemplate restTemplate) {

        this.showSeatRepository = showSeatRepository;
        this.bookingRepository = bookingRepository;
        this.bookingSeatRepository = bookingSeatRepository;
        this.restTemplate = restTemplate;
    }

    // Get all seats for a show
    public List<ShowSeat> getSeats(Long showId) {

        return showSeatRepository.findByShowId(showId);
    }
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }
 // Get booking by ID
    public Booking getBookingById(Long id) {

        return bookingRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Booking not found with ID: " + id)
                );
    }

    // Create booking
    @Transactional
    public Booking createBooking(BookingRequest request) {

        if (request.getSeatNumbers() == null ||
                request.getSeatNumbers().isEmpty()) {

            throw new RuntimeException("No seats selected");
        }

        /*
         * Sort seats before locking them.
         *
         * This helps keep lock acquisition order consistent
         * when multiple users book multiple seats.
         */
        List<String> requestedSeats =
                new ArrayList<>(request.getSeatNumbers());

        requestedSeats.sort(Comparator.naturalOrder());

        List<ShowSeat> lockedSeats = new ArrayList<>();

        // Lock each requested seat
        for (String seatNumber : requestedSeats) {

            ShowSeat seat =
                    showSeatRepository
                            .findWithLockByShowIdAndSeatNumber(
                                    request.getShowId(),
                                    seatNumber
                            )
                            .orElseThrow(() ->
                                    new RuntimeException(
                                            "Seat " + seatNumber +
                                            " does not exist"
                                    )
                            );

            // Check availability
            if (!"AVAILABLE".equals(seat.getStatus())) {

                throw new RuntimeException(
                        "Seat " + seatNumber + " is already booked"
                );
            }

            lockedSeats.add(seat);
        }

        // Calculate total
        double total = 0;

        for (ShowSeat seat : lockedSeats) {
            total += seat.getPrice();
        }

        // Create booking
        Booking booking = new Booking();

        booking.setUserId(request.getUserId());
        booking.setShowId(request.getShowId());
        booking.setBookingStatus("CONFIRMED");
        booking.setTotalAmount(total);

        Booking savedBooking =
                bookingRepository.save(booking);

        // Mark seats as BOOKED
        for (ShowSeat seat : lockedSeats) {

            seat.setStatus("BOOKED");

            showSeatRepository.save(seat);

            BookingSeat bookingSeat =
                    new BookingSeat(
                            savedBooking.getId(),
                            seat.getSeatNumber(),
                            seat.getPrice()
                    );

            bookingSeatRepository.save(bookingSeat);
        }

        return savedBooking;
    }
    
    @Transactional
    public void initializeSeats(Long showId) {

        String[] seats = {
            "A1", "A2", "A3", "A4", "A5",
            "B1", "B2", "B3", "B4", "B5",
            "C1", "C2", "C3", "C4", "C5"
        };

        for (String seatNumber : seats) {

            if (showSeatRepository
                    .findByShowIdAndSeatNumber(
                            showId,
                            seatNumber
                    )
                    .isEmpty()) {

                ShowSeat seat =
                        new ShowSeat(
                                showId,
                                seatNumber,
                                "AVAILABLE",
                                200.0
                        );

                showSeatRepository.save(seat);
            }
        }
    }
    public ShowResponse getShowDetails(Long showId) {

        return restTemplate.getForObject(
            "http://SHOW-SERVICE/api/shows/{id}",
            ShowResponse.class,
            showId
        );
    }
}