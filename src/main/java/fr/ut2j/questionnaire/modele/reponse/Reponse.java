package fr.ut2j.questionnaire.modele.reponse;

import fr.ut2j.questionnaire.modele.questionnaire.Question;

/**
 * La réponse d'un participant à une question (voir classes-2-reponses).
 * Elle connaît sa question, ce qui permet à la question de vérifier
 * qu'on ne lui donne pas la réponse d'une autre.
 */
public abstract class Reponse {

    private Question question;

    public Reponse(Question question) {
        if (question == null) {
            throw new IllegalArgumentException("Une réponse concerne forcément une question");
        }
        this.question = question;
    }

    public Question getQuestion() {
        return question;
    }

    /** Vrai si le participant n'a rien coché ou rien écrit. */
    public abstract boolean estVide();
}
