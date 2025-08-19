package com.company.travel;

import com.company.travel.domain.UserRole;
import com.company.travel.dto.CreateTripRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;

import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
public class TripApiIT {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16")
            .withDatabaseName("traveldb")
            .withUsername("postgres")
            .withPassword("postgres");

    @LocalServerPort
    int port;

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    TestRestTemplate rest;

    @BeforeAll
    static void init() {
        System.setProperty("DB_HOST", postgres.getHost());
        System.setProperty("DB_PORT", String.valueOf(postgres.getFirstMappedPort()));
        System.setProperty("DB_NAME", "traveldb");
        System.setProperty("DB_USER", "postgres");
        System.setProperty("DB_PASSWORD", "postgres");
        System.setProperty("spring.sql.init.mode", "always");
    }

    private HttpHeaders employeeHeaders(long userId) {
        HttpHeaders h = new HttpHeaders();
        h.set("X-User-Id", String.valueOf(userId));
        h.set("X-User-Role", UserRole.EMPLOYEE.name());
        h.setContentType(MediaType.APPLICATION_JSON);
        return h;
    }

    private HttpHeaders managerHeaders(long userId) {
        HttpHeaders h = new HttpHeaders();
        h.set("X-User-Id", String.valueOf(userId));
        h.set("X-User-Role", UserRole.MANAGER.name());
        h.setContentType(MediaType.APPLICATION_JSON);
        return h;
    }

    @Test
    void createTrip_success() {
        CreateTripRequest req = new CreateTripRequest();
        req.setCity("Paris");
        req.setStartDate(LocalDate.now().plusDays(1));
        req.setEndDate(LocalDate.now().plusDays(3));
        req.setReason("Конференция");

        ResponseEntity<Map> resp = rest.postForEntity(url("/api/trips"),
                new HttpEntity<>(req, employeeHeaders(1L)), Map.class);

        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(resp.getBody()).containsKeys("id", "status");
        assertThat(resp.getBody().get("status")).isEqualTo("PENDING");
    }

    @Test
    void listTrips_success() {
        // Создаём одну заявку
        createTrip("Berlin", 2, 5, 1L);

        ResponseEntity<List> resp = rest.exchange(url("/api/trips/my"),
                HttpMethod.GET, new HttpEntity<>(employeeHeaders(1L)), List.class);

        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(resp.getBody()).isNotNull();
        assertThat(resp.getBody().size()).isGreaterThanOrEqualTo(1);
    }

    @Test
    void approveReject_success() {
        Map created = createTrip("Rome", 1, 4, 2L);
        Number idNum = (Number) created.get("id");
        long id = idNum.longValue();

        // Approve
        ResponseEntity<Map> approve = rest.exchange(url("/api/trips/" + id + "/approve"),
                HttpMethod.PATCH, new HttpEntity<>(managerHeaders(3L)), Map.class);
        assertThat(approve.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(approve.getBody().get("status")).isEqualTo("APPROVED");

        // Reject
        ResponseEntity<Map> reject = rest.exchange(url("/api/trips/" + id + "/reject"),
                HttpMethod.PATCH, new HttpEntity<>(managerHeaders(3L)), Map.class);
        assertThat(reject.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(reject.getBody().get("status")).isEqualTo("REJECTED");
    }

    private Map createTrip(String city, int fromDays, int toDays, long userId) {
        CreateTripRequest req = new CreateTripRequest();
        req.setCity(city);
        req.setStartDate(LocalDate.now().plusDays(fromDays));
        req.setEndDate(LocalDate.now().plusDays(toDays));
        req.setReason("Поездка");

        ResponseEntity<Map> resp = rest.postForEntity(url("/api/trips"),
                new HttpEntity<>(req, employeeHeaders(userId)), Map.class);
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        return resp.getBody();
    }

    private String url(String path) {
        return "http://localhost:" + port + path;
    }
}
