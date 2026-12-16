package fr.ut2j.questionnaire.modele.resultat;

import java.util.LinkedHashMap;
import java.util.Map;

import fr.ut2j.questionnaire.modele.questionnaire.Proposition;
import fr.ut2j.questionnaire.modele.questionnaire.QuestionChoix;
import fr.ut2j.questionnaire.modele.reponse.Reponse;
import fr.ut2j.questionnaire.modele.reponse.ReponseChoix;

/**
 * Pour une question à choix : combien de fois chaque proposition a été cochée.
 */
public class ResultatQuestionChoix extends ResultatQuestion {

    // LinkedHashMap pour garder l'ordre des propositions à l'affichage
    private Map<Proposition, Integer> nbSelections;

    /**
     * Toutes les propositions démarrent à 0, comme ça une proposition que
     * personne n'a choisie apparaît quand même dans les résultats.
     */
    public ResultatQuestionChoix(QuestionChoix q) {
        super(q);
        nbSelections = new LinkedHashMap<>();
        for (Proposition p : q.getPropositions()) {
            nbSelections.put(p, 0);
        }
    }

    /**
     * Ajoute 1 à chaque proposition cochée dans la réponse.
     * Une réponse absente (question facultative laissée vide) ne compte pour rien.
     */
    public void compter(Reponse r) {
        if (!(r instanceof ReponseChoix)) {
            return; // null ou pas une réponse à choix : rien à compter
        }
        for (Proposition p : ((ReponseChoix) r).getChoix()) {
            if (nbSelections.containsKey(p)) {
                nbSelections.put(p, nbSelections.get(p) + 1);
            }
        }
    }

    /** @return le nombre de fois où p a été cochée (0 si elle ne fait pas partie de la question) */
    public int getNombreSelections(Proposition p) {
        Integer n = nbSelections.get(p);
        return (n == null) ? 0 : n;
    }
}
