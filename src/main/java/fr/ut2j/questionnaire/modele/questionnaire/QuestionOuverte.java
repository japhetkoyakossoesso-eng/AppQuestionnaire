package fr.ut2j.questionnaire.modele.questionnaire;

import fr.ut2j.questionnaire.modele.reponse.Reponse;
import fr.ut2j.questionnaire.modele.reponse.ReponseInvalideException;
import fr.ut2j.questionnaire.modele.reponse.ReponseTexte;

/**
 * Question où le participant tape librement sa réponse (UC4c).
 */
public class QuestionOuverte extends Question {

    public QuestionOuverte(String intitule, boolean obligatoire) {
        super(intitule, obligatoire);
    }

    /** En plus du contrôle de Question : la réponse doit être un texte. */
    @Override
    public void verifier(Reponse r) throws ReponseInvalideException {
        super.verifier(r);
        if (r != null && !(r instanceof ReponseTexte)) {
            throw new ReponseInvalideException(this, "la réponse attendue est un texte");
        }
    }
}
