package com.voltride.demo;

import com.voltride.common.BookingStatus;
import com.voltride.domain.Booking;
import com.voltride.exception.BookingConflictException;
import com.voltride.repository.BookingRepository;
import com.voltride.service.BookingService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public class ConcurrentBookingDemo {

    public static void run(BookingService bookingService, BookingRepository bookingRepository) {

        // Concurrent booking demonstration
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        AtomicInteger successfulBookings = new AtomicInteger(0);

        AtomicInteger conflictingBookings = new AtomicInteger(0);

        Booking bookingA = new Booking(UUID.randomUUID(), "CUST-001", "SC-001", LocalDateTime.of(2026, 12, 20, 10, 0), LocalDateTime.of(2026, 12, 20, 12, 0), BookingStatus.CONFIRMED);

        Booking bookingB = new Booking(UUID.randomUUID(), "CUST-002", "SC-001", LocalDateTime.of(2026, 12, 20, 11, 0), LocalDateTime.of(2026, 12, 20, 13, 0), BookingStatus.CONFIRMED);

        Runnable taskA = createBookingTask(bookingService, bookingA.customerId(), bookingA.vehicleId(), bookingA.startTime(), bookingA.endTime(), ready, start, successfulBookings, conflictingBookings);

        Runnable taskB = createBookingTask(bookingService, bookingB.customerId(), bookingB.vehicleId(), bookingB.startTime(), bookingB.endTime(), ready, start, successfulBookings, conflictingBookings);

        Thread threadA = new Thread(taskA, "Customer-A");
        Thread threadB = new Thread(taskB, "Customer-B");

        AtomicReference<Throwable> workerFailure = new AtomicReference<>();

        Thread.UncaughtExceptionHandler handler = (thread, error) -> workerFailure.compareAndSet(null, error);

        threadA.setUncaughtExceptionHandler(handler);
        threadB.setUncaughtExceptionHandler(handler);

        threadA.start();
        threadB.start();
        try {
            if (!ready.await(5, TimeUnit.SECONDS)) {
                threadA.interrupt();
                threadB.interrupt();

                throw new IllegalStateException("Booking threads failed to become ready");
            }

            start.countDown();
            threadA.join(6000);
            threadB.join(6000);

            if (threadA.isAlive() || threadB.isAlive()) {
                threadA.interrupt();
                threadB.interrupt();

                throw new IllegalStateException("Booking threads failed to complete");
            }

        } catch (InterruptedException e) {
            threadA.interrupt();
            threadB.interrupt();
            Thread.currentThread().interrupt();

            throw new IllegalStateException("Main thread interrupted", e);
        }

        if (workerFailure.get() != null) {
            throw new IllegalStateException("Booking demonstration failed", workerFailure.get());
        }
        List<Booking> storedBookings = bookingRepository.findByVehicleId("SC-001");

        if (successfulBookings.get() != 1 || conflictingBookings.get() != 1 || storedBookings.size() != 1) {

            throw new IllegalStateException("Concurrency verification failed");
        }
        System.out.println("\n========== RESULT ==========");

        System.out.println("Successful bookings: " + successfulBookings.get());

        System.out.println("Conflicting bookings: " + conflictingBookings.get());

        System.out.println("Total stored bookings: " + storedBookings.size());

        System.out.println("DOUBLE BOOKING PREVENTED SUCCESSFULLY");

    }

    private static Runnable createBookingTask(BookingService bookingService, String customerId, String vehicleId, LocalDateTime startTime, LocalDateTime endTime, CountDownLatch ready, CountDownLatch start, AtomicInteger successfulBookings, AtomicInteger conflictingBookings) {
        return () -> {
            ready.countDown();

            try {
                if (!start.await(5, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("Timed out waiting to start booking");
                }

                // Execute booking request
                try {
                    Booking booking = bookingService.createBooking(customerId, vehicleId, startTime, endTime);
                    successfulBookings.incrementAndGet();
                    System.out.println(Thread.currentThread().getName() + ": Booking confirmed: " + booking.bookingId());
                } catch (BookingConflictException e) {
                    conflictingBookings.incrementAndGet();
                    System.out.println(Thread.currentThread().getName() + ": Booking rejected: " + e.getMessage());
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();

                throw new IllegalStateException("Booking thread interrupted", e);
            }
        };
    }
}