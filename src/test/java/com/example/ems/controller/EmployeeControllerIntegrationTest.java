package com.example.ems.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EmployeeControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldCreateAndFetchEmployee() throws Exception {
        String departmentBody = objectMapper.writeValueAsString(Map.of(
                "name", "Engineering",
                "description", "Product development team"
        ));

        String departmentResponse = mockMvc.perform(post("/api/v1/departments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(departmentBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long departmentId = objectMapper.readTree(departmentResponse).get("id").asLong();

        String employeeBody = objectMapper.writeValueAsString(Map.of(
                "firstName", "Alice",
                "lastName", "Johnson",
                "email", "alice.johnson@example.com",
                "phoneNumber", "+1-202-555-0101",
                "jobTitle", "Software Engineer",
                "salary", BigDecimal.valueOf(85000),
                "hireDate", LocalDate.now().minusDays(1),
                "status", "ACTIVE",
                "departmentId", departmentId
        ));

        String employeeResponse = mockMvc.perform(post("/api/v1/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(employeeBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.department.id").value(departmentId))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long employeeId = objectMapper.readTree(employeeResponse).get("id").asLong();

        mockMvc.perform(get("/api/v1/employees/{id}", employeeId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("alice.johnson@example.com"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }
}
