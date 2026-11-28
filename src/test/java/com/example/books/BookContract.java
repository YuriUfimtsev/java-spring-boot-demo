package com.example.books;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

abstract class BookContract {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    @Test
    void createdBookCanBeRead() throws Exception {
        String body = mvc.perform(post("/books").contentType(APPLICATION_JSON)
                .content("""
                        {"title":"Head First Java","author":"Kathy Sierra","publishedYear":2022}
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andReturn().getResponse().getContentAsString();
        long id = json.readTree(body).get("id").asLong();

        mvc.perform(get("/books/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.title").value("Head First Java"))
                .andExpect(jsonPath("$.author").value("Kathy Sierra"))
                .andExpect(jsonPath("$.publishedYear").value(2022));
    }
}
