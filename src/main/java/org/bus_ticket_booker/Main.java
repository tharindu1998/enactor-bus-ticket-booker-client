package org.bus_ticket_booker;

import org.bus_ticket_booker.client.BusTicketClient;
import org.bus_ticket_booker.client.SimulationResult;
import org.bus_ticket_booker.models.TripType;
import org.bus_ticket_booker.models.requests.AvailabilityRequest;
import org.bus_ticket_booker.models.requests.ReservationRequest;
import org.bus_ticket_booker.models.resonses.AvailabilityResponse;
import org.bus_ticket_booker.models.resonses.ReservationResponse;

import java.net.http.HttpClient;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        int n = Integer.parseInt(args[0]);
        String origin = args[1];
        String destination = args[2];
        int passengerCount = Integer.parseInt(args[3]);
        TripType tripType = TripType.valueOf(args[4]);
        String travelDate = args[5];

        CountDownLatch startSignal = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(n);

        List<SimulationResult> results = Collections.synchronizedList(new ArrayList<>());

        int poolSize = Math.min(n, 100); // to stop thread explosion 
        ExecutorService executor = Executors.newFixedThreadPool(poolSize);
        
        BusTicketClient client = new BusTicketClient(HttpClient.newHttpClient());

        for (int i = 0; i < n; i++) {
            final int userId = i + 1;
            executor.submit(() -> {
                try {
                    startSignal.await();  // ALL threads block here

                    AvailabilityRequest availReq = new AvailabilityRequest(origin, destination, passengerCount, tripType, travelDate);
                    AvailabilityResponse availResp = client.checkAvailability(availReq);

                    if (!availResp.isAvailable()) {
                        results.add(SimulationResult.failure(userId, "No seats available"));
                        return;
                    }

                    ReservationRequest resReq = new ReservationRequest(
                            tripType, 
                            availResp.getQuoteId(), 
                            origin, 
                            destination,
                            passengerCount, 
                            availResp.getTotalPrice());
                    ReservationResponse resResp = client.reserveTicket(resReq);

                    results.add(SimulationResult.success(userId, resResp.getReservationNumber(), resResp.getSeatNumbers()));
                } catch (Exception ex) {
                    results.add(SimulationResult.failure(userId, ex.getMessage()));
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        startSignal.countDown();
        doneLatch.await();
        executor.shutdown();

        printResults(results);// print the final output

    }

    private static void printResults(List<SimulationResult> results) {
        System.out.println();
        System.out.println("******** Results ********");
        System.out.println();
        for (SimulationResult r : results) {
            if (r.isSuccess()) {
                System.out.printf("User %-3d SUCCESS  reservation: %s  seats: %s%n",
                        r.getUserId(), r.getReservationNumber(), r.getSeatNumbers());
            } else {
                System.out.printf("User %-3d FAILED   reason: %s%n",
                        r.getUserId(), r.getMessage());
            }
        }

        long successes = results.stream().filter(SimulationResult::isSuccess).count();
        long failures  = results.size() - successes;
        System.out.println();
        System.out.println("******** Summary ******** ");
        System.out.println();
        System.out.println("Total  : " + results.size());
        System.out.println("Success: " + successes);
        System.out.println("Failed : " + failures);
    }
}