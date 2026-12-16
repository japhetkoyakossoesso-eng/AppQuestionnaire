package fr.ut2j.questionnaire.modele.reponse;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import fr.ut2j.questionnaire.modele.questionnaire.Question;
import fr.ut2j.questionnaire.modele.questionnaire.Questionnaire;

/**
 * Les réponses d'un participant à un questionnaire, le temps qu'il le remplisse.
 *
 * La soumission ne garde pas le participant : les réponses sont anonymes.
 * Elle n'est enregistrée dans le dépôt qu'une fois validée (voir le
 * diagramme d'états etats-2-soumission).
 */
public class Soumission {

    private Questionnaire questionnaire;
    // une réponse au plus par question, dans l'ordre où le participant les a données
    private List<Reponse> reponses;

    public Soumission(Questionnaire questionnaire) {
        if (questionnaire == null) {
            throw new IllegalArgumentException("Une soumission concerne forcément un questionnaire");
        }
        this.questionnaire = questionnaire;
        this.reponses = new ArrayList<>();
    }

    public Questionnaire getQuestionnaire() {
        return questionnaire;
    }

    /**
     * Ajoute la réponse à une question. Si le participant avait déjà répondu à
     * cette question (il a changé d'avis, ou il est revenu sur la section),
     * l'ancienne réponse est remplacée.
     *
     * @throws IllegalArgumentException si la question n'est pas dans ce questionnaire
     */
    public void ajouterReponse(Reponse r) {
        if (!questionnaire.getQuestions().contains(r.getQuestion())) {
            throw new IllegalArgumentException("Cette question ne fait pas partie du questionnaire");
        }
        Reponse ancienne = getReponse(r.getQuestion());
        if (ancienne != null) {
            reponses.remove(ancienne);
        }
        reponses.add(r);
    }

    /**
     * @return la réponse donnée à la question q, ou null si le participant n'y a
     *         pas (encore) répondu
     */
    public Reponse getReponse(Question q) {
        for (Reponse r : reponses) {
            if (r.getQuestion() == q) {
                return r;
            }
        }
        return null;
    }

    public List<Reponse> getReponses() {
        return Collections.unmodifiableList(reponses);
    }

    /**
     * Vérifie toute la soumission avant de l'enregistrer (SD 3 et le diagramme
     * d'activité activite-3-verifier-soumission). On parcourt les questions dans
     * l'ordre (grâce au Composite) et on demande à chacune de vérifier sa
     * réponse. On ne fait aucun test ici : c'est chaque question qui sait ce qui
     * est valable pour elle. La première erreur arrête tout.
     *
     * @throws ReponseInvalideException avec la question qui pose problème
     */
    public void valider() throws ReponseInvalideException {
        for (Question q : questionnaire.getQuestions()) {
            q.verifier(getReponse(q));
        }
    }
}
