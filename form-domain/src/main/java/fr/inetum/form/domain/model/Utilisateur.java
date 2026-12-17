package fr.inetum.form.domain.model;

import java.time.LocalDate;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Utilisateur de l'application.
 * <p>
 * Les regles de validite sont portees par le domaine : un objet construit est toujours valide
 * (email bien forme et normalise, nom et prenom renseignes et de longueur bornee).
 */
public class Utilisateur {

    public static final int EMAIL_LONGUEUR_MAX = 254;

    public static final int NOM_LONGUEUR_MAX = 100;

    private static final Pattern FORMAT_EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    /** Identifiant technique, attribue a l'enregistrement (null tant que l'utilisateur n'est pas enregistre). */
    private Long id;

    /** Email, unique, stocke en minuscules. */
    private String email;

    private String nom;

    private String prenom;

    private LocalDate dateNaissance;

    /** Reserve a la couche de persistance. */
    protected Utilisateur() {
    }

    private Utilisateur(final Builder builder) {
        this.id = builder.id;
        this.email = normaliserEmail(builder.email);
        this.nom = texteObligatoire(builder.nom, "nom", NOM_LONGUEUR_MAX);
        this.prenom = texteObligatoire(builder.prenom, "prenom", NOM_LONGUEUR_MAX);
        if (builder.dateNaissance == null) {
            throw new IllegalArgumentException("Le champ dateNaissance est obligatoire");
        }
        this.dateNaissance = builder.dateNaissance;
    }

    public static Builder builder() {
        return new Builder();
    }

    /**
     * Change le nom et le prenom, avec les memes regles qu'a la creation.
     */
    public void renommer(final String nouveauNom, final String nouveauPrenom) {
        this.nom = texteObligatoire(nouveauNom, "nom", NOM_LONGUEUR_MAX);
        this.prenom = texteObligatoire(nouveauPrenom, "prenom", NOM_LONGUEUR_MAX);
    }

    public void changerDateNaissance(final LocalDate nouvelleDate) {
        if (nouvelleDate == null) {
            throw new IllegalArgumentException("La date de naissance est obligatoire");
        }

        this.dateNaissance = nouvelleDate;
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public LocalDate getDateNaissance() { return dateNaissance; }

    private static String normaliserEmail(final String email) {
        final String valeur = texteObligatoire(email, "email", EMAIL_LONGUEUR_MAX).toLowerCase(Locale.ROOT);
        if (!FORMAT_EMAIL.matcher(valeur).matches()) {
            throw new IllegalArgumentException("L'email n'est pas valide");
        }
        return valeur;
    }

    private static String texteObligatoire(final String valeur, final String champ, final int longueurMax) {
        if (valeur == null || valeur.isBlank()) {
            throw new IllegalArgumentException("Le champ " + champ + " est obligatoire");
        }
        final String nettoye = valeur.strip();
        if (nettoye.length() > longueurMax) {
            throw new IllegalArgumentException("Le champ " + champ + " depasse " + longueurMax + " caracteres");
        }
        return nettoye;
    }

    /**
     * Egalite sur l'identifiant : deux utilisateurs non encore enregistres (id null) ne sont egaux que s'il s'agit
     * du meme objet. Le hashCode est constant pour rester stable avant et apres l'attribution de l'id.
     */
    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Utilisateur other)) {
            return false;
        }
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Utilisateur.class.hashCode();
    }

    /** Donnees personnelles (email, nom, prenom) volontairement exclues pour ne pas les exposer dans les logs. */
    @Override
    public String toString() {
        return "Utilisateur[id=" + id + "]";
    }

    public static final class Builder {

        private Long id;

        private String email;

        private String nom;

        private String prenom;

        private LocalDate dateNaissance;

        private Builder() {
        }

        public Builder id(final Long id) {
            this.id = id;
            return this;
        }

        public Builder email(final String email) {
            this.email = email;
            return this;
        }

        public Builder nom(final String nom) {
            this.nom = nom;
            return this;
        }

        public Builder prenom(final String prenom) {
            this.prenom = prenom;
            return this;
        }

        public Builder dateNaissance(final LocalDate dateNaissance) {
            this.dateNaissance = dateNaissance;
            return this;
        }

        /**
         * @throws IllegalArgumentException si une regle de validite n'est pas respectee
         */
        public Utilisateur build() {
            return new Utilisateur(this);
        }
    }
}
