package fr.inetum.form.exposition;

import fr.inetum.form.FormExpositionApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = FormExpositionApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class FormExpositionApplicationIT {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void l_application_est_en_bonne_sante() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void la_documentation_openapi_est_publiee() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Form Inetum API"))
                .andExpect(jsonPath("$.info.version").value("1.0.0"));
    }

    @Test
    void une_route_inconnue_renvoie_404_au_format_problem_json() throws Exception {
        mockMvc.perform(get("/route-inexistante"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
