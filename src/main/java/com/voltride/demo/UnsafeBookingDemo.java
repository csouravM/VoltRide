package com.voltride.demo;

import com.voltride.common.BookingStatus;
import com.voltride.domain.Booking;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

public class UnsafeBookingDemo {
    /*
    *
        Create a shared booking collection

        Create a CountDownLatch with count 2

        Create two customer booking tasks

        Each task:

            Check whether an overlapping booking exists

            Store the availability result locally

            Decrease latch count

            Wait until both checks are completed

            If the previously checked result was available:
                Add the booking to the collection

        Start both threads

        Wait for both threads to finish

        Verify the final number of bookings

        Verify that the two bookings overlap
    * */
    public static void main(String[] args) {

        List<Booking> bookings = new CopyOnWriteArrayList<>();
        CountDownLatch latch = new CountDownLatch(2);

        Booking bookingA = new Booking(UUID.randomUUID(), "CUST-001", "SC-001", LocalDateTime.of(2026, 12, 20, 10, 0), LocalDateTime.of(2026, 12, 20, 12, 0), BookingStatus.CONFIRMED);

        Booking bookingB = new Booking(UUID.randomUUID(), "CUST-002", "SC-001", LocalDateTime.of(2026, 12, 20, 11, 0), LocalDateTime.of(2026, 12, 20, 13, 0), BookingStatus.CONFIRMED);

        Runnable taskA = createBookingTask(
                bookingA, bookings, latch
        );

        Runnable taskB = createBookingTask(
                bookingB, bookings, latch
        );

        Thread threadA = new Thread(taskA, "Customer-A");
        Thread threadB = new Thread(taskB, "Customer-B");
        AtomicReference<Throwable> workerFailure =
                new AtomicReference<>();

        Thread.UncaughtExceptionHandler handler =
                (thread, error) ->
                        workerFailure.compareAndSet(null, error);

        threadA.setUncaughtExceptionHandler(handler);
        threadB.setUncaughtExceptionHandler(handler);

        threadA.start();
        threadB.start();

        try {
            threadA.join(6000);
            threadB.join(6000);

            if (threadA.isAlive() || threadB.isAlive()) {
                threadA.interrupt();
                threadB.interrupt();

                throw new IllegalStateException(
                        "Booking threads failed to complete"
                );
            }

        } catch (InterruptedException e) {
            threadA.interrupt();
            threadB.interrupt();
            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                    "Main thread interrupted", e
            );
        }

        if (workerFailure.get() != null) {
            throw new IllegalStateException("Booking demonstration failed", workerFailure.get());
        }

        System.out.println("\n========== RESULT ==========");

        System.out.println(
                "Total persisted bookings: " + bookings.size()
        );

        if (bookings.size() != 2) {
            throw new IllegalStateException(
                    "Expected exactly two bookings for race reproduction"
            );
        }

        Booking first = bookings.get(0);
        Booking second = bookings.get(1);

        boolean overlapping =
                first.vehicleId().equals(second.vehicleId())
                        && first.overlaps(
                        second.startTime(),
                        second.endTime()
                );

        System.out.println("Overlapping bookings: " + overlapping);

        if (!overlapping) {
            throw new IllegalStateException(
                    "Expected overlapping bookings"
            );
        }

        System.out.println("RACE CONDITION REPRODUCED SUCCESSFULLY");
    }

    public static Runnable createBookingTask(Booking requestedBooking, List<Booking> bookings, CountDownLatch latch) {
        return () -> {
            boolean available = bookings.stream().noneMatch(existingBooking -> existingBooking.vehicleId().equals(requestedBooking.vehicleId()) && existingBooking.overlaps(requestedBooking.startTime(), requestedBooking.endTime()));
            System.out.println(Thread.currentThread().getName() + ": Available = " + available);
            latch.countDown();
            try {
                if (!latch.await(5, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("Timed out waiting for other booking request");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Booking task interrupted", e);
            }

            if (available) {
                bookings.add(requestedBooking);

                System.out.println(Thread.currentThread().getName() + ": Booking confirmed");
            }
        };
    }
}


