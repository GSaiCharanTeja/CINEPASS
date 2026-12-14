package com.klu.demo.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.klu.demo.entity.Show;
import com.klu.demo.repository.ShowRepository;

@Service
public class ShowService {

    private final ShowRepository showRepository;

    public ShowService(ShowRepository showRepository) {
        this.showRepository = showRepository;
    }

    // Create show
    public Show createShow(Show show) {
        return showRepository.save(show);
    }

    // Get all shows
    public List<Show> getAllShows() {
        return showRepository.findAll();
    }

    // Get show by ID
    public Show getShowById(Long id) {
        return showRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Show not found"));
    }

    // Get shows by movie ID
    public List<Show> getShowsByMovieId(Long movieId) {
        return showRepository.findByMovieId(movieId);
    }

    // Update show
    public Show updateShow(Long id, Show show) {

        Show existingShow = getShowById(id);

        existingShow.setMovieId(show.getMovieId());
        existingShow.setScreenNumber(show.getScreenNumber());
        existingShow.setShowDate(show.getShowDate());
        existingShow.setStartTime(show.getStartTime());
        existingShow.setEndTime(show.getEndTime());

        return showRepository.save(existingShow);
    }

    // Delete show
    public void deleteShow(Long id) {

        Show existingShow = getShowById(id);

        showRepository.delete(existingShow);
    }
}