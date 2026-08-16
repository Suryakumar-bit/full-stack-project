package com.campus.complaint;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ComplaintApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static final AtomicInteger COUNTER = new AtomicInteger();

    private String registerStudent() throws Exception {
        int n = COUNTER.incrementAndGet();
        Map<String, String> body = Map.of(
                "name", "Test Student " + n,
                "email", "student" + n + "@campus.edu",
                "password", "Student@123",
                "studentId", "CS2024" + String.format("%04d", n),
                "department", "Computer Science",
                "year", "2nd Year");
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString())
                .get("token").asText();
    }

    private String login(String email, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("email", email, "password", password))))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString())
                .get("token").asText();
    }

    @Test
    void contextLoads() {
        assertThat(mockMvc).isNotNull();
    }

    @Test
    void studentCanCreateAndListComplaints() throws Exception {
        String token = registerStudent();
        Map<String, Object> request = Map.of(
                "title", "Broken fan in Lab 3",
                "description", "The ceiling fan is not working.",
                "location", "Lab 3",
                "priority", "MEDIUM",
                "categoryId", 1);

        MvcResult created = mockMvc.perform(multipart("/api/complaints")
                        .file(new MockMultipartFile("complaint", "", "application/json",
                                objectMapper.writeValueAsBytes(request)))
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.complaintNo").value("CMP-2026-00001"))
                .andExpect(jsonPath("$.status").value("SUBMITTED"))
                .andReturn();

        Long id = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/complaints/my")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1));

        mockMvc.perform(get("/api/complaints/" + id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Broken fan in Lab 3"));

        // A student cannot view another student's complaint list stats via dashboard
        mockMvc.perform(get("/api/student/dashboard")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1));
    }

    @Test
    void unauthenticatedRequestsAreRejected() throws Exception {
        mockMvc.perform(get("/api/student/dashboard"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void adminCanLoginAndViewDashboardAndAnalytics() throws Exception {
        String token = login("admin@campus.edu", "Admin@123");

        mockMvc.perform(get("/api/admin/dashboard")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").isNumber());

        mockMvc.perform(get("/api/admin/analytics")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalComplaints").isNumber());
    }

    @Test
    void fullWorkflowAssignAndResolve() throws Exception {
        String studentToken = registerStudent();

        Map<String, Object> request = Map.of(
                "title", "WiFi down in Hostel C",
                "description", "No internet in hostel.",
                "location", "Hostel C",
                "priority", "HIGH",
                "categoryId", 3);
        MvcResult created = mockMvc.perform(multipart("/api/complaints")
                        .file(new MockMultipartFile("complaint", "", "application/json",
                                objectMapper.writeValueAsBytes(request)))
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isCreated())
                .andReturn();
        Long complaintId = objectMapper.readTree(created.getResponse().getContentAsString())
                .get("id").asLong();

        String adminToken = login("admin@campus.edu", "Admin@123");

        Map<String, Object> staffCreate = Map.of(
                "name", "New Technician",
                "email", "tech" + COUNTER.incrementAndGet() + "@campus.edu",
                "password", "Tech@123",
                "departmentId", 2,
                "designation", "Support");
        MvcResult staffResult = mockMvc.perform(post("/api/admin/staff")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(staffCreate))
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode staffJson = objectMapper.readTree(staffResult.getResponse().getContentAsString());
        long staffId = staffJson.get("id").asLong();
        String staffEmail = staffJson.get("email").asText();

        mockMvc.perform(put("/api/admin/complaints/" + complaintId + "/assign")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("staffId", staffId)))
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ASSIGNED"));

        String staffToken = login(staffEmail, "Tech@123");

        mockMvc.perform(put("/api/staff/complaints/" + complaintId + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("toStatus", "IN_PROGRESS")))
                        .header("Authorization", "Bearer " + staffToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        mockMvc.perform(put("/api/staff/complaints/" + complaintId + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("toStatus", "RESOLVED", "comment", "Replaced router")))
                        .header("Authorization", "Bearer " + staffToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED"));

        // Student feedback is allowed while the complaint is RESOLVED
        mockMvc.perform(post("/api/complaints/" + complaintId + "/feedback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("rating", 5, "comment", "Great")))
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk());

        // Duplicate feedback is rejected
        mockMvc.perform(post("/api/complaints/" + complaintId + "/feedback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("rating", 3)))
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isBadRequest());

        // Staff can then close it
        mockMvc.perform(put("/api/staff/complaints/" + complaintId + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("toStatus", "CLOSED", "comment", "")))
                        .header("Authorization", "Bearer " + staffToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED"));
    }
}
