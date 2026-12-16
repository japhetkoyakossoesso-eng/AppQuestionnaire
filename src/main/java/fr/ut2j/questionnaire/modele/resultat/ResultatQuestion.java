package fr.ut2j.questionnaire.modele.resultat;

import fr.ut2j.questionnaire.modele.questionnaire.Question;

/**
 * Le résultat d'une question. Classe mère de ResultatQuestionChoix et de
 * ResultatQuestionOuverte : comme ça, ResultatsQuestionnaire peut renvoyer
 * l'un ou l'autre avec getResultat(q) sans que l'appelant ait à connaître le type.
 */
public abstract class ResultatQuestion {

    private Question question;

    public ResultatQuestion(Question q) {
        this.question = q;
    }

    public Question getQuestion() {
        return question;
    }
}
