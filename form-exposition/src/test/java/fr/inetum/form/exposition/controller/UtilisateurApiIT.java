package fr.inetum.form.exposition.controller;

import fr.inetum.form.FormExpositionApplication;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Tests de bout en bout de l'API utilisateurs : HTTP -> controleur -> service -> repository -> base H2.
 */
@SpringBootTest(classes = FormExpositionApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UtilisateurApiIT {

    private static final String URL = "/api/v1/utilisateurs";

    private static final String JEANNE = """
            {"email": "Jeanne.Martin@inetum.fr", "nom": "Martin", "prenom": "Jeanne"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void viderLaTable() {
        jdbcTemplate.update("DELETE FROM UTILISATEUR");
    }

    private String creer(final String json) throws Exception {
        final MvcResult resultat = mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andReturn();
        return resultat.getResponse().getHeader("Location");
    }

    @Test
    void creer_renvoie_201_avec_location_et_l_utilisateur_cree() throws Exception {
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(JEANNE))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern(".*/api/v1/utilisateurs/\\d+")))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.email").value("jeanne.martin@inetum.fr"))
                .andExpect(jsonPath("$.nom").value("Martin"))
                .andExpect(jsonPath("$.prenom").value("Jeanne"));
    }

    @Test
    void l_url_location_permet_de_relire_l_utilisateur() throws Exception {
        final String location = creer(JEANNE);

        mockMvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.email").value("jeanne.martin@inetum.fr"));
    }

    @Test
    void creer_avec_un_email_deja_utilise_renvoie_409() throws Exception {
        creer(JEANNE);

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": \"jeanne.martin@INETUM.fr\", \"nom\": \"Autre\", \"prenom\": \"Personne\"}"))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void creer_avec_des_donnees_invalides_renvoie_400_avec_le_detail_par_champ() throws Exception {
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": \"pas-un-email\", \"nom\": \"\", \"prenom\": \"Jeanne\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Donnees invalides"))
                .andExpect(jsonPath("$.erreurs[*].champ", hasItem("email")))
                .andExpect(jsonPath("$.erreurs[*].champ", hasItem("nom")));
    }

    @Test
    void creer_avec_un_json_illisible_renvoie_400() throws Exception {
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content("{pas du json"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void consulter_un_utilisateur_inexistant_renvoie_404() throws Exception {
        mockMvc.perform(get(URL + "/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Utilisateur 999999 introuvable"));
    }

    @Test
    void lister_pagine_et_trie_par_nom_puis_prenom() throws Exception {
        creer("{\"email\": \"c@inetum.fr\", \"nom\": \"Martin\", \"prenom\": \"Zoe\"}");
        creer("{\"email\": \"a@inetum.fr\", \"nom\": \"Durand\", \"prenom\": \"Paul\"}");
        creer("{\"email\": \"b@inetum.fr\", \"nom\": \"Martin\", \"prenom\": \"Anne\"}");

        mockMvc.perform(get(URL).param("page", "0").param("taille", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.elements.length()").value(2))
                .andExpect(jsonPath("$.elements[0].prenom").value("Paul"))
                .andExpect(jsonPath("$.elements[1].prenom").value("Anne"))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.taille").value(2))
                .andExpect(jsonPath("$.total").value(3))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    void lister_avec_une_taille_hors_limites_renvoie_400() throws Exception {
        mockMvc.perform(get(URL).param("taille", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void modifier_change_le_nom_et_le_prenom() throws Exception {
        final String location = creer(JEANNE);

        mockMvc.perform(put(location).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\": \"Durand\", \"prenom\": \"Paul\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Durand"))
                .andExpect(jsonPath("$.prenom").value("Paul"))
                .andExpect(jsonPath("$.email").value("jeanne.martin@inetum.fr"));
    }

    @Test
    void modifier_avec_des_donnees_invalides_renvoie_400() throws Exception {
        final String location = creer(JEANNE);

        mockMvc.perform(put(location).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\": \"\", \"prenom\": \"Paul\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs[0].champ").value("nom"));
    }

    @Test
    void supprimer_renvoie_204_puis_l_utilisateur_est_introuvable() throws Exception {
        final String location = creer(JEANNE);

        mockMvc.perform(delete(location)).andExpect(status().isNoContent());
        mockMvc.perform(get(location)).andExpect(status().isNotFound());
        mockMvc.perform(delete(location)).andExpect(status().isNotFound());
    }

    @Test
    void la_documentation_swagger_decrit_l_api_utilisateurs() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/utilisateurs'].get").exists())
                .andExpect(jsonPath("$.paths['/api/v1/utilisateurs'].post.responses['409']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/utilisateurs/{id}'].delete.responses['204']").exists())
                .andExpect(jsonPath("$.components.schemas.Utilisateur").exists())
                .andExpect(jsonPath("$.info.contact.name").value("Equipe formInetum"));
    }
}
