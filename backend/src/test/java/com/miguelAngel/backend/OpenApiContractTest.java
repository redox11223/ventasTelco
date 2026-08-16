package com.miguelAngel.backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class OpenApiContractTest {

  @Autowired
  private MockMvc mockMvc;

  @Test
  void publicaContratoConJwtLoginPublicoYParametrosExpandidos() throws Exception {
    mockMvc.perform(get("/v3/api-docs"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.openapi").value(startsWith("3.1")))
            .andExpect(jsonPath("$.info.title").value("Telco Ventas API"))
            .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"))
            .andExpect(jsonPath("$['paths']['/api/v1/auth/login']['post']['security']").isEmpty())
            .andExpect(jsonPath("$['paths']['/api/v1/ventas']['post']['security'][0]['bearerAuth']").isArray())
            .andExpect(jsonPath("$['paths']['/api/v1/ventas']['post']['responses']['201']").exists())
            .andExpect(jsonPath("$['paths']['/api/v1/ventas/mis-ventas']['get']['parameters'][*]['name']")
                    .value(hasItems("estado", "desde", "hasta", "page", "size", "sort")));
  }
}
