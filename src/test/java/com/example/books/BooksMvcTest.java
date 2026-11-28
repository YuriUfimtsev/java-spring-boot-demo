package com.example.books;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BooksMvcTest extends BookContract {
    @Test
    void missingBookReturns404() throws Exception {
        mvc.perform(get("/books/{id}", -1))
                .andExpect(status().isNotFound());
    }
}
