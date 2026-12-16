package fr.ut2j.questionnaire.modele.questionnaire;

import fr.ut2j.questionnaire.modele.reponse.Reponse;
import fr.ut2j.questionnaire.modele.reponse.ReponseChoix;
import fr.ut2j.questionnaire.modele.reponse.ReponseInvalideException;

/**
 * Question où le participant ne peut cocher qu'une seule proposition
 * (UC4a, par exemple « Êtes-vous satisfait des horaires ? »).
 */
public class QuestionChoixUnique extends QuestionChoix {

    public QuestionChoixUnique(String intitule, boolean obligatoire) {
        super(intitule, obligatoire);
    }

    /** On garde les contrôles de QuestionChoix et on ajoute : pas plus d'un choix. */
    @Override
    public void verifier(Reponse r) throws ReponseInvalideException {
        super.verifier(r);
        // si on arrive ici avec r non null, QuestionChoix a déjà vérifié que c'est une ReponseChoix
        if (r != null && ((ReponseChoix) r).getChoix().size() > 1) {
            throw new ReponseInvalideException(this, "une seule proposition peut être cochée");
        }
    }
}
