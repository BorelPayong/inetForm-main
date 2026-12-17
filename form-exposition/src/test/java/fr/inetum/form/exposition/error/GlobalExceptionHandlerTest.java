package fr.inetum.form.exposition.error;

import fr.inetum.form.domain.exception.ConflitException;
import fr.inetum.form.domain.exception.ElementIntrouvableException;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.sql.SQLException;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GlobalExceptionHandlerTest {

    @RestController
    static class ControleurEnErreur {

        @GetMapping("/introuvable")
        String introuvable() {
            throw new ElementIntrouvableException("Utilisateur", 42);
        }

        @GetMapping("/conflit")
        String conflit() {
            throw new ConflitException("Email deja utilise");
        }

        @GetMapping("/contrainte")
        String contrainte() {
            throw new DataIntegrityViolationException("x", new SQLException("UK_UTILISATEUR_EMAIL viole"));
        }

        @GetMapping("/invalide")
        String invalide() {
            throw new IllegalArgumentException("Identifiant invalide");
        }

        @GetMapping("/inattendue")
        String inattendue() {
            throw new IllegalStateException("detail technique a ne pas exposer");
        }

        @PostMapping("/seulement-post")
        String seulementPost() {
            return "ok";
        }
    }

    private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new ControleurEnErreur())
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

    @Test
    void element_introuvable_renvoie_404_au_format_problem_json() throws Exception {
        mockMvc.perform(get("/introuvable"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Utilisateur 42 introuvable"));
    }

    @Test
    void conflit_metier_renvoie_409() throws Exception {
        mockMvc.perform(get("/conflit"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Email deja utilise"));
    }

    @Test
    void violation_de_contrainte_renvoie_409_sans_message_sql() throws Exception {
        mockMvc.perform(get("/contrainte"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("La demande est en conflit avec les donnees existantes"));
    }

    @Test
    void regle_du_domaine_non_respectee_renvoie_400() throws Exception {
        mockMvc.perform(get("/invalide"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Identifiant invalide"));
    }

    @Test
    void erreur_inattendue_renvoie_500_sans_detail_technique() throws Exception {
        mockMvc.perform(get("/inattendue"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.detail").value("Erreur interne du serveur"));
    }

    @Test
    void les_erreurs_spring_mvc_standard_restent_gerees() throws Exception {
        mockMvc.perform(get("/seulement-post"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.status").value(405));
    }
}
