package com.voltride.demo;

import com.voltride.domain.Booking;
import com.voltride.exception.BookingConflictException;
import com.voltride.repository.BookingRepository;
import com.voltride.repository.VehicleRepository;
import com.voltride.repository.impl.InMemoryBookingRepository;
import com.voltride.service.BookingService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class BookingLoadTestDemo {

    private static final int TOTAL_REQUESTS = 50;
    private static final int POOL_SIZE = 10;
    private static final String VEHICLE_ID = "SC-001";
    private static final long TIMEOUT_SECONDS = 10;

    private BookingLoadTestDemo() {
    }

    public static void run(VehicleRepository vehicleRepository) {

        if (vehicleRepository == null) {
            throw new IllegalArgumentException(
                    "Vehicle repository must not be null"
            );
        }

        // 1. Create isolated booking storage
        BookingRepository bookingRepository =
                new InMemoryBookingRepository();

        BookingService bookingService =
                new BookingService(
                        bookingRepository,
                        vehicleRepository
                );

        // 2. Define the common booking interval
        LocalDateTime startTime =
                LocalDateTime.of(2026, 12, 20, 10, 0);

        LocalDateTime endTime =
                LocalDateTime.of(2026, 12, 20, 12, 0);

        // 3. Create thread-safe counters
        AtomicInteger successfulBookings =
                new AtomicInteger(0);

        AtomicInteger conflictingBookings =
                new AtomicInteger(0);

        // 4. Create coordination latches
        CountDownLatch ready =
                new CountDownLatch(
                        Math.min(POOL_SIZE, TOTAL_REQUESTS)
                );

        CountDownLatch start =
                new CountDownLatch(1);

        // 5. Store submitted task references
        List<Future<?>> futures =
                new ArrayList<>(TOTAL_REQUESTS);

        // 6. Create the fixed thread pool
        ExecutorService executorService =
                Executors.newFixedThreadPool(POOL_SIZE);
        Throwable primaryFailure = null;

        try {

            // 7. Submit all booking requests
            for (int i = 1; i <= TOTAL_REQUESTS; i++) {

                String customerId =
                        String.format("CUST-%03d", i);

                Runnable bookingTask = createBookingTask(
                        bookingService,
                        customerId,
                        VEHICLE_ID,
                        startTime,
                        endTime,
                        ready,
                        start,
                        successfulBookings,
                        conflictingBookings
                );

                Future<?> future =
                        executorService.submit(bookingTask);

                futures.add(future);
            }

            // 8. Wait until the first workers are ready
            if (!ready.await(
                    TIMEOUT_SECONDS,
                    TimeUnit.SECONDS)) {

                throw new IllegalStateException(
                        "Workers did not become ready in time"
                );
            }

            // 9. Release waiting workers
            start.countDown();

            // 10. Stop accepting new tasks
            executorService.shutdown();

            // 11. Wait for tasks and inspect failures
            waitForTasks(futures);

        } catch (RejectedExecutionException e) {
            var failure = new IllegalStateException(
                    "Executor rejected a booking task", e
            );
            primaryFailure = failure;
            throw failure;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            var failure = new IllegalStateException(
                    "Booking load test was interrupted", e
            );
            primaryFailure = failure;
            throw failure;
        } catch (RuntimeException | Error e) {
            primaryFailure = e;
            throw e;
        } finally {
            try {
                shutdownExecutor(executorService, futures, primaryFailure != null);
            } catch (RuntimeException | Error cleanupFailure) {
                if (primaryFailure == null) {
                    throw cleanupFailure;
                }
                primaryFailure.addSuppressed(cleanupFailure);
            }
        }

        // 13. Retrieve persisted bookings
        List<Booking> persistedBookings =
                bookingRepository.findByVehicleId(VEHICLE_ID);

        // 14. Verify booking correctness
        validateResults(
                futures.size(),
                successfulBookings.get(),
                conflictingBookings.get(),
                persistedBookings,
                startTime,
                endTime,
                executorService.isTerminated()
        );

        // 15. Display final results
        printResults(
                futures.size(),
                successfulBookings.get(),
                conflictingBookings.get(),
                persistedBookings,
                executorService.isTerminated()
        );
    }

    private static Runnable createBookingTask(
            BookingService bookingService,
            String customerId,
            String vehicleId,
            LocalDateTime startTime,
            LocalDateTime endTime,
            CountDownLatch ready,
            CountDownLatch start,
            AtomicInteger successfulBookings,
            AtomicInteger conflictingBookings) {

        return () -> {

            try {

                // Notify that this worker is ready
                ready.countDown();

                // Wait for the common starting signal
                if (!start.await(
                        TIMEOUT_SECONDS,
                        TimeUnit.SECONDS)) {

                    throw new IllegalStateException(
                            "Start signal timed out for " + customerId
                    );
                }

                // Attempt to reserve the vehicle
                bookingService.createBooking(
                        customerId,
                        vehicleId,
                        startTime,
                        endTime
                );

                successfulBookings.incrementAndGet();

            } catch (BookingConflictException e) {

                conflictingBookings.incrementAndGet();

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();

                throw new IllegalStateException(
                        "Booking task interrupted for " + customerId,
                        e
                );
            }
        };
    }

    private static void waitForTasks(
            List<Future<?>> futures)
            throws InterruptedException {

        long deadline = System.nanoTime()
                + TimeUnit.SECONDS.toNanos(TIMEOUT_SECONDS);

        List<Throwable> failures = new ArrayList<>();

        for (Future<?> future : futures) {

            long remainingTime =
                    deadline - System.nanoTime();

            try {

                future.get(
                        Math.max(0L, remainingTime),
                        TimeUnit.NANOSECONDS
                );

            } catch (ExecutionException e) {

                failures.add(e.getCause());

            } catch (CancellationException e) {

                failures.add(e);

            } catch (TimeoutException e) {
                var timeout = new IllegalStateException(
                        "Booking tasks exceeded the timeout",
                        e
                );
                failures.forEach(timeout::addSuppressed);
                throw timeout;
            } catch (InterruptedException e) {
                failures.forEach(e::addSuppressed);
                throw e;
            }
        }

        if (!failures.isEmpty()) {

            IllegalStateException exception =
                    new IllegalStateException(
                            "Failed or cancelled booking tasks: "
                                    + failures.size()
                    );

            failures.forEach(exception::addSuppressed);

            throw exception;
        }
    }

    private static void shutdownExecutor(
            ExecutorService executorService,
            List<Future<?>> futures,
            boolean forceShutdown) {

        boolean alreadyInterrupted = Thread.interrupted();
        InterruptedException cleanupInterruption = null;

        try {
            if (!forceShutdown && !alreadyInterrupted) {
                try {
                    if (executorService.awaitTermination(
                            TIMEOUT_SECONDS,
                            TimeUnit.SECONDS)) {
                        return;
                    }
                } catch (InterruptedException e) {
                    cleanupInterruption = e;
                }
            }

            for (Future<?> future : futures) {
                if (!future.isDone()) {
                    future.cancel(true);
                }
            }
            executorService.shutdownNow();

            try {
                if (!executorService.awaitTermination(
                        TIMEOUT_SECONDS,
                        TimeUnit.SECONDS)) {
                    throw new IllegalStateException(
                            "Executor failed to terminate", cleanupInterruption
                    );
                }
            } catch (InterruptedException e) {
                if (cleanupInterruption != null) {
                    e.addSuppressed(cleanupInterruption);
                }
                cleanupInterruption = e;
            }

            if (cleanupInterruption != null) {
                throw new IllegalStateException(
                        "Interrupted during executor cleanup", cleanupInterruption
                );
            }
            if (!forceShutdown) {
                throw new IllegalStateException(
                        "Executor required forced shutdown"
                );
            }
        } finally {
            if (alreadyInterrupted || cleanupInterruption != null) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private static void validateResults(
            int submittedRequests,
            int successfulBookings,
            int conflictingBookings,
            List<Booking> persistedBookings,
            LocalDateTime startTime,
            LocalDateTime endTime,
            boolean executorTerminated) {

        if (submittedRequests != TOTAL_REQUESTS) {

            throw new IllegalStateException(
                    "Incorrect number of submitted requests"
            );
        }

        if (successfulBookings != 1) {

            throw new IllegalStateException(
                    "Expected exactly one successful booking"
            );
        }

        if (conflictingBookings != TOTAL_REQUESTS - 1) {

            throw new IllegalStateException(
                    "Unexpected number of booking conflicts"
            );
        }

        if (successfulBookings + conflictingBookings
                != TOTAL_REQUESTS) {

            throw new IllegalStateException(
                    "Some booking outcomes are missing"
            );
        }

        if (persistedBookings.size() != 1) {

            throw new IllegalStateException(
                    "Expected exactly one persisted booking"
            );
        }

        Booking booking = persistedBookings.getFirst();

        if (!VEHICLE_ID.equals(booking.vehicleId())
                || !startTime.equals(booking.startTime())
                || !endTime.equals(booking.endTime())) {

            throw new IllegalStateException(
                    "Persisted booking details are incorrect"
            );
        }

        if (!executorTerminated) {

            throw new IllegalStateException(
                    "Executor has not terminated"
            );
        }
    }

    private static void printResults(
            int submittedRequests,
            int successfulBookings,
            int conflictingBookings,
            List<Booking> persistedBookings,
            boolean executorTerminated) {

        System.out.println();
        System.out.println("========================================");
        System.out.println("    VOLTRIDE BOOKING LOAD TEST");
        System.out.println("========================================");

        System.out.println(
                "Vehicle ID          : " + VEHICLE_ID
        );

        System.out.println(
                "Total requests      : " + submittedRequests
        );

        System.out.println(
                "Thread pool size    : " + POOL_SIZE
        );

        System.out.println(
                "Successful bookings : " + successfulBookings
        );

        System.out.println(
                "Booking conflicts   : " + conflictingBookings
        );

        System.out.println(
                "Unexpected failures : 0"
        );

        System.out.println(
                "Persisted bookings  : " + persistedBookings.size()
        );

        System.out.println(
                "Winning customer    : "
                        + persistedBookings.getFirst().customerId()
        );

        System.out.println(
                "Executor terminated : " + executorTerminated
        );

        System.out.println("----------------------------------------");
        System.out.println("TEST RESULT         : PASSED");
        System.out.println("========================================");
    }
}
