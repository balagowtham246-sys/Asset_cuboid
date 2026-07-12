package com.assetflow.service;

import com.assetflow.entity.BookingEntity;
import com.assetflow.model.AssetFlowModels.*;
import com.assetflow.repository.BookingRepository;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BookingService {
  private final BookingRepository bookingRepository;

  public BookingService(BookingRepository bookingRepository) {
    this.bookingRepository = bookingRepository;
  }

  public Booking create(BookingRequest request) {
    if (!request.startsAt().isBefore(request.endsAt())) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Booking start must be before end.");
    }
    List<BookingEntity> existingBookings = bookingRepository.findByResourceIgnoreCaseAndStatusNot(request.resource(), BookingStatus.CANCELLED);
    Optional<BookingEntity> overlap = existingBookings.stream()
        .filter(existing -> request.startsAt().isBefore(existing.getEndsAt()) && request.endsAt().isAfter(existing.getStartsAt()))
        .findFirst();
    if (overlap.isPresent()) {
      BookingEntity b = overlap.get();
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Resource already booked from " + b.getStartsAt() + " to " + b.getEndsAt() + ".");
    }
    BookingEntity booking = new BookingEntity(null, request.resource(), request.owner(), request.startsAt(), request.endsAt(), BookingStatus.UPCOMING);
    booking = bookingRepository.save(booking);
    return publicBooking(booking);
  }

  public List<Booking> list(String resource) {
    List<BookingEntity> bookings;
    if (resource == null) {
      bookings = bookingRepository.findAll();
    } else {
      bookings = bookingRepository.findByResourceIgnoreCase(resource);
    }
    return bookings.stream()
        .map(this::publicBooking)
        .sorted(Comparator.comparing(Booking::startsAt))
        .toList();
  }

  public Booking cancel(long id) {
    BookingEntity booking = bookingRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found."));
    booking.setStatus(BookingStatus.CANCELLED);
    booking = bookingRepository.save(booking);
    return publicBooking(booking);
  }

  private Booking publicBooking(BookingEntity entity) {
    return new Booking(entity.getId(), entity.getResource(), entity.getOwner(), entity.getStartsAt(), entity.getEndsAt(), entity.getStatus());
  }
}
