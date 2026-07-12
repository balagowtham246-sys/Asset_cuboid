package com.assetflow.controller;

import com.assetflow.model.AssetFlowModels.*;
import com.assetflow.service.BookingService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {
  private final BookingService bookingService;

  public BookingController(BookingService bookingService) {
    this.bookingService = bookingService;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public Booking create(@Valid @RequestBody BookingRequest request) {
    return bookingService.create(request);
  }

  @GetMapping
  public List<Booking> list(@RequestParam(name = "resource", required = false) String resource) {
    return bookingService.list(resource);
  }

  @PatchMapping("/{id}/cancel")
  public Booking cancel(@PathVariable("id") long id) {
    return bookingService.cancel(id);
  }
}
