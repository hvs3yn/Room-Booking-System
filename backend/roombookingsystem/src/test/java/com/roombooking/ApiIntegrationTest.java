package com.roombooking;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

/**
 * These tests commit real rows. The H2 test database outlives each Spring context
 * (DB_CLOSE_DELAY=-1), so both tables are emptied after every test to keep the
 * repository tests that run later isolated.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@Sql(statements = {"DELETE FROM bookings", "DELETE FROM rooms"},
        executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
class ApiIntegrationTest {

    @TestConfiguration
    static class FixedClockConfig {

        @Bean
        @Primary
        Clock testClock() {
            return Clock.fixed(Instant.parse("2030-01-15T06:00:00Z"), ZoneOffset.UTC);
        }
    }

    @Autowired
    private MockMvc mockMvc;


    @Test
    @DisplayName("Full booking flow works end to end")
    void bookingFlow_worksEndToEnd() throws Exception {
        long roomA = createRoom("A-101", 20);
        long roomB = createRoom("B-201", 40);

        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(roomA, "Aydan", "Study", "2030-12-01", "10:00", "11:30")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.roomName").value("A-101"));

        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(roomA, "Onur", "Overlap", "2030-12-01", "11:00", "12:00")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error.code").value("BOOKING_CONFLICT"));

        long bookingId = createBooking(roomA, "Mehdi", "Next", "2030-12-01", "11:30", "12:30");

        mockMvc.perform(get("/api/rooms/free")
                        .param("date", "2030-12-01")
                        .param("startTime", "10:30")
                        .param("endTime", "11:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("B-201"));

        mockMvc.perform(get("/api/rooms/free")
                        .param("date", "2030-12-01")
                        .param("startTime", "10:30")
                        .param("endTime", "11:00")
                        .param("minCapacity", "50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(delete("/api/bookings/{id}", bookingId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/rooms/free")
                        .param("date", "2030-12-01")
                        .param("startTime", "11:30")
                        .param("endTime", "12:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        mockMvc.perform(delete("/api/rooms/{id}", roomA))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error.code").value("ROOM_IN_USE"));

        mockMvc.perform(get("/api/bookings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].roomName").value("A-101"));

        mockMvc.perform(delete("/api/bookings/{id}", bookingIdByRoom(roomA)))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/rooms/{id}", roomA))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/rooms/{id}", roomB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("B-201"));
    }

    @Test
    @DisplayName("GET /api/health returns ok")
    void health_returnsOk() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ok"));
    }

    private long createRoom(String name, int capacity) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + name + "\",\"capacity\":" + capacity + "}"))
                .andExpect(status().isCreated())
                .andReturn();
        return readId(result);
    }

    private long createBooking(long roomId, String bookedBy, String purpose,
                               String date, String start, String end) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(roomId, bookedBy, purpose, date, start, end)))
                .andExpect(status().isCreated())
                .andReturn();
        return readId(result);
    }

    private long bookingIdByRoom(long roomId) throws Exception {
        MvcResult result = mockMvc.perform(get("/api/bookings").param("roomId", String.valueOf(roomId)))
                .andExpect(status().isOk())
                .andReturn();
        Number id = JsonPath.read(result.getResponse().getContentAsString(), "$[0].id");
        return id.longValue();
    }

    private String bookingJson(long roomId, String bookedBy, String purpose,
                               String date, String start, String end) {
        return "{\"roomId\":" + roomId
                + ",\"bookedBy\":\"" + bookedBy + "\""
                + ",\"purpose\":\"" + purpose + "\""
                + ",\"date\":\"" + date + "\""
                + ",\"startTime\":\"" + start + "\""
                + ",\"endTime\":\"" + end + "\"}";
    }

    private long readId(MvcResult result) throws Exception {
        Number id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        return id.longValue();
    }
}
