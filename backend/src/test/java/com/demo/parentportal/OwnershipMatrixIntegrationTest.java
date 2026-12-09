package com.demo.parentportal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class OwnershipMatrixIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String login(String username, String password) throws Exception {
        String body = String.format("{\"username\":\"%s\",\"password\":\"%s\",\"tenantSlug\":\"die\"}", username, password);
        MvcResult res = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode json = objectMapper.readTree(res.getResponse().getContentAsString());
        return json.get("token").asText();
    }

    @Test
    void studentOwnershipAndIsolation_enforced() throws Exception {
        String stuToken = login("stu_1DM24CS001", "Student@123");
        mockMvc.perform(get("/api/v1/student/bunk-calculator").header("Authorization", "Bearer " + stuToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/parent/dashboard").header("Authorization", "Bearer " + stuToken))
                .andExpect(status().isOk());
        // Cross-student access must be 403
        mockMvc.perform(get("/api/v1/parent/dashboard?studentId=2").header("Authorization", "Bearer " + stuToken))
                .andExpect(status().isForbidden());
        // Staff & Admin routes must be 403
        mockMvc.perform(get("/api/v1/staff/dashboard").header("Authorization", "Bearer " + stuToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/admin/stats").header("Authorization", "Bearer " + stuToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void parentSiblingAndIsolation_enforced() throws Exception {
        String parentToken = login("1DM24CS001", "2005-04-15");
        mockMvc.perform(get("/api/v1/parent/dashboard").header("Authorization", "Bearer " + parentToken))
                .andExpect(status().isOk());
        // Sibling (studentId=2) allowed
        mockMvc.perform(get("/api/v1/parent/dashboard?studentId=2").header("Authorization", "Bearer " + parentToken))
                .andExpect(status().isOk());
        // Unlinked student (studentId=3) must be 403
        mockMvc.perform(get("/api/v1/parent/dashboard?studentId=3").header("Authorization", "Bearer " + parentToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/staff/dashboard").header("Authorization", "Bearer " + parentToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void facultyProctorHodAdminMatrix_enforced() throws Exception {
        String facToken = login("faculty_cse", "Admin@123");
        mockMvc.perform(get("/api/v1/staff/dashboard").header("Authorization", "Bearer " + facToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/staff/subjects/1/roster").header("Authorization", "Bearer " + facToken))
                .andExpect(status().isOk());
        // Unassigned subject (id=4) must be 403
        mockMvc.perform(get("/api/v1/staff/subjects/4/roster").header("Authorization", "Bearer " + facToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/admin/stats").header("Authorization", "Bearer " + facToken))
                .andExpect(status().isForbidden());

        String procToken = login("proctor_cse", "Admin@123");
        mockMvc.perform(get("/api/v1/staff/mentees").header("Authorization", "Bearer " + procToken))
                .andExpect(status().isOk());

        String hodToken = login("hod_cse", "Admin@123");
        mockMvc.perform(get("/api/v1/admin/stats").header("Authorization", "Bearer " + hodToken))
                .andExpect(status().isOk());
    }

    @Test
    void nieMysuruBranding_noOldPlaceholderInConfigApi() throws Exception {
        mockMvc.perform(get("/api/v1/tenant/config?slug=die"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("The National Institute of Engineering, Mysuru")))
                .andExpect(content().string(not(containsString("Demo Institute of Engineering"))));
    }
}
