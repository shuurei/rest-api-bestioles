package io.github.shuurei.bestioles.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.info.BuildProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DeploymentEndpointsTest {
    @Autowired
    private MockMvc mvc;

    @Autowired
    private BuildProperties build;

    @Test
    void shouldExposeHealthyDatabaseAndApplication() throws Exception {
        mvc.perform(get("/health"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void shouldExposeVersionOfTheBuiltJar() throws Exception {
        mvc.perform(get("/version"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.version").value(build.getVersion()));
    }
}
