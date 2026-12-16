package fr.ut2j.questionnaire.modele.resultat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import fr.ut2j.questionnaire.modele.questionnaire.Question;
import fr.ut2j.questionnaire.modele.questionnaire.QuestionChoix;
import fr.ut2j.questionnaire.modele.questionnaire.QuestionOuverte;
import fr.ut2j.questionnaire.modele.questionnaire.Questionnaire;
import fr.ut2j.questionnaire.modele.reponse.Soumission;

/**
 * Les résultats d'un questionnaire, calculés à partir de ses soumissions.
 *
 * Rien n'est stocké à l'avance : on recrée un objet à chaque consultation
 * (SD 4). Pour quelques dizaines de réponses ça va très vite, et on est sûrs
 * que les chiffres sont à jour.
 */
public class ResultatsQuestionnaire {

    private Questionnaire questionnaire;
    // attribut dérivé /nombreReponses : c'est juste le nombre de soumissions
    private int nombreReponses;
    private List<ResultatQuestion> resultats;

    /**
     * Fait tout le calcul : pour chaque question (dans l'ordre), on crée le
     * bon type de résultat puis on lui passe la réponse de chaque soumission.
     */
    public ResultatsQuestionnaire(Questionnaire q, List<Soumission> soumissions) {
        this.questionnaire = q;
        this.nombreReponses = soumissions.size();
        this.resultats = new ArrayList<>();

        for (Question question : q.getQuestions()) {
            if (question instanceof QuestionChoix) {
                ResultatQuestionChoix rc = new ResultatQuestionChoix((QuestionChoix) question);
                for (Soumission s : soumissions) {
                    rc.compter(s.getReponse(question));
                }
                resultats.add(rc);
            } else if (question instanceof QuestionOuverte) {
                ResultatQuestionOuverte ro = new ResultatQuestionOuverte((QuestionOuverte) question);
                for (Soumission s : soumissions) {
                    ro.ajouter(s.getReponse(question));
                }
                resultats.add(ro);
            }
        }
    }

    public Questionnaire getQuestionnaire() {
        return questionnaire;
    }

    public int getNombreReponses() {
        return nombreReponses;
    }

    /** Un résultat par question, dans l'ordre du questionnaire. */
    public List<ResultatQuestion> getResultats() {
        return Collections.unmodifiableList(resultats);
    }

    /** @return le résultat de la question q, ou null si elle n'est pas dans le questionnaire */
    public ResultatQuestion getResultat(Question q) {
        for (ResultatQuestion r : resultats) {
            if (r.getQuestion() == q) {
                return r;
            }
        }
        return null;
    }
}
