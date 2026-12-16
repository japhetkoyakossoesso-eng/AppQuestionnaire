package fr.ut2j.questionnaire.modele.questionnaire;

import java.util.List;

import fr.ut2j.questionnaire.modele.utilisateur.Enqueteur;

/**
 * Un questionnaire : un titre, une description, un auteur, un état, et
 * l'arbre de ses sections et questions qui part de la section racine.
 *
 * Le questionnaire n'est pas lui-même un ElementQuestionnaire : comme ça on
 * ne peut pas le ranger dans une section par erreur. Pour compter ou récupérer
 * les questions, il passe simplement la demande à sa racine.
 *
 * Le cycle de vie suit le diagramme etats-1-questionnaire :
 * EN_CONSTRUCTION, puis OUVERT (s'il y a au moins une question), puis CLOTURE.
 * On ne revient jamais en arrière.
 */
public class Questionnaire {

    private String titre;
    private String description;
    private EtatQuestionnaire etat = EtatQuestionnaire.EN_CONSTRUCTION;
    private Enqueteur auteur;
    private Section racine;

    /**
     * Crée un questionnaire vide, en construction. La racine porte le même titre
     * que le questionnaire (transition initiale du diagramme d'états).
     *
     * @param titre       ne doit pas être vide (garde [titre non vide])
     * @param description peut être vide
     * @param auteur      l'enquêteur qui crée le questionnaire
     */
    public Questionnaire(String titre, String description, Enqueteur auteur) {
        if (titre == null || titre.isBlank()) {
            throw new IllegalArgumentException("Le questionnaire doit avoir un titre");
        }
        if (auteur == null) {
            throw new IllegalArgumentException("Le questionnaire doit avoir un auteur");
        }
        this.titre = titre;
        this.description = (description == null) ? "" : description;
        this.auteur = auteur;
        this.racine = new Section(titre);
    }

    public String getTitre() {
        return titre;
    }

    public String getDescription() {
        return description;
    }

    public EtatQuestionnaire getEtat() {
        return etat;
    }

    public Enqueteur getAuteur() {
        return auteur;
    }

    public Section getRacine() {
        return racine;
    }

    /** Vrai seulement en construction : après l'ouverture l'arbre est figé. */
    public boolean estModifiable() {
        return etat == EtatQuestionnaire.EN_CONSTRUCTION;
    }

    /** Vrai si les participants peuvent répondre en ce moment. */
    public boolean estOuvert() {
        return etat == EtatQuestionnaire.OUVERT;
    }

    /**
     * Passe le questionnaire à l'état OUVERT. Normalement le contrôleur a déjà
     * vérifié avant (SD 2), mais on revérifie ici pour que le modèle ne puisse
     * jamais se retrouver dans un état qui n'existe pas sur notre diagramme.
     *
     * @throws IllegalStateException s'il n'est plus en construction, ou s'il
     *         n'a aucune question (scénario S5)
     */
    public void ouvrir() {
        if (etat != EtatQuestionnaire.EN_CONSTRUCTION) {
            throw new IllegalStateException("Le questionnaire n'est plus en construction");
        }
        if (compterQuestions() == 0) {
            throw new IllegalStateException("Le questionnaire est vide");
        }
        etat = EtatQuestionnaire.OUVERT;
    }

    /**
     * Passe le questionnaire à l'état CLOTURE. Plus personne ne peut répondre,
     * mais les résultats restent consultables.
     *
     * @throws IllegalStateException si le questionnaire n'est pas ouvert
     */
    public void cloturer() {
        if (etat != EtatQuestionnaire.OUVERT) {
            throw new IllegalStateException("On ne peut clôturer qu'un questionnaire ouvert");
        }
        etat = EtatQuestionnaire.CLOTURE;
    }

    /** On délègue à la racine (Composite). */
    public int compterQuestions() {
        return racine.compterQuestions();
    }

    /** On délègue à la racine : toutes les questions, dans l'ordre. */
    public List<Question> getQuestions() {
        return racine.getQuestions();
    }

    @Override
    public String toString() {
        return titre;
    }
}
