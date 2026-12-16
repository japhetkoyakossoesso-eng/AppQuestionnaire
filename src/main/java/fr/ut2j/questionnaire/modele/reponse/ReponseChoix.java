package fr.ut2j.questionnaire.modele.reponse;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import fr.ut2j.questionnaire.modele.questionnaire.Proposition;
import fr.ut2j.questionnaire.modele.questionnaire.QuestionChoix;

/**
 * Réponse à une question fermée : les propositions cochées (0 ou plus).
 */
public class ReponseChoix extends Reponse {

    private List<Proposition> choix;

    public ReponseChoix(QuestionChoix question, List<Proposition> choix) {
        super(question);
        // on recopie la liste pour ne pas dépendre de celle de la vue
        this.choix = (choix == null) ? new ArrayList<>() : new ArrayList<>(choix);
    }

    public List<Proposition> getChoix() {
        return Collections.unmodifiableList(choix);
    }

    @Override
    public boolean estVide() {
        return choix.isEmpty();
    }
}
