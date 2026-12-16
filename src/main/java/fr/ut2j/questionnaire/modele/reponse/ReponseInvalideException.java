package fr.ut2j.questionnaire.modele.reponse;

import fr.ut2j.questionnaire.modele.questionnaire.Question;

/**
 * Levée quand une réponse ne respecte pas les règles de sa question
 * (question obligatoire sans réponse, deux cases cochées pour un choix unique…).
 * Elle garde la question fautive : le contrôleur s'en sert pour revenir à la
 * bonne section avec getQuestion().getParent() (SD 3).
 */
public class ReponseInvalideException extends Exception {

    private static final long serialVersionUID = 1L;

    private Question question;

    public ReponseInvalideException(Question question, String message) {
        super(message);
        this.question = question;
    }

    public Question getQuestion() {
        return question;
    }
}
