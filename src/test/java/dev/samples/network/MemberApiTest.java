package dev.samples.network;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Autowired;
import static org.junit.jupiter.api.Assertions.*;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc
@SpringBootTest(properties="spring.datasource.url=jdbc:h2:mem:network;DB_CLOSE_DELAY=-1")
class MemberApiTest {
    @Autowired MockMvc api;

    @Autowired MemberApi service;

    @Test void matchOnlyOppositeAndOpenRequests() {
        service.publish("factory",new MemberApi.Draft("lin","need","打样","需做机壳样件"));
        var first = service.board("factory","").listings().get(0);
        assertEquals(1,first.matches().size());
        assertEquals("yu",first.matches().get(0).member());
        service.close("factory",first.item().id(),"lin");
        assertTrue(service.board("factory","").listings().stream().allMatch(m -> m.matches().isEmpty()));
    }

    @Test void rejectWrongGroupAndAuthor() throws Exception {
        api.perform(post("/api/factory/listings/-2/close?member=yu")).andExpect(status().isConflict());
        api.perform(post("/api/tour/listings/-2/close?member=lin")).andExpect(status().isConflict());
        api.perform(post("/api/factory/listings").contentType("application/json")
            .content("{\"member\":\"shan\",\"kind\":\"offer\",\"topic\":\"打样\",\"body\":\"test\"}"))
            .andExpect(status().isForbidden());
    }

    @Test void categoriesAndSearch() throws Exception {
        api.perform(get("/api/tour/board?q=民宿")).andExpect(jsonPath("$.directory[0].id").value("shan"));
        api.perform(get("/api/alumni/board?q=民宿")).andExpect(jsonPath("$.directory.length()").value(0));
        api.perform(post("/api/alumni/listings").contentType("application/json")
            .content("{\"member\":\"lin\",\"kind\":\"need\",\"topic\":\"研学\",\"body\":\"test\"}"))
            .andExpect(status().isBadRequest());
    }
}
