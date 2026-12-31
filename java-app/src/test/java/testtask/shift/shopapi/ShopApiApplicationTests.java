package testtask.shift.shopapi;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ShopApiApplicationTests {
    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper objectMapper;

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
        "laptops  | size       | \"14 inches\"",
        "pcs      | formFactor | \"Desktop\"",
        "monitors | diagonal   | 24.5",
        "hdds     | capacity   | 1000.0"
    })
    void createsReadsAndUpdatesProducts(String category, String property, String value) throws Exception {
        String catalog = "/api/" + category;
        String payload = """
                {"id": 999, "seriesNumber": "TEST-1", "producer": "Demo",
                 "price": 1000, "numberOfProductsInStock": 3, "%s": %s}
                """.formatted(property, value);

        mvc.perform(get(catalog))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        String response = mvc.perform(post(catalog + "/add")
                        .contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(content().json("{\"" + property + "\":" + value + "}"))
                .andReturn().getResponse().getContentAsString();
        long id = objectMapper.readTree(response).get("id").asLong();
        assertThat(id).isNotEqualTo(999L);

        mvc.perform(get(catalog + "/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.producer").value("Demo"));

        mvc.perform(put(catalog + "/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content(payload.replace("Demo", "Updated")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(equalTo(id), Long.class));

        mvc.perform(get(catalog + "/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.producer").value("Updated"));
        mvc.perform(get(catalog))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get(catalog + "/999"))
                .andExpect(status().isNotFound());
        mvc.perform(put(catalog + "/999").contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isNotFound());
    }

    @Test
    void servesSwaggerUiAndOpenApi() throws Exception {
        mvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/laptops/add'].post").exists())
                .andExpect(jsonPath("$.paths['/api/pcs/add'].post").exists())
                .andExpect(jsonPath("$.paths['/api/monitors/add'].post").exists())
                .andExpect(jsonPath("$.paths['/api/hdds/add'].post").exists());
    }
}
