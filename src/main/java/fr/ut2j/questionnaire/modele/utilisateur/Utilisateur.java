package fr.ut2j.questionnaire.modele.utilisateur;

/**
 * Quelqu'un qui utilise l'application. Il n'y a pas de mot de passe :
 * au lancement on choisit son profil et on tape son nom.
 */
public abstract class Utilisateur {

    private String nom;

    public Utilisateur(String nom) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Il faut donner un nom");
        }
        this.nom = nom;
    }

    public String getNom() {
        return nom;
    }

    @Override
    public String toString() {
        return nom;
    }
}
