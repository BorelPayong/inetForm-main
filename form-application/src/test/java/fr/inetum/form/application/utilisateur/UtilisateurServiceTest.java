package fr.inetum.form.application.utilisateur;

import fr.inetum.form.domain.exception.ConflitException;
import fr.inetum.form.domain.exception.ElementIntrouvableException;
import fr.inetum.form.domain.model.ResultatPagine;
import fr.inetum.form.domain.model.Utilisateur;
import fr.inetum.form.domain.port.UtilisateurRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UtilisateurServiceTest {

    @Mock
    private UtilisateurRepository utilisateurRepository;

    @InjectMocks
    private UtilisateurService service;

    private static Utilisateur utilisateur(final long id) {
        return Utilisateur.builder().id(id).email("jeanne.martin@inetum.fr").nom("Martin").prenom("Jeanne")
                .dateNaissance(LocalDate.now()).build();
    }

    @Test
    void creer_enregistre_un_utilisateur_avec_email_normalise() {
        when(utilisateurRepository.existsByEmail("jeanne.martin@inetum.fr")).thenReturn(false);
        when(utilisateurRepository.save(any())).thenReturn(utilisateur(1L));

        final Utilisateur cree = service.creer("Jeanne.Martin@inetum.fr", "Martin", "Jeanne", LocalDate.now());

        assertThat(cree.getId()).isEqualTo(1L);
        final ArgumentCaptor<Utilisateur> enregistre = ArgumentCaptor.forClass(Utilisateur.class);
        verify(utilisateurRepository).save(enregistre.capture());
        assertThat(enregistre.getValue().getId()).isNull();
        assertThat(enregistre.getValue().getEmail()).isEqualTo("jeanne.martin@inetum.fr");
        assertThat(enregistre.getValue().getDateNaissance()).isEqualTo(LocalDate.now());
    }

    @Test
    void creer_refuse_un_email_deja_utilise() {
        when(utilisateurRepository.existsByEmail("jeanne.martin@inetum.fr")).thenReturn(true);

        assertThatExceptionOfType(ConflitException.class)
                .isThrownBy(() -> service.creer("jeanne.martin@inetum.fr", "Martin", "Jeanne", LocalDate.now()));
        verify(utilisateurRepository, never()).save(any());
    }

    @Test
    void creer_refuse_des_donnees_invalides_sans_interroger_le_repository() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> service.creer("pas-un-email", "Martin", "Jeanne", LocalDate.now()));
        verify(utilisateurRepository, never()).existsByEmail(any());
    }

    @Test
    void obtenir_renvoie_l_utilisateur_ou_leve_introuvable() {
        when(utilisateurRepository.findById(1L)).thenReturn(Optional.of(utilisateur(1L)));
        when(utilisateurRepository.findById(2L)).thenReturn(Optional.empty());

        assertThat(service.obtenir(1L).getId()).isEqualTo(1L);
        assertThatExceptionOfType(ElementIntrouvableException.class)
                .isThrownBy(() -> service.obtenir(2L))
                .withMessage("Utilisateur 2 introuvable");
    }

    @Test
    void lister_delegue_la_pagination_au_repository() {
        final ResultatPagine<Utilisateur> page = new ResultatPagine<>(List.of(utilisateur(1L)), 0, 20, 1);
        when(utilisateurRepository.findAll(0, 20)).thenReturn(page);

        assertThat(service.lister(0, 20)).isSameAs(page);
    }

    @Test
    void renommer_modifie_puis_enregistre() {
        final Utilisateur existant = utilisateur(1L);
        when(utilisateurRepository.findById(1L)).thenReturn(Optional.of(existant));
        when(utilisateurRepository.save(existant)).thenReturn(existant);

        final Utilisateur renomme = service.renommer(1L, "Durand", "Paul", LocalDate.now());

        assertThat(renomme.getNom()).isEqualTo("Durand");
        assertThat(renomme.getPrenom()).isEqualTo("Paul");
        assertThat(renomme.getDateNaissance()).isEqualTo(LocalDate.now());
    }

    @Test
    void supprimer_supprime_l_utilisateur_existant() {
        final Utilisateur existant = utilisateur(1L);
        when(utilisateurRepository.findById(1L)).thenReturn(Optional.of(existant));

        service.supprimer(1L);

        verify(utilisateurRepository).delete(existant);
    }

    @Test
    void supprimer_un_utilisateur_inexistant_leve_introuvable() {
        when(utilisateurRepository.findById(9L)).thenReturn(Optional.empty());

        assertThatExceptionOfType(ElementIntrouvableException.class).isThrownBy(() -> service.supprimer(9L));
        verify(utilisateurRepository, never()).delete(any());
    }
}
