package com.company.travel.repo;

import com.company.travel.domain.Trip;
import com.company.travel.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TripRepository extends JpaRepository<Trip, Long> {
    List<Trip> findByEmployee(User user);
}
