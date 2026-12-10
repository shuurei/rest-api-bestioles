package io.github.shuurei.bestioles.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ApiControllerTest {
    private final MockMvc mvc;
    private final JdbcTemplate jdbc;

    @Autowired
    public ApiControllerTest(
        MockMvc mvc,
        JdbcTemplate jdbc
    ) {
        this.mvc = mvc;
        this.jdbc = jdbc;
    }

    @Test
    void shouldFindAnimalWithoutExposingEntity() throws Exception {
        mvc.perform(get("/api/animals/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Rex"))
            .andExpect(jsonPath("$.species").value("Dog"))
            .andExpect(jsonPath("$.sex").value("M"));
    }

    @Test
    void shouldListAnimalsSortedByNameAndPaginate() throws Exception {
        mvc.perform(get("/api/animals").param("page", "0").param("size", "2"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content", hasSize(2)))
            .andExpect(jsonPath("$.content[0].name").value("Caramel"))
            .andExpect(jsonPath("$.content[1].name").value("Mia"));
    }

    @Test
    void shouldListSpeciesSortedByCommonName() throws Exception {
        mvc.perform(get("/api/species"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[*].commonName", contains("Cat", "Dog", "Rabbit")))
            .andExpect(jsonPath("$[0].latinName").value("Felis silvestris catus"));
    }

    @Test
    void shouldCreateAnimalWithLocation() throws Exception {
        mvc.perform(post("/api/animals").contentType(MediaType.APPLICATION_JSON)
            .content("""
                  {"name":"Filou","sex":"M","color":"Gray","speciesId":2}
             """))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", matchesPattern("http://localhost/api/animals/\\d+")))
            .andExpect(jsonPath("$.id").isNumber())
            .andExpect(jsonPath("$.name").value("Filou"))
            .andExpect(jsonPath("$.species").value("Dog"));

        assertThat(jdbc.queryForObject("select count(*) from animal where name = 'Filou'", Integer.class)).isEqualTo(1);
    }

    @Test
    void shouldUpdateManagedAnimalWithoutLosingVaccination() throws Exception {
        jdbc.update("update animal set vaccine = '2026-01-01' where id = 3");
        mvc.perform(put("/api/animals/3").contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"name":"Caramel II","sex":"F","color":"White","speciesId":1}
            """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.species").value("Cat"));

        entityManager.flush();

        assertThat(jdbc.queryForObject("select name from animal where id = 3", String.class)).isEqualTo("Caramel II");
        assertThat(jdbc.queryForObject("select vaccine::text from animal where id = 3", String.class)).isEqualTo("2026-01-01");
    }

    @Autowired
    private jakarta.persistence.EntityManager entityManager;

    @Test
    void shouldDeleteUnadoptedAnimalWithoutBody() throws Exception {
        mvc.perform(delete("/api/animals/3"))
            .andExpect(status().isNoContent())
            .andExpect(content().string(""));

        entityManager.flush();

        assertThat(jdbc.queryForObject("select count(*) from animal where id = 3", Integer.class)).isZero();
    }

    @Test
    void shouldRejectDeletionOfAdoptedAnimalBeforeWriting() throws Exception {
        mvc.perform(delete("/api/animals/1"))
            .andExpect(status().isConflict())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.title").value("Animal adopted"))
            .andExpect(jsonPath("$.detail", containsString("Rex")));

        assertThat(jdbc.queryForObject("select count(*) from animal where id = 1", Integer.class)).isEqualTo(1);
        assertThat(jdbc.queryForObject("select count(*) from adoption where animal_id = 1", Integer.class)).isEqualTo(1);
    }

    @Test
    void shouldReturnNotFoundForEveryMissingAnimalOperation() throws Exception {
        mvc.perform(get("/api/animals/99"))
            .andExpect(status().isNotFound())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.title").value("Animal not found"))
            .andExpect(jsonPath("$.type", endsWith("/animal-not-found")));

        mvc.perform(delete("/api/animals/99")).andExpect(status().isNotFound());
        mvc.perform(put("/api/animals/99").contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"name":"Zed","sex":"M","speciesId":1}
            """))
            .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectUnknownSpeciesForCreationAndUpdate() throws Exception {
        String form = """
                 {"name":"Zed","sex":"M","speciesId":99}
            """;

        mvc.perform(post("/api/animals").contentType(MediaType.APPLICATION_JSON).content(form))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.title").value("Species not found"));

        mvc.perform(put("/api/animals/3").contentType(MediaType.APPLICATION_JSON).content(form)).andExpect(status().isNotFound());

        assertThat(jdbc.queryForObject("select name from animal where id = 3", String.class)).isEqualTo("Caramel");
    }

    @Test
    void shouldValidateAnimalFieldsInEnglishAndFrench() throws Exception {
        String form = """
                {"name":"","sex":null,"speciesId":1}
            """;

        mvc.perform(post("/api/animals").header("Accept-Language", "en").contentType(MediaType.APPLICATION_JSON).content(form))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.title").value("Invalid data"))
            .andExpect(jsonPath("$.errors.name").value("must not be blank"))
            .andExpect(jsonPath("$.errors.sex").value("must not be null"));

        mvc.perform(post("/api/animals").header("Accept-Language", "fr").contentType(MediaType.APPLICATION_JSON).content(form))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errors.name").value("ne doit pas être vide"))
            .andExpect(jsonPath("$.errors.sex").value("ne doit pas être nul"));

        mvc.perform(post("/api/animals").contentType(MediaType.APPLICATION_JSON).content(form))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.name").isString());
    }

    @Test
    void shouldRejectInvalidEnumAsMalformedJsonWithoutFieldErrors() throws Exception {
        mvc.perform(post("/api/animals").contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"name":"Zed","sex":"X","speciesId":1}
            """))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.errors").doesNotExist());
    }

    @Test
    void shouldRejectOversizedAnimalFieldsAndInvalidSpeciesId() throws Exception {
        String form = "{\"name\":\"" + "x".repeat(51) + "\",\"sex\":\"M\",\"color\":\"" + "x".repeat(51) + "\",\"speciesId\":0}";

        mvc.perform(post("/api/animals").contentType(MediaType.APPLICATION_JSON).content(form)).andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errors.name").exists())
            .andExpect(jsonPath("$.errors.color").exists())
            .andExpect(jsonPath("$.errors.speciesId").exists());

        mvc.perform(post("/api/animals").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Zed\",\"sex\":\"M\"}"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.speciesId").exists());
    }

    @Test
    void shouldReadPersonWithoutExposingAccountDetails() throws Exception {
        mvc.perform(get("/api/persons/2"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.firstName").value("Lea"))
            .andExpect(jsonPath("$.animals", contains("Mia", "Rex")))
            .andExpect(jsonPath("$.username").doesNotExist())
            .andExpect(jsonPath("$.password").doesNotExist())
            .andExpect(jsonPath("$.active").doesNotExist());
    }

    @Test
    void shouldUpdatePersonWithoutLosingAccountOrAdoptions() throws Exception {
        var before = jdbc.queryForMap("select username, password, is_active from person where id = 2");
        var adoptions = jdbc.queryForList("select animal_id from adoption where person_id = 2 order by animal_id");

        mvc.perform(put("/api/persons/2").contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"firstName":"Lea","lastName":"Martin","age":25}
            """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.age").value(25))
            .andExpect(jsonPath("$.animals", contains("Mia", "Rex")));

        entityManager.flush();

        assertThat(jdbc.queryForMap("select username, password, is_active from person where id = 2")).isEqualTo(before);
        assertThat(jdbc.queryForList("select animal_id from adoption where person_id = 2 order by animal_id")).isEqualTo(adoptions);
        assertThat(jdbc.queryForObject("select age from person where id = 2", Integer.class)).isEqualTo(25);
    }

    @Test
    void shouldRejectInvalidPersonFormWithoutChangingPerson() throws Exception {
        String[] forms = {
            "{\"firstName\":\"Lea\",\"lastName\":\"" + "x".repeat(60) + "\",\"age\":23}",
            "{\"firstName\":\"\",\"lastName\":\"Martin\",\"age\":-5}",
            "{\"firstName\":\"Lea\",\"lastName\":\"Martin\",\"age\":131}",
            "{\"firstName\":null,\"lastName\":null,\"age\":23}",
            "{\"firstName\":\"" + "x".repeat(51) + "\",\"lastName\":\"Martin\",\"age\":23}"
        };

        for (String form : forms) {
            mvc.perform(put("/api/persons/2").contentType(MediaType.APPLICATION_JSON).content(form))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").isMap());
        }

        assertThat(jdbc.queryForObject("select age from person where id = 2", Integer.class)).isEqualTo(23);
    }

    @Test
    void shouldAllowOptionalAgeAndBoundaryAges() throws Exception {
        for (String age : new String[]{"null", "0", "130"}) {
            mvc.perform(put("/api/persons/2").contentType(MediaType.APPLICATION_JSON).content("{\"firstName\":\"Lea\",\"lastName\":\"Martin\",\"age\":" + age + "}"))
                .andExpect(status().isOk());
        }
    }

    @Test
    void shouldReturnNotFoundForMissingPerson() throws Exception {
        mvc.perform(get("/api/persons/99"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.title").value("Person not found"));

        mvc.perform(put("/api/persons/99").contentType(MediaType.APPLICATION_JSON).content("{\"firstName\":\"Lea\",\"lastName\":\"Martin\",\"age\":25}"))
            .andExpect(status().isNotFound());
    }

    @Test
    void shouldNotExposeDataRestEndpointsOrNaiveController() throws Exception {
        for (String path : new String[]{"/api", "/api/profile", "/api/naive/persons/2"}) {
            mvc.perform(get(path)).andExpect(status().isNotFound());
        }

        mvc.perform(get("/api/animals/search")).andExpect(status().isBadRequest());
        mvc.perform(patch("/api/persons/3").contentType(MediaType.APPLICATION_JSON).content("{\"username\":\"pirate\"}"))
            .andExpect(status().isMethodNotAllowed());

        assertThat(jdbc.queryForObject("select username from person where id = 3", String.class))
            .isEqualTo("kbenali");
    }
}
