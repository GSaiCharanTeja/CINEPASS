package com.klu.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.klu.demo.entity.Show;
import java.util.*;
public interface ShowRepository extends JpaRepository<Show, Long> {
	List<Show> findByMovieId(Long movieId);
	
}
