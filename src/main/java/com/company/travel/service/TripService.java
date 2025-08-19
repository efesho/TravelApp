package com.company.travel.service;

import com.company.travel.domain.*;
import com.company.travel.dto.CreateTripRequest;
import com.company.travel.repo.TripRepository;
import com.company.travel.repo.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TripService {

    private final TripRepository tripRepository;
    private final UserRepository userRepository;

    public TripService(TripRepository tripRepository, UserRepository userRepository) {
        this.tripRepository = tripRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Trip createTrip(Long employeeId, CreateTripRequest req) {
        User emp = userRepository.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + employeeId));
        if (req.getEndDate().isBefore(req.getStartDate())) {
            throw new IllegalArgumentException("End date must be after start date");
        }
        Trip t = new Trip(req.getCity(), req.getStartDate(), req.getEndDate(), req.getReason(), emp);
        return tripRepository.save(t);
    }

    @Transactional(readOnly = true)
    public List<Trip> getMyTrips(Long employeeId) {
        User emp = userRepository.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + employeeId));
        return tripRepository.findByEmployee(emp);
    }

    @Transactional
    public Trip approve(Long managerId, Long tripId) {
        // managerId is not used further, but kept for audit/future
        Trip t = tripRepository.findById(tripId)
                .orElseThrow(() -> new IllegalArgumentException("Trip not found: " + tripId));
        t.setStatus(TripStatus.APPROVED);
        return t;
    }

    @Transactional
    public Trip reject(Long managerId, Long tripId) {
        Trip t = tripRepository.findById(tripId)
                .orElseThrow(() -> new IllegalArgumentException("Trip not found: " + tripId));
        t.setStatus(TripStatus.REJECTED);
        return t;
    }
}
