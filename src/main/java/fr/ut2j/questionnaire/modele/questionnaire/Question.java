package fr.ut2j.questionnaire.modele.questionnaire;

import java.util.ArrayList;
import java.util.List;

import fr.ut2j.questionnaire.modele.reponse.Reponse;
import fr.ut2j.questionnaire.modele.reponse.ReponseInvalideException;

/**
 * La « Feuille » du patron Composite : une question ne contient rien d'autre.
 * Elle est abstraite, on crée toujours un des trois types concrets
 * (choix unique, choix multiple, ouverte).
 */
public abstract class Question extends ElementQuestionnaire {

    private String intitule;
    private boolean obligatoire;

    /**
     * @param intitule    le texte de la question, il ne doit pas être vide
     * @param obligatoire vrai si le participant est obligé d'y répondre
     */
    public Question(String intitule, boolean obligatoire) {
        if (intitule == null || intitule.isBlank()) {
            throw new IllegalArgumentException("L'intitulé de la question est vide");
        }
        this.intitule = intitule;
        this.obligatoire = obligatoire;
    }

    @Override
    public String getLibelle() {
        return intitule;
    }

    public boolean estObligatoire() {
        return obligatoire;
    }

    /** Une feuille compte pour une question, c'est là que la récursion s'arrête. */
    @Override
    public int compterQuestions() {
        return 1;
    }

    /** Une feuille renvoie juste elle-même. */
    @Override
    public List<Question> getQuestions() {
        List<Question> l = new ArrayList<>();
        l.add(this);
        return l;
    }

    /**
     * Vérifie la réponse d'un participant à cette question. Ici on ne fait que
     * ce qui est commun à toutes les questions :
     * la réponse doit bien concerner cette question, et si la question est
     * obligatoire elle ne doit pas être absente (null) ou vide.
     * Les sous-classes redéfinissent la méthode pour ajouter leurs propres
     * contrôles, en appelant d'abord celle-ci avec super.verifier(r).
     *
     * @param r la réponse du participant, null s'il n'a pas répondu
     * @throws ReponseInvalideException si la réponse ne convient pas
     */
    public void verifier(Reponse r) throws ReponseInvalideException {
        if (r != null && r.getQuestion() != this) {
            throw new ReponseInvalideException(this, "cette réponse ne correspond pas à la question");
        }
        if (obligatoire && (r == null || r.estVide())) {
            throw new ReponseInvalideException(this, "la question « " + intitule + " » est obligatoire");
        }
    }
}
