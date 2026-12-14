package com.example.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class GreetingServiceTest {

      private final GreetingService service = new GreetingService();

      @Test
      void greetsByName() {
          assertEquals("Hello, Ram! Greetings from the DevOps pipeline.", service.greet("Ram"));
      }

      @Test
      void trimsTheName() {
          assertEquals("Hello, Ram! Greetings from the DevOps pipeline.", service.greet("          Ram   "));
      }

      @Test
      void usesDefaultForNull() {
          assertEquals("Hello, World! Greetings from the DevOps pipeline.", service.greet(null));
      }

      @Test
      void usesDefaultForBlank() {
          assertEquals("Hello, World! Greetings from the DevOps pipeline.", service.greet("            "));
      }
}
