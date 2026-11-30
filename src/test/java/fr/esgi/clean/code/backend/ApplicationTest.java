package fr.esgi.clean.code.backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

@WebMvcTest(Application.class)
class ApplicationTest {

    @Autowired
    MockMvc mvc;

    @Test
    void saysHello() throws Exception {
        mvc.perform(get("/")).andExpect(content().string("Hello World"));
    }
}
