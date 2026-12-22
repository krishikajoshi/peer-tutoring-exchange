package edu.sst.peertutoringexchange;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import edu.sst.peertutoringexchange.repository.TutoringOfferRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

/**
 * Integration tests for the tutor profile endpoints, following the
 * verification list in the lab handbook.
 */
@SpringBootTest
@AutoConfigureMockMvc
class TutorProfileApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TutorProfileRepository tutorProfileRepository;

    @Autowired
    private TutoringOfferRepository tutoringOfferRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void clearDatabase() {
        tutoringOfferRepository.deleteAll();
        tutorProfileRepository.deleteAll();
    }

    @Test
    void createListAndGetProfile() throws Exception {
        long id = createProfile("""
                {
                  "name": "Asha Rao",
                  "email": "asha@example.test",
                  "bio": "Teaches Java to beginners",
                  "subjectTags": ["java", "programming"]
                }
                """);

        mockMvc.perform(get("/api/profiles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("Asha Rao"));

        mockMvc.perform(get("/api/profiles/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.email").value("asha@example.test"))
                .andExpect(jsonPath("$.bio").value("Teaches Java to beginners"))
                .andExpect(jsonPath("$.subjectTags", containsInAnyOrder("java", "programming")));
    }

    @Test
    void replaceProfileWithPut() throws Exception {
        long id = createProfile("""
                {
                  "name": "Asha Rao",
                  "email": "asha@example.test",
                  "bio": "Teaches Java to beginners",
                  "subjectTags": ["java"]
                }
                """);

        mockMvc.perform(put("/api/profiles/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Asha Rao",
                                  "email": "asha.rao@example.test",
                                  "bio": "Teaches Java and Python",
                                  "subjectTags": ["java", "python"]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.email").value("asha.rao@example.test"))
                .andExpect(jsonPath("$.bio").value("Teaches Java and Python"))
                .andExpect(jsonPath("$.subjectTags", containsInAnyOrder("java", "python")));
    }

    @Test
    void patchChangesOnlySuppliedFields() throws Exception {
        long id = createProfile("""
                {
                  "name": "Asha Rao",
                  "email": "asha@example.test",
                  "bio": "Teaches Java to beginners",
                  "subjectTags": ["java"]
                }
                """);

        // Only the bio is supplied; name, email and tags must be preserved.
        // An explicit null also means "leave this field unchanged".
        mockMvc.perform(patch("/api/profiles/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": null,
                                  "bio": "Teaches Java to beginners and intermediates"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Asha Rao"))
                .andExpect(jsonPath("$.email").value("asha@example.test"))
                .andExpect(jsonPath("$.bio").value("Teaches Java to beginners and intermediates"))
                .andExpect(jsonPath("$.subjectTags", containsInAnyOrder("java")));
    }

    @Test
    void patchWithBlankValueIsRejected() throws Exception {
        long id = createProfile("""
                {
                  "name": "Asha Rao",
                  "email": "asha@example.test",
                  "bio": "Teaches Java to beginners",
                  "subjectTags": ["java"]
                }
                """);

        mockMvc.perform(patch("/api/profiles/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void searchByTagIgnoresCaseAndReturnsEmptyListForNoMatch() throws Exception {
        createProfile("""
                {
                  "name": "Asha Rao",
                  "email": "asha@example.test",
                  "bio": "Teaches Java to beginners",
                  "subjectTags": ["Java"]
                }
                """);

        mockMvc.perform(get("/api/profiles/search").param("tag", "JAVA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("Asha Rao"));

        mockMvc.perform(get("/api/profiles/search").param("tag", "chemistry"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void invalidInputReturns400() throws Exception {
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "email": "not-an-email",
                                  "bio": "Teaches Java to beginners",
                                  "subjectTags": []
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void missingProfileReturns404() throws Exception {
        mockMvc.perform(get("/api/profiles/{id}", 999999))
                .andExpect(status().isNotFound());
    }

    @Test
    void duplicateEmailReturns409() throws Exception {
        createProfile("""
                {
                  "name": "Asha Rao",
                  "email": "asha@example.test",
                  "bio": "Teaches Java to beginners",
                  "subjectTags": ["java"]
                }
                """);

        // The same email in different letter case is still a duplicate.
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Another Asha",
                                  "email": "ASHA@example.test",
                                  "bio": "Also teaches Java",
                                  "subjectTags": ["java"]
                                }
                                """))
                .andExpect(status().isConflict());
    }

    private long createProfile(String json) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }
}
