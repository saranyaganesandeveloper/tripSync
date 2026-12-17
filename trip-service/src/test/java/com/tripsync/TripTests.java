package com.tripsync;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.tripsync.repository.TripRepository;
import jakarta.persistence.EntityManager;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TripTests {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    @Autowired TripRepository trips;
    @Autowired EntityManager em;

    @Test void savesTripAndTravelers() throws Exception {
        mvc.perform(post("/api/trips/postTrip").contentType("application/json")
                .content(sample().toString())).andExpect(status().isOk());
        em.flush();
        em.clear();
        var saved = trips.findAll();
        assertThat(saved).hasSize(1);
        assertThat(saved.getFirst().getTravelers()).hasSize(3);
        assertThat(saved.getFirst().nights()).isEqualTo(5);
    }

    @Test void returnsTravelerCount() throws Exception {
        mvc.perform(post("/api/trips/postTrip").contentType("application/json")
                .content(sample().toString())).andExpect(status().isOk());
        em.flush();
        Long id = trips.findAll().getFirst().getId();
        em.clear();
        mvc.perform(get("/api/trips/gettravelercount").param("tripId", id.toString()))
                .andExpect(status().isOk()).andExpect(content().string("3"));
    }

    @Test void missingTripReturnsNotFound() throws Exception {
        mvc.perform(get("/api/trips/gettravelercount").param("tripId", "999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Trip with id 999999 was not found."))
                .andExpect(jsonPath("$.path").value("/api/trips/gettravelercount"));
    }

    @Test void missingTripDetailsReturnsStandardError() throws Exception {
        mvc.perform(get("/api/trips/gettravelerdetailsbyid/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.path").value("/api/trips/gettravelerdetailsbyid/999999"));
    }

    @Test void invalidDatesDoNotPersist() throws Exception {
        mvc.perform(post("/api/trips/postTrip").contentType("application/json")
                .content(sample().put("endDate", "2027-05-09").toString()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("End date must be after start date."))
                .andExpect(jsonPath("$.path").value("/api/trips/postTrip"));
        assertThat(trips.count()).isZero();
    }

    ObjectNode sample() throws Exception {
        return (ObjectNode) mapper.readTree(getClass().getResource("/trip.json"));
    }

    ResultActions preview(ObjectNode body) throws Exception {
        return mvc.perform(post("/api/trips/preview")
                .contentType("application/json").content(body.toString()));
    }

    @Test void validDraft() throws Exception {
        preview(sample()).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.nights").value(5))
                .andExpect(jsonPath("$.travelerCount").value(3));
        assertThat(trips.count()).isZero();
    }

    @Test void sameDay() throws Exception {
        preview(sample().put("endDate", "2027-05-10")).andExpect(status().isBadRequest());
    }

    @Test void zeroBudget() throws Exception {
        preview(sample().put("budget", 0)).andExpect(status().isBadRequest());
    }

    @Test void emptyGroup() throws Exception {
        var body = sample();
        body.putArray("travelers");
        preview(body).andExpect(status().isBadRequest());
    }

    @Test void blankName() throws Exception {
        var body = sample();
        ((ObjectNode) body.at("/travelers/0")).put("firstName", "");
        preview(body).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.path").value("/api/trips/preview"));
    }
}
