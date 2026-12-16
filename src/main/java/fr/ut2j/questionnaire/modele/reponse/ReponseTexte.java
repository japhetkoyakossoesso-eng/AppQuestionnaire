package fr.ut2j.questionnaire.modele.reponse;

import fr.ut2j.questionnaire.modele.questionnaire.QuestionOuverte;

/**
 * Réponse à une question ouverte : le texte tapé par le participant.
 */
public class ReponseTexte extends Reponse {

    private String texte;

    public ReponseTexte(QuestionOuverte question, String texte) {
        super(question);
        this.texte = (texte == null) ? "" : texte;
    }

    public String getTexte() {
        return texte;
    }

    /** Un texte qui ne contient que des espaces compte comme vide. */
    @Override
    public boolean estVide() {
        return texte.isBlank();
    }
}
