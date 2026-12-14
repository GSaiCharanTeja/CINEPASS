package com.klu.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.klu.demo.entity.Movie;

public interface MovieRepository extends JpaRepository<Movie, Long>{

}
