
package com.klu.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.gateway.route.RouteDefinition;
import org.springframework.cloud.gateway.route.RouteDefinitionLocator;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "eureka.client.enabled=false",
        "spring.cloud.discovery.enabled=false"
})
class GatewayRoutingTest {

    @Autowired
    private RouteDefinitionLocator routeDefinitionLocator;

    // Common method to check Gateway routes
    private void checkRoute(
            String routeId,
            String expectedService,
            String expectedPath) {

        List<RouteDefinition> routes =
                routeDefinitionLocator.getRouteDefinitions()
                        .collectList()
                        .block();

        assertThat(routes).isNotNull();

        RouteDefinition route = routes.stream()
                .filter(r -> r.getId().equals(routeId))
                .findFirst()
                .orElseThrow(() ->
                        new AssertionError("Route not found: " + routeId));

        // Check destination service
        assertThat(route.getUri().toString())
                .isEqualTo(expectedService);

        // Check API path
        assertThat(route.getPredicates())
                .anySatisfy(predicate -> {
                    assertThat(predicate.getName())
                            .isEqualTo("Path");

                    assertThat(predicate.getArgs().values())
                            .contains(expectedPath);
                });
    }

    // Test 1: User Service
    @Test
    void testUserServiceRoute() {
        checkRoute(
                "user-service",
                "lb://USER-SERVICE",
                "/api/users/**"
        );
    }

    // Test 2: Movie Service
    @Test
    void testMovieServiceRoute() {
        checkRoute(
                "movie-service",
                "lb://MOVIE-SERVICE",
                "/api/movies/**"
        );
    }

    // Test 3: Show Service
    @Test
    void testShowServiceRoute() {
        checkRoute(
                "show-service",
                "lb://SHOW-SERVICE",
                "/api/shows/**"
        );
    }

    // Test 4: Booking Service
    @Test
    void testBookingServiceRoute() {
        checkRoute(
                "booking-service",
                "lb://BOOKING-SERVICE",
                "/api/bookings/**"
        );
    }

    // Test 5: Authentication Service
    @Test
    void testAuthServiceRoute() {
        checkRoute(
                "auth-service",
                "lb://USER-SERVICE",
                "/api/auth/**"
        );
    }
}
