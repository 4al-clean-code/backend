package fr.esgi.clean.code.backend;

import fr.esgi.clean.code.backend.infrastructure.Application;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

@WebMvcTest(controllers = Application.class)
@ContextConfiguration(classes = Application.class)
class ApplicationTest {

    @Autowired
    MockMvc mvc;

    @Test
    void saysHello() throws Exception {
        mvc.perform(get("/")).andExpect(content().string("Hello World"));
    }
}
