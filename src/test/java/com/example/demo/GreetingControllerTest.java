package com.example.demo;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(GreetingController.class)
@Import(GreetingService.class)
class GreetingControllerTest {

      private final MockMvc mockMvc;

      @Autowired
      GreetingControllerTest(MockMvc mockMvc) {
          this.mockMvc = mockMvc;
      }

      @Test
      void homeReturnsStatusText() throws Exception {
          mockMvc.perform(get("/"))
                  .andExpect(status().isOk())
                  .andExpect(content().string(containsString("devops-demo is running")));
      }

      @Test
      void greetReturnsJsonMessage() throws Exception {
          mockMvc.perform(get("/api/greet").param("name", "Ram"))
                  .andExpect(status().isOk())
                  .andExpect(jsonPath("$.message").value("Hello, Ram! Greetings from the DevOps pipeline."));
      }

      @Test
      void greetDefaultsToWorld() throws Exception {
          mockMvc.perform(get("/api/greet"))
                  .andExpect(status().isOk())
                  .andExpect(jsonPath("$.message").value("Hello, World! Greetings from the DevOps pipeline."));
      }
}
