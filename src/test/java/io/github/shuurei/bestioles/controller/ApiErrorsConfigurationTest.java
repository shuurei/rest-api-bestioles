package io.github.shuurei.bestioles.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.mvc.problemdetails.enabled=false")
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiErrorsConfigurationTest {
    private final MockMvc mvc;

    @Autowired
    public ApiErrorsConfigurationTest(MockMvc mvc) {
        this.mvc = mvc;
    }

    @Test
    void shouldStillReturnProblemDetailsWhenAutoConfigurationIsDisabled() throws Exception {
        mvc.perform(get("/api/animals/99"))
            .andExpect(status().isNotFound())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));

        mvc.perform(post("/api/animals").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"\",\"sex\":null,\"speciesId\":1}"))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.errors.name").exists());
    }
}
