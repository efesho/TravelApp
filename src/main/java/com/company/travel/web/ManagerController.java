package com.company.travel.web;

import com.company.travel.dto.TripResponse;
import com.company.travel.service.TripService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static com.company.travel.web.HeaderAuth.*;

@RestController
@RequestMapping("/api/trips")
public class ManagerController {

    private final TripService tripService;

    public ManagerController(TripService tripService) {
        this.tripService = tripService;
    }

    @PatchMapping("/{id}/approve")
    public ResponseEntity<TripResponse> approve(@RequestHeader(USER_ID) String userIdHeader,
                                                @RequestHeader(USER_ROLE) String roleHeader,
                                                @PathVariable Long id) {
        HeaderAuth.requireRole(roleHeader, com.company.travel.domain.UserRole.MANAGER);
        long managerId = HeaderAuth.requireUserId(userIdHeader);
        var trip = tripService.approve(managerId, id);
        return ResponseEntity.ok(new TripResponse(trip));
    }

    @PatchMapping("/{id}/reject")
    public ResponseEntity<TripResponse> reject(@RequestHeader(USER_ID) String userIdHeader,
                                               @RequestHeader(USER_ROLE) String roleHeader,
                                               @PathVariable Long id) {
        HeaderAuth.requireRole(roleHeader, com.company.travel.domain.UserRole.MANAGER);
        long managerId = HeaderAuth.requireUserId(userIdHeader);
        var trip = tripService.reject(managerId, id);
        return ResponseEntity.ok(new TripResponse(trip));
    }
}
