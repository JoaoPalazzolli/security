package com.fiap.mechanicshop.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration test for OpenAPI specification generation.
 * <p>
 * This test class is responsible for automatically generating the OpenAPI (Swagger)
 * specification file in JSON format by calling the {@code /v3/api-docs} endpoint.
 * The generated file can be used for API documentation, client SDK generation,
 * and contract validation.
 * </p>
 *
 * <p><b>Test Configuration:</b></p>
 * <ul>
 *   <li>{@code @SpringBootTest}: Loads full application context</li>
 *   <li>{@code @AutoConfigureMockMvc(addFilters = false)}: Disables security filters for testing</li>
 *   <li>{@code @ActiveProfiles("test")}: Uses test profile with H2 in-memory database</li>
 * </ul>
 *
 * <p><b>Output:</b></p>
 * <ul>
 *   <li>File: {@code swagger.json} in project root</li>
 *   <li>Format: OpenAPI 3.x JSON specification</li>
 * </ul>
 *
 * @see com.fiap.mechanicshop.config.OpenApiConfig
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class OpenApiGeneratorTest {

    /**
     * MockMvc instance for performing HTTP requests in tests.
     * Security filters are disabled via {@code addFilters = false}.
     */
    @Autowired
    private MockMvc mockMvc;

    /**
     * Generates the OpenAPI specification JSON file by calling the {@code /v3/api-docs} endpoint.
     * <p>
     * This test performs the following operations:
     * </p>
     * <ol>
     *   <li>Sends a GET request to {@code /v3/api-docs}</li>
     *   <li>Validates the response status (200 OK) and content type (application/json)</li>
     *   <li>Extracts the OpenAPI JSON specification from the response</li>
     *   <li>Writes the specification to {@code swagger.json} in the project root</li>
     * </ol>
     *
     * <p><b>Prerequisites:</b></p>
     * <ul>
     *   <li>Spring Boot application must start successfully</li>
     *   <li>OpenAPI configuration must be present ({@link com.fiap.mechanicshop.config.OpenApiConfig})</li>
     *   <li>At least one REST controller must be available for documentation</li>
     * </ul>
     *
     * <p><b>Output Location:</b></p>
     * <pre>
     * project-root/
     * └── swagger.json  (Generated OpenAPI 3.x specification)
     * </pre>
     *
     * @throws Exception if the HTTP request fails or file writing encounters an error
     */
    @Test
    void shouldGenerateSwaggerJson() throws Exception {
        MvcResult result = mockMvc.perform(get("/v3/api-docs")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        String swaggerJson = result.getResponse().getContentAsString();

        Path outputPath = Paths.get("swagger.json");
        Files.writeString(outputPath, swaggerJson);
        System.out.println("✅ Swagger JSON generated successfully at: " + outputPath.toAbsolutePath());
    }
}

