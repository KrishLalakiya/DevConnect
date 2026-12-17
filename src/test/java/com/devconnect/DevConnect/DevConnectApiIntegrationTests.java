package com.devconnect.DevConnect;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class DevConnectApiIntegrationTests {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    void developerAndProjectCrudSearchAndRelationshipsWorkEndToEnd() throws Exception {
        String dev1Payload = """
                {
                  "name": "Alice Verma",
                  "email": "alice.verma@devconnect.test",
                  "phoneNumber": "+919876543210",
                  "bio": "Backend engineer specializing in Java and Spring Boot",
                  "githubUrl": "https://github.com/aliceverma",
                  "linkedInUrl": "https://linkedin.com/in/aliceverma",
                  "yearsOfExperience": 4.5,
                  "skills": ["Java", "Spring Boot", "java"]
                }
                """;

        MvcResult dev1Result = mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dev1Payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.name", is("Alice Verma")))
                .andExpect(jsonPath("$.skills", containsInAnyOrder("Java", "Spring Boot")))
                .andExpect(jsonPath("$.createdAt", notNullValue()))
                .andReturn();

        JsonNode dev1Json = objectMapper.readTree(dev1Result.getResponse().getContentAsString());
        long dev1Id = dev1Json.get("id").asLong();
        String dev1CreatedAt = dev1Json.get("createdAt").asText();

        MvcResult dev2Result = mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Bob Nair",
                                  "email": "bob.nair@devconnect.test",
                                  "phoneNumber": "+919876543211",
                                  "bio": "Frontend developer",
                                  "githubUrl": "https://github.com/bobnair",
                                  "yearsOfExperience": 2.0,
                                  "skills": ["React", "TypeScript"]
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        long dev2Id = objectMapper.readTree(dev2Result.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Duplicate Email",
                                  "email": "alice.verma@devconnect.test",
                                  "phoneNumber": "+919876543299",
                                  "bio": "Duplicate check",
                                  "yearsOfExperience": 1.0
                                }
                                """))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/v1/developers/{id}", dev1Id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is((int) dev1Id)))
                .andExpect(jsonPath("$.email", is("alice.verma@devconnect.test")));

        mockMvc.perform(get("/api/v1/developers/999999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/v1/developers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", hasItem((int) dev1Id)));

        mockMvc.perform(put("/api/v1/developers/{id}", dev1Id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Alice Verma Updated",
                                  "email": "alice.verma@devconnect.test",
                                  "phoneNumber": "+919876543210",
                                  "bio": "Updated full bio",
                                  "yearsOfExperience": 5.0,
                                  "skills": ["Java", "PostgreSQL"]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Alice Verma Updated")))
                .andExpect(jsonPath("$.githubUrl", nullValue()))
                .andExpect(jsonPath("$.linkedinUrl", nullValue()))
                .andExpect(jsonPath("$.skills", containsInAnyOrder("Java", "PostgreSQL")))
                .andExpect(jsonPath("$.createdAt", is(dev1CreatedAt)));

        mockMvc.perform(patch("/api/v1/developers/{id}", dev1Id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "bio": "Patched bio only"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bio", is("Patched bio only")))
                .andExpect(jsonPath("$.name", is("Alice Verma Updated")))
                .andExpect(jsonPath("$.skills", containsInAnyOrder("Java", "PostgreSQL")));

        mockMvc.perform(patch("/api/v1/developers/{id}", dev1Id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": null
                                }
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/v1/developers/search").param("skill", "postgresql"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is((int) dev1Id)));

        mockMvc.perform(get("/api/v1/developers/search").param("skill", "Rust"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        String projectCreatePayload = """
                {
                  "projectTitle": "DevConnect Platform",
                  "description": "Developer collaboration platform",
                  "techStack": ["Java", "Spring Boot"],
                  "ownerId": %d,
                  "githubUrl": "https://github.com/devconnect/platform",
                  "memberIds": [%d]
                }
                """.formatted(dev1Id, dev2Id);

        MvcResult projectResult = mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(projectCreatePayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.projectId", notNullValue()))
                .andExpect(jsonPath("$.ownerId", is((int) dev1Id)))
                .andExpect(jsonPath("$.ownerName", is("Alice Verma Updated")))
                .andExpect(jsonPath("$.techStack", containsInAnyOrder("Java", "Spring Boot")))
                .andExpect(jsonPath("$.members", hasSize(1)))
                .andExpect(jsonPath("$.members[0].developerId", is((int) dev2Id)))
                .andReturn();

        JsonNode projectJson = objectMapper.readTree(projectResult.getResponse().getContentAsString());
        long projectId = projectJson.get("projectId").asLong();
        String projectCreatedAt = projectJson.get("createdAt").asText();

        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "projectTitle": "devconnect platform",
                                  "description": "Duplicate title for same owner",
                                  "ownerId": %d
                                }
                                """.formatted(dev1Id)))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "projectTitle": "Bad Owner Project",
                                  "description": "Unknown owner check",
                                  "ownerId": 999999
                                }
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/v1/projects/{id}", projectId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectTitle", is("DevConnect Platform")));

        mockMvc.perform(get("/api/v1/projects/999999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(put("/api/v1/projects/{id}", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "projectTitle": "DevConnect Platform v2",
                                  "description": "Replaced project description",
                                  "techStack": ["Java", "PostgreSQL"],
                                  "ownerId": %d,
                                  "memberIds": [%d]
                                }
                                """.formatted(dev1Id, dev2Id)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectTitle", is("DevConnect Platform v2")))
                .andExpect(jsonPath("$.githubUrl", nullValue()))
                .andExpect(jsonPath("$.techStack", containsInAnyOrder("Java", "PostgreSQL")))
                .andExpect(jsonPath("$.members[0].developerId", is((int) dev2Id)))
                .andExpect(jsonPath("$.createdAt", is(projectCreatedAt)));

        mockMvc.perform(patch("/api/v1/projects/{id}", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "description": "Patched project description"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description", is("Patched project description")))
                .andExpect(jsonPath("$.projectTitle", is("DevConnect Platform v2")))
                .andExpect(jsonPath("$.techStack", containsInAnyOrder("Java", "PostgreSQL")));

        mockMvc.perform(patch("/api/v1/projects/{id}", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "projectTitle": null
                                }
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/v1/projects/search").param("skill", "postgresql"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].projectId", is((int) projectId)));

        mockMvc.perform(get("/api/v1/projects/search").param("skill", "Haskell"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(get("/api/v1/projects/developers/{id}", dev1Id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].projectId", is((int) projectId)));

        mockMvc.perform(get("/api/v1/developers/{id}/projects", dev2Id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].projectId", is((int) projectId)));

        mockMvc.perform(get("/api/v1/projects/developers/999999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/v1/projects/{id}", projectId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/projects/{id}", projectId))
                .andExpect(status().isNotFound());
    }
}
