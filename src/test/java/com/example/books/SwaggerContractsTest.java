package com.example.books;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SwaggerContractsTest {
    @Autowired MockMvc mvc;

    @Test
    void bothDocumentsAreAvailableInSwaggerUi() throws Exception {
        mvc.perform(get("/v3/api-docs/swagger-config"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.urls[*].url", containsInAnyOrder("/v3/api-docs", "/contracts/books.yaml")));
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/books/{id}'].get.responses['404']").exists());
        mvc.perform(get("/contracts/books.yaml"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("operationId: findById")));
        mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
    }
}
