package fr.ut2j.questionnaire.modele.resultat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import fr.ut2j.questionnaire.modele.questionnaire.QuestionOuverte;
import fr.ut2j.questionnaire.modele.reponse.Reponse;
import fr.ut2j.questionnaire.modele.reponse.ReponseTexte;

/**
 * Pour une question ouverte, on ne peut pas faire de statistiques : on garde
 * simplement la liste des textes, pour que l'enquêteur puisse les lire.
 */
public class ResultatQuestionOuverte extends ResultatQuestion {

    private List<String> textes;

    public ResultatQuestionOuverte(QuestionOuverte q) {
        super(q);
        textes = new ArrayList<>();
    }

    /** Recopie le texte de la réponse. Les réponses absentes ou vides sont ignorées. */
    public void ajouter(Reponse r) {
        if (r instanceof ReponseTexte && !r.estVide()) {
            textes.add(((ReponseTexte) r).getTexte());
        }
    }

    public List<String> getTextes() {
        return Collections.unmodifiableList(textes);
    }
}
