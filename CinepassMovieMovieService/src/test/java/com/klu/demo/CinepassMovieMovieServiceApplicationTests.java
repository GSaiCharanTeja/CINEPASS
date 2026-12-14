package com.klu.demo;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.klu.demo.entity.Movie;
import com.klu.demo.repository.MovieRepository;
import com.klu.demo.service.MovieService;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private MovieService movieService;

    private Movie movie;

    @BeforeEach
    void setUp() {
        movie = new Movie(
            "Leo",
            "Action thriller movie",
            "Action",
            "Tamil",
            165,
            LocalDate.of(2023, 10, 19)
        );
        movie.setId(1L);
    }

    @Test
    void testCreateMovie() {
        when(movieRepository.save(movie)).thenReturn(movie);

        Movie result = movieService.createMovie(movie);

        assertNotNull(result);
        assertEquals("Leo", result.getTitle());
        verify(movieRepository, times(1)).save(movie);
    }

    @Test
    void testGetAllMovies() {
        List<Movie> movies = Arrays.asList(movie);

        when(movieRepository.findAll()).thenReturn(movies);

        List<Movie> result = movieService.getAllMovies();

        assertEquals(1, result.size());
        assertEquals("Leo", result.get(0).getTitle());
        verify(movieRepository).findAll();
    }

    @Test
    void testGetMovieById() {
        when(movieRepository.findById(1L))
            .thenReturn(Optional.of(movie));

        Movie result = movieService.getMovieById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Leo", result.getTitle());
    }

    @Test
    void testGetMovieByIdNotFound() {
        when(movieRepository.findById(99L))
            .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> movieService.getMovieById(99L)
        );

        assertEquals("Movie not found", exception.getMessage());
    }

    @Test
    void testUpdateMovie() {
        Movie updatedMovie = new Movie(
            "Leo Updated",
            "Updated description",
            "Drama",
            "English",
            150,
            LocalDate.of(2024, 1, 1)
        );

        when(movieRepository.findById(1L))
            .thenReturn(Optional.of(movie));

        when(movieRepository.save(any(Movie.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        Movie result = movieService.updateMovie(1L, updatedMovie);

        assertEquals("Leo Updated", result.getTitle());
        assertEquals("Drama", result.getGenre());
        assertEquals("English", result.getLanguage());
        assertEquals(150, result.getDuration());

        verify(movieRepository).save(movie);
    }

    @Test
    void testDeleteMovie() {
        when(movieRepository.findById(1L))
            .thenReturn(Optional.of(movie));

        movieService.deleteMovie(1L);

        verify(movieRepository).delete(movie);
    }
}
