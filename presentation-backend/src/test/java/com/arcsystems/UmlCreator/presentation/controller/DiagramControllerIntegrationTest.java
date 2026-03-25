package com.arcsystems.UmlCreator.presentation.controller;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
class DiagramControllerIntegrationTest {

    private static Path dbFile;

    @Autowired
    private WebApplicationContext webApplicationContext;

    private MockMvc mockMvc;

    @BeforeEach
    void setupMockMvc() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @BeforeAll
    static void setupDbFile() throws Exception {
        dbFile = Files.createTempFile("umlcreator-backend-it", ".db");
    }

    @AfterAll
    static void cleanupDbFile() throws Exception {
        Files.deleteIfExists(dbFile);
    }

    @DynamicPropertySource
    static void overrideDbPath(DynamicPropertyRegistry registry) {
        registry.add("umlcreator.db.path", () -> dbFile.toString());
    }

    @Test
    void shouldCreateAndListDiagrams() throws Exception {
        mockMvc.perform(post("/api/diagrams")
                        .contentType("application/json")
                        .content("{\"name\":\"HTTP IT\",\"type\":\"CLASS\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("HTTP IT"))
                .andExpect(jsonPath("$.type").value("CLASS"))
                .andExpect(jsonPath("$.id").exists());

        mockMvc.perform(get("/api/diagrams"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("HTTP IT"));
    }

    @Test
    void shouldUpdateCodeAndReturnNoContent() throws Exception {
        String response = mockMvc.perform(post("/api/diagrams")
                        .contentType("application/json")
                        .content("{\"name\":\"Patch IT\",\"type\":\"CLASS\"}"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String id = extractField(response, "id");

        mockMvc.perform(patch("/api/diagrams/{id}/code", id)
                        .contentType("application/json")
                        .content("{\"code\":\"@startuml\\nclass Updated\\n@end\"}"))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldReturnBadRequestForInvalidType() throws Exception {
        mockMvc.perform(post("/api/diagrams")
                        .contentType("application/json")
                        .content("{\"name\":\"Invalid Type\",\"type\":\"XPT0\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void shouldExportDiagramAsSvg() throws Exception {
        String response = mockMvc.perform(post("/api/diagrams")
                        .contentType("application/json")
                        .content("{\"name\":\"Export IT\",\"type\":\"CLASS\"}"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String id = extractField(response, "id");

        mockMvc.perform(get("/api/diagrams/{id}/export", id)
                        .param("format", "SVG"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("Export-IT.svg")))
                .andExpect(content().contentType("image/svg+xml"));
    }

    @Test
    void shouldExportDiagramAsPng() throws Exception {
        String response = mockMvc.perform(post("/api/diagrams")
                        .contentType("application/json")
                        .content("{\"name\":\"Export PNG\",\"type\":\"CLASS\"}"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String id = extractField(response, "id");

        mockMvc.perform(get("/api/diagrams/{id}/export", id)
                        .param("format", "PNG"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("Export-PNG.png")))
                .andExpect(content().contentType("image/png"));
    }

    private String extractField(String json, String fieldName) {
        String marker = "\"" + fieldName + "\":\"";
        int start = json.indexOf(marker);
        if (start < 0) {
            throw new IllegalStateException("Field not found: " + fieldName);
        }
        int valueStart = start + marker.length();
        int valueEnd = json.indexOf('"', valueStart);
        return json.substring(valueStart, valueEnd);
    }
}
