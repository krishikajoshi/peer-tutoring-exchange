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
 * Integration tests for the tutoring offer endpoints, including the sample
 * walkthrough from the lab handbook.
 */
@SpringBootTest
@AutoConfigureMockMvc
class TutoringOfferApiTest {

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
    void handbookSampleWalkthrough() throws Exception {
        // Create the tutor from the handbook sample.
        long profileId = createProfile("""
                {
                  "name": "Asha Rao",
                  "email": "asha@example.test",
                  "bio": "Teaches Java to beginners",
                  "subjectTags": ["java"]
                }
                """);

        // Create her offer under that profile.
        long offerId = createOffer("""
                {
                  "title": "Java collections practice",
                  "description": "Beginner exercises on lists and maps",
                  "topicTags": ["collections"],
                  "ownerId": %d
                }
                """.formatted(profileId));

        // Find each record by tag.
        mockMvc.perform(get("/api/profiles/search").param("tag", "java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(profileId));

        mockMvc.perform(get("/api/listings/search").param("tag", "collections"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(offerId));

        // Retrieve the listing through its owner.
        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", profileId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title").value("Java collections practice"))
                .andExpect(jsonPath("$[0].ownerId").value(profileId));
    }

    @Test
    void createListAndGetOffer() throws Exception {
        long profileId = createProfile(sampleProfileJson());
        long offerId = createOffer("""
                {
                  "title": "Java collections practice",
                  "description": "Beginner exercises on lists and maps",
                  "topicTags": ["collections", "java"],
                  "ownerId": %d
                }
                """.formatted(profileId));

        mockMvc.perform(get("/api/listings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/listings/{id}", offerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(offerId))
                .andExpect(jsonPath("$.title").value("Java collections practice"))
                .andExpect(jsonPath("$.topicTags", containsInAnyOrder("collections", "java")))
                .andExpect(jsonPath("$.ownerId").value(profileId));
    }

    @Test
    void replaceOfferWithPut() throws Exception {
        long profileId = createProfile(sampleProfileJson());
        long offerId = createOffer("""
                {
                  "title": "Java collections practice",
                  "description": "Beginner exercises on lists and maps",
                  "topicTags": ["collections"],
                  "ownerId": %d
                }
                """.formatted(profileId));

        mockMvc.perform(put("/api/listings/{id}", offerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Java streams practice",
                                  "description": "Intermediate exercises on streams",
                                  "topicTags": ["streams", "java"],
                                  "ownerId": %d
                                }
                                """.formatted(profileId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(offerId))
                .andExpect(jsonPath("$.title").value("Java streams practice"))
                .andExpect(jsonPath("$.topicTags", containsInAnyOrder("streams", "java")));
    }

    @Test
    void patchChangesOnlySuppliedFields() throws Exception {
        long profileId = createProfile(sampleProfileJson());
        long offerId = createOffer("""
                {
                  "title": "Java collections practice",
                  "description": "Beginner exercises on lists and maps",
                  "topicTags": ["collections"],
                  "ownerId": %d
                }
                """.formatted(profileId));

        // Only the title is supplied; the rest must be preserved.
        mockMvc.perform(patch("/api/listings/{id}", offerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"Java collections workshop\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Java collections workshop"))
                .andExpect(jsonPath("$.description").value("Beginner exercises on lists and maps"))
                .andExpect(jsonPath("$.topicTags", containsInAnyOrder("collections")))
                .andExpect(jsonPath("$.ownerId").value(profileId));
    }

    @Test
    void searchByTagIgnoresCaseAndReturnsEmptyListForNoMatch() throws Exception {
        long profileId = createProfile(sampleProfileJson());
        createOffer("""
                {
                  "title": "Java collections practice",
                  "description": "Beginner exercises on lists and maps",
                  "topicTags": ["Collections"],
                  "ownerId": %d
                }
                """.formatted(profileId));

        mockMvc.perform(get("/api/listings/search").param("tag", "COLLECTIONS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/listings/search").param("tag", "biology"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void offerWithUnknownOwnerReturns404() throws Exception {
        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Java collections practice",
                                  "description": "Beginner exercises on lists and maps",
                                  "topicTags": ["collections"],
                                  "ownerId": 999999
                                }
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void byOwnerForUnknownOwnerReturns404AndForOwnerWithoutOffersReturnsEmptyList() throws Exception {
        long profileId = createProfile(sampleProfileJson());

        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", profileId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", 999999))
                .andExpect(status().isNotFound());
    }

    @Test
    void invalidInputReturns400AndMissingOfferReturns404() throws Exception {
        long profileId = createProfile(sampleProfileJson());

        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "",
                                  "description": "Beginner exercises on lists and maps",
                                  "topicTags": ["collections"],
                                  "ownerId": %d
                                }
                                """.formatted(profileId)))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/listings/{id}", 999999))
                .andExpect(status().isNotFound());
    }

    private String sampleProfileJson() {
        return """
                {
                  "name": "Asha Rao",
                  "email": "asha@example.test",
                  "bio": "Teaches Java to beginners",
                  "subjectTags": ["java"]
                }
                """;
    }

    private long createProfile(String json) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    private long createOffer(String json) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }
}
