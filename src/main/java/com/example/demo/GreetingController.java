package com.example.demo;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GreetingController {

      private final GreetingService greetingService;

      public GreetingController(GreetingService greetingService) {
          this.greetingService = greetingService;
      }

      @GetMapping("/")
      public String home() {
          return "devops-demo is running (v2). Try /api/greet?name=Ram";
      }

      @GetMapping("/api/greet")
      public Map<String, String> greet(@RequestParam(name = "name", required = false) String name) {
          return Map.of("message", greetingService.greet(name));
      }
}
