package com.assetflow.controller;

import com.assetflow.model.AssetFlowModels.*;
import com.assetflow.service.UserService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AuthController {
  private final UserService userService;

  public AuthController(UserService userService) {
    this.userService = userService;
  }

  @PostMapping("/auth/signup")
  @ResponseStatus(HttpStatus.CREATED)
  public Employee signup(@Valid @RequestBody SignupRequest request) {
    return userService.signup(request);
  }

  @PostMapping("/auth/login")
  public LoginResponse login(@Valid @RequestBody LoginRequest request) {
    return userService.login(request);
  }

  @GetMapping("/employees")
  public List<Employee> employees() {
    return userService.listEmployees();
  }

  @PostMapping("/employees/{id}/promote")
  public Employee promote(@PathVariable("id") long id, @Valid @RequestBody PromoteRequest request) {
    return userService.promote(id, request);
  }

  @GetMapping("/sidebar")
  public List<String> sidebar(@RequestParam(name = "role") Role role) {
    return userService.sidebar(role);
  }
}
