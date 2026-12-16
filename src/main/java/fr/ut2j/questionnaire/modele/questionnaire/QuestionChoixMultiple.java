package fr.ut2j.questionnaire.modele.questionnaire;

/**
 * Question où le participant peut cocher plusieurs propositions (UC4b).
 * Il n'y a rien à ajouter par rapport à QuestionChoix : on garde la même
 * vérification, c'est pour ça que la classe est presque vide.
 */
public class QuestionChoixMultiple extends QuestionChoix {

    public QuestionChoixMultiple(String intitule, boolean obligatoire) {
        super(intitule, obligatoire);
    }
}
