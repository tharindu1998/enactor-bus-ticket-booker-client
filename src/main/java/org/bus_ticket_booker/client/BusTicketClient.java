package org.bus_ticket_booker.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.bus_ticket_booker.models.requests.AvailabilityRequest;
import org.bus_ticket_booker.models.requests.ReservationRequest;
import org.bus_ticket_booker.models.resonses.AvailabilityResponse;
import org.bus_ticket_booker.models.resonses.ReservationResponse;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class BusTicketClient {

    private static final String BASE_URL = "http://localhost:8080";
    private final HttpClient httpClient;
    private final ObjectMapper mapper = new ObjectMapper();

    public BusTicketClient(HttpClient httpClient) {
        this.httpClient = httpClient;
    }

    public AvailabilityResponse checkAvailability(AvailabilityRequest req) throws Exception {
        String json = mapper.writeValueAsString(req);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/availability"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("Availability check failed [" + response.statusCode() + "]: " + response.body());
        }

        return mapper.readValue(response.body(), AvailabilityResponse.class);
    }

    public ReservationResponse reserveTicket(ReservationRequest req) throws Exception {
        String json = mapper.writeValueAsString(req);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/reserve"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("Reservation failed [" + response.statusCode() + "]: " + response.body());
        }

        return mapper.readValue(response.body(), ReservationResponse.class);
    }
}
