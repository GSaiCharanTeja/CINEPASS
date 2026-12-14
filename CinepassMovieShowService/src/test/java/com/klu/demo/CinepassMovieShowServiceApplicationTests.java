package com.klu.demo;

import com.klu.demo.entity.Show;
import com.klu.demo.repository.ShowRepository;
import com.klu.demo.service.ShowService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShowServiceTest {

    @Mock
    private ShowRepository showRepository;

    @InjectMocks
    private ShowService showService;

    private Show show1;
    private Show show2;

    @BeforeEach
    void setUp() {

        show1 = new Show(
                101L,
                1,
                LocalDate.of(2026, 12, 1),
                LocalTime.of(10, 0),
                LocalTime.of(13, 0)
        );

        show1.setId(1L);

        show2 = new Show(
                102L,
                2,
                LocalDate.of(2026, 12, 1),
                LocalTime.of(14, 0),
                LocalTime.of(17, 0)
        );

        show2.setId(2L);
    }

    // TEST 1: Create a show
    @Test
    void testCreateShow() {

        when(showRepository.save(show1))
                .thenReturn(show1);

        Show result = showService.createShow(show1);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(101L, result.getMovieId());
        assertEquals(1, result.getScreenNumber());

        verify(showRepository, times(1))
                .save(show1);
    }

    // TEST 2: Get all shows
    @Test
    void testGetAllShows() {

        List<Show> shows =
                Arrays.asList(show1, show2);

        when(showRepository.findAll())
                .thenReturn(shows);

        List<Show> result =
                showService.getAllShows();

        assertEquals(2, result.size());
        assertEquals(101L, result.get(0).getMovieId());
        assertEquals(102L, result.get(1).getMovieId());

        verify(showRepository, times(1))
                .findAll();
    }

    // TEST 3: Get show by ID
    @Test
    void testGetShowById() {

        when(showRepository.findById(1L))
                .thenReturn(Optional.of(show1));

        Show result =
                showService.getShowById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(101L, result.getMovieId());

        verify(showRepository, times(1))
                .findById(1L);
    }

    // TEST 4: Show not found
    @Test
    void testGetShowByIdNotFound() {

        when(showRepository.findById(99L))
                .thenReturn(Optional.empty());

        RuntimeException exception =
                assertThrows(
                        RuntimeException.class,
                        () -> showService.getShowById(99L)
                );

        assertEquals("Show not found", exception.getMessage());

        verify(showRepository, times(1))
                .findById(99L);
    }

    // TEST 5: Get shows by movie ID
    @Test
    void testGetShowsByMovieId() {

        List<Show> shows =
                Collections.singletonList(show1);

        when(showRepository.findByMovieId(101L))
                .thenReturn(shows);

        List<Show> result =
                showService.getShowsByMovieId(101L);

        assertEquals(1, result.size());
        assertEquals(101L, result.get(0).getMovieId());

        verify(showRepository, times(1))
                .findByMovieId(101L);
    }

    // TEST 6: Update show
    @Test
    void testUpdateShow() {

        Show updatedShow = new Show(
                103L,
                3,
                LocalDate.of(2026, 12, 2),
                LocalTime.of(11, 0),
                LocalTime.of(14, 0)
        );

        when(showRepository.findById(1L))
                .thenReturn(Optional.of(show1));

        when(showRepository.save(any(Show.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Show result =
                showService.updateShow(1L, updatedShow);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(103L, result.getMovieId());
        assertEquals(3, result.getScreenNumber());
        assertEquals(
                LocalDate.of(2026, 12, 2),
                result.getShowDate()
        );
        assertEquals(
                LocalTime.of(11, 0),
                result.getStartTime()
        );
        assertEquals(
                LocalTime.of(14, 0),
                result.getEndTime()
        );

        verify(showRepository).findById(1L);
        verify(showRepository).save(show1);
    }

    // TEST 7: Update show when ID does not exist
    @Test
    void testUpdateShowNotFound() {

        Show updatedShow = new Show(
                103L,
                3,
                LocalDate.of(2026, 12, 2),
                LocalTime.of(11, 0),
                LocalTime.of(14, 0)
        );

        when(showRepository.findById(99L))
                .thenReturn(Optional.empty());

        RuntimeException exception =
                assertThrows(
                        RuntimeException.class,
                        () -> showService.updateShow(99L, updatedShow)
                );

        assertEquals("Show not found", exception.getMessage());

        verify(showRepository, never())
                .save(any(Show.class));
    }

    // TEST 8: Delete show
    @Test
    void testDeleteShow() {

        when(showRepository.findById(1L))
                .thenReturn(Optional.of(show1));

        doNothing().when(showRepository)
                .delete(show1);

        assertDoesNotThrow(
                () -> showService.deleteShow(1L)
        );

        verify(showRepository, times(1))
                .findById(1L);

        verify(showRepository, times(1))
                .delete(show1);
    }

    // TEST 9: Delete show when ID does not exist
    @Test
    void testDeleteShowNotFound() {

        when(showRepository.findById(99L))
                .thenReturn(Optional.empty());

        RuntimeException exception =
                assertThrows(
                        RuntimeException.class,
                        () -> showService.deleteShow(99L)
                );

        assertEquals("Show not found", exception.getMessage());

        verify(showRepository, never())
                .delete(any(Show.class));
    }
}
