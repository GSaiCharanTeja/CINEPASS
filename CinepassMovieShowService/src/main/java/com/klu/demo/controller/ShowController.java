package com.klu.demo.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.klu.demo.entity.Show;
import com.klu.demo.service.ShowService;

@RestController
@RequestMapping("/api/shows")
public class ShowController {

    private final ShowService showService;

    public ShowController(ShowService showService) {
        this.showService = showService;
    }

    // Create a show
    @PostMapping
    public Show createShow(@RequestBody Show show) {
        return showService.createShow(show);
    }

    // Get all shows
    @GetMapping
    public List<Show> getAllShows() {
        return showService.getAllShows();
    }

    // Get show by ID
    @GetMapping("/{id}")
    public Show getShowById(@PathVariable Long id) {
        return showService.getShowById(id);
    }

    // Get shows by movie ID
    @GetMapping("/movie/{movieId}")
    public List<Show> getShowsByMovieId(@PathVariable Long movieId) {
        return showService.getShowsByMovieId(movieId);
    }

    // Update show
    @PutMapping("/{id}")
    public Show updateShow(
            @PathVariable Long id,
            @RequestBody Show show) {

        return showService.updateShow(id, show);
    }

    // Delete show
    @DeleteMapping("/{id}")
    public String deleteShow(@PathVariable Long id) {

        showService.deleteShow(id);

        return "Show deleted successfully";
    }
}