# Bus Ticket Booker REST Client

A concurrent REST client simulator that tests the Bus Ticket Booker API by launching multiple users simultaneously to check availability and reserve seats.

---

## Prerequisites

- Java 17
- Maven 3.6+
- Bus Ticket Booker REST server running on `http://localhost:8080`

---

## Build

```bash
mvn clean package
```

This produces a self-contained fat JAR at:

```
target/bus-ticket-booker-client-1.0-SNAPSHOT.jar
```

---

## Run

```bash
java -jar target/bus-ticket-booker-client-1.0-SNAPSHOT.jar <n> <origin> <destination> <passengerCount> <tripType> <travelDate>
```

| Argument         | Description                                      | Example        |
|------------------|--------------------------------------------------|----------------|
| `n`              | Number of concurrent users to simulate          | `10`           |
| `origin`         | Departure location (`A`, `B`, or `C`)           | `A`            |
| `destination`    | Arrival location (`B`, `C`, or `D`)             | `D`            |
| `passengerCount` | Number of seats each user wants to book         | `1`            |
| `tripType`       | `FORWARD` (A→D) or `RETURN` (D→A)              | `FORWARD`      |
| `travelDate`     | Travel date in `YYYY-MM-DD` format              | `2026-06-01`   |

### Example

```bash
java -jar target/bus-ticket-booker-client-1.0-SNAPSHOT.jar 10 A D 1 FORWARD 2026-06-01
```

This simulates 10 users simultaneously trying to book 1 seat each from A to D on 2026-06-01.

---

## How It Works

1. All `n` threads are created and blocked on a `CountDownLatch` start signal.
2. The latch is released at once, so all threads hit the server simultaneously.
3. Each thread calls `POST /availability`,if seats are available it proceeds to `POST /reserve`.
4. Results are collected in a thread-safe list and printed after all threads finish.

### Sample Output

```
--- Results ---
User 1   SUCCESS  reservation: RES-0042  seats: [3A, 3B]
User 2   FAILED   reason: Reservation failed [409]: No seats available
User 3   SUCCESS  reservation: RES-0043  seats: [4A, 4B]
--- Summary ---
Total  : 10
Success: 7
Failed : 3
```

---

