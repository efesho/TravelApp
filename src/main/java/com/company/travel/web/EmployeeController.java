package com.company.travel.web;

import com.company.travel.dto.CreateTripRequest;
import com.company.travel.dto.TripResponse;
import com.company.travel.service.TripService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.stream.Collectors;

import static com.company.travel.web.HeaderAuth.*;

@RestController
@RequestMapping("/api/trips")
public class EmployeeController {

    private final TripService tripService;

    public EmployeeController(TripService tripService) {
        this.tripService = tripService;
    }

    @PostMapping
    public ResponseEntity<TripResponse> create(@RequestHeader(USER_ID) String userIdHeader,
                                               @RequestHeader(USER_ROLE) String roleHeader,
                                               @Valid @RequestBody CreateTripRequest req) {
        HeaderAuth.requireRole(roleHeader, com.company.travel.domain.UserRole.EMPLOYEE);
        long userId = HeaderAuth.requireUserId(userIdHeader);
        var trip = tripService.createTrip(userId, req);
        return ResponseEntity.status(HttpStatus.CREATED).body(new TripResponse(trip));
    }

    @GetMapping("/my")
    public ResponseEntity<?> myTrips(@RequestHeader(USER_ID) String userIdHeader,
                                     @RequestHeader(USER_ROLE) String roleHeader) {
        long userId = HeaderAuth.requireUserId(userIdHeader);
        var trips = tripService.getMyTrips(userId).stream().map(TripResponse::new).collect(Collectors.toList());
        return ResponseEntity.ok(trips);
    }
}
