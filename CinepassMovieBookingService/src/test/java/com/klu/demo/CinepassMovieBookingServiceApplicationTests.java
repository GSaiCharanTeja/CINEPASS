package com.klu.demo;

import com.klu.demo.dto.BookingRequest;
import com.klu.demo.entity.Booking;
import com.klu.demo.entity.BookingSeat;
import com.klu.demo.entity.ShowSeat;
import com.klu.demo.repository.BookingRepository;
import com.klu.demo.repository.BookingSeatRepository;
import com.klu.demo.repository.ShowSeatRepository;
import com.klu.demo.service.BookingService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private ShowSeatRepository showSeatRepository;

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private BookingSeatRepository bookingSeatRepository;

    @InjectMocks
    private BookingService bookingService;

    private ShowSeat seat1;
    private ShowSeat seat2;

    @BeforeEach
    void setUp() {
        seat1 = new ShowSeat(1L, "A1", "AVAILABLE", 200.0);
        seat2 = new ShowSeat(1L, "A2", "AVAILABLE", 300.0);
    }

    // TEST 1: Get all seats for a show
    @Test
    void testGetSeats() {

        List<ShowSeat> seats = Arrays.asList(seat1, seat2);

        when(showSeatRepository.findByShowId(1L))
                .thenReturn(seats);

        List<ShowSeat> result =
                bookingService.getSeats(1L);

        assertEquals(2, result.size());
        assertEquals("A1", result.get(0).getSeatNumber());

        verify(showSeatRepository).findByShowId(1L);
    }

    // TEST 2: Get all bookings
    @Test
    void testGetAllBookings() {

        Booking booking = new Booking();
        booking.setUserId(10L);
        booking.setShowId(1L);
        booking.setTotalAmount(500.0);

        when(bookingRepository.findAll())
                .thenReturn(Collections.singletonList(booking));

        List<Booking> result =
                bookingService.getAllBookings();

        assertEquals(1, result.size());
        assertEquals(10L, result.get(0).getUserId());

        verify(bookingRepository).findAll();
    }

    // TEST 3: Get booking by ID
    @Test
    void testGetBookingById() {

        Booking booking = new Booking();
        booking.setUserId(10L);
        booking.setShowId(1L);

        when(bookingRepository.findById(1L))
                .thenReturn(Optional.of(booking));

        Booking result =
                bookingService.getBookingById(1L);

        assertNotNull(result);
        assertEquals(10L, result.getUserId());

        verify(bookingRepository).findById(1L);
    }

    // TEST 4: Booking not found
    @Test
    void testGetBookingByIdNotFound() {

        when(bookingRepository.findById(99L))
                .thenReturn(Optional.empty());

        RuntimeException exception =
                assertThrows(
                        RuntimeException.class,
                        () -> bookingService.getBookingById(99L)
                );

        assertEquals(
                "Booking not found with ID: 99",
                exception.getMessage()
        );
    }

    // TEST 5: Create booking without selecting seats
    @Test
    void testCreateBookingWithoutSeats() {

        BookingRequest request = new BookingRequest();
        request.setUserId(10L);
        request.setShowId(1L);
        request.setSeatNumbers(Collections.emptyList());

        RuntimeException exception =
                assertThrows(
                        RuntimeException.class,
                        () -> bookingService.createBooking(request)
                );

        assertEquals("No seats selected", exception.getMessage());

        verifyNoInteractions(
                showSeatRepository,
                bookingRepository,
                bookingSeatRepository
        );
    }

    // TEST 6: Create booking when seat does not exist
    @Test
    void testCreateBookingSeatNotFound() {

        BookingRequest request = new BookingRequest();
        request.setUserId(10L);
        request.setShowId(1L);
        request.setSeatNumbers(
                Collections.singletonList("Z1")
        );

        when(showSeatRepository
                .findWithLockByShowIdAndSeatNumber(1L, "Z1"))
                .thenReturn(Optional.empty());

        RuntimeException exception =
                assertThrows(
                        RuntimeException.class,
                        () -> bookingService.createBooking(request)
                );

        assertEquals(
                "Seat Z1 does not exist",
                exception.getMessage()
        );

        verify(bookingRepository, never())
                .save(any(Booking.class));
    }

    // TEST 7: Create booking when seat is already booked
    @Test
    void testCreateBookingSeatAlreadyBooked() {

        ShowSeat bookedSeat =
                new ShowSeat(1L, "A1", "BOOKED", 200.0);

        BookingRequest request = new BookingRequest();
        request.setUserId(10L);
        request.setShowId(1L);
        request.setSeatNumbers(
                Collections.singletonList("A1")
        );

        when(showSeatRepository
                .findWithLockByShowIdAndSeatNumber(1L, "A1"))
                .thenReturn(Optional.of(bookedSeat));

        RuntimeException exception =
                assertThrows(
                        RuntimeException.class,
                        () -> bookingService.createBooking(request)
                );

        assertEquals(
                "Seat A1 is already booked",
                exception.getMessage()
        );

        verify(bookingRepository, never())
                .save(any(Booking.class));
    }

    // TEST 8: Successfully create booking
    @Test
    void testCreateBookingSuccessfully() {

        BookingRequest request = new BookingRequest();
        request.setUserId(10L);
        request.setShowId(1L);

        // Deliberately provide seats in reverse order
        request.setSeatNumbers(Arrays.asList("A2", "A1"));

        when(showSeatRepository
                .findWithLockByShowIdAndSeatNumber(1L, "A1"))
                .thenReturn(Optional.of(seat1));

        when(showSeatRepository
                .findWithLockByShowIdAndSeatNumber(1L, "A2"))
                .thenReturn(Optional.of(seat2));

        // Mock saved booking
        Booking savedBooking = mock(Booking.class);

        when(bookingRepository.save(any(Booking.class)))
                .thenReturn(savedBooking);

        when(savedBooking.getId()).thenReturn(100L);

        Booking result =
                bookingService.createBooking(request);

        assertNotNull(result);
        assertEquals(100L, result.getId());

        // Verify total amount
        ArgumentCaptor<Booking> captor =
                ArgumentCaptor.forClass(Booking.class);

        verify(bookingRepository).save(captor.capture());

        Booking savedData = captor.getValue();

        assertEquals(10L, savedData.getUserId());
        assertEquals(1L, savedData.getShowId());
        assertEquals("CONFIRMED", savedData.getBookingStatus());
        assertEquals(500.0, savedData.getTotalAmount());

        // Verify seats are booked
        assertEquals("BOOKED", seat1.getStatus());
        assertEquals("BOOKED", seat2.getStatus());

        verify(showSeatRepository, times(2))
                .save(any(ShowSeat.class));

        verify(bookingSeatRepository, times(2))
                .save(any(BookingSeat.class));

        // Verify sorted locking order
        var order = inOrder(showSeatRepository);

        order.verify(showSeatRepository)
                .findWithLockByShowIdAndSeatNumber(1L, "A1");

        order.verify(showSeatRepository)
                .findWithLockByShowIdAndSeatNumber(1L, "A2");
    }
}
