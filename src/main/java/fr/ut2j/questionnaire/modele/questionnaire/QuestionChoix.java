package fr.ut2j.questionnaire.modele.questionnaire;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import fr.ut2j.questionnaire.modele.reponse.Reponse;
import fr.ut2j.questionnaire.modele.reponse.ReponseChoix;
import fr.ut2j.questionnaire.modele.reponse.ReponseInvalideException;

/**
 * Ce qui est commun aux questions fermées : la liste des propositions.
 * Sur le diagramme on a mis 2..* propositions, mais pendant la construction
 * (on les ajoute une par une, SD 1) il peut y en avoir moins : c'est le
 * contrôleur qui vérifie qu'il y en a au moins 2 avant de créer la question.
 */
public abstract class QuestionChoix extends Question {

    private List<Proposition> propositions;

    public QuestionChoix(String intitule, boolean obligatoire) {
        super(intitule, obligatoire);
        this.propositions = new ArrayList<>();
    }

    /**
     * Crée une proposition et la met à la fin de la liste. On refuse les
     * doublons, sinon dans les résultats on ne saurait plus laquelle est laquelle.
     */
    public void ajouterProposition(String libelle) {
        for (Proposition p : propositions) {
            if (p.getLibelle().equalsIgnoreCase(libelle)) {
                throw new IllegalArgumentException("La proposition « " + libelle + " » existe déjà");
            }
        }
        propositions.add(new Proposition(libelle));
    }

    /** Les propositions dans l'ordre où elles ont été ajoutées (non modifiable). */
    public List<Proposition> getPropositions() {
        return Collections.unmodifiableList(propositions);
    }

    /**
     * En plus du contrôle de Question : il faut une réponse à choix, et toutes
     * les propositions cochées doivent appartenir à cette question.
     */
    @Override
    public void verifier(Reponse r) throws ReponseInvalideException {
        super.verifier(r);
        if (r == null) {
            return; // pas de réponse à une question facultative, rien d'autre à voir
        }
        if (!(r instanceof ReponseChoix)) {
            throw new ReponseInvalideException(this, "il faut cocher une ou plusieurs propositions");
        }
        for (Proposition p : ((ReponseChoix) r).getChoix()) {
            if (!propositions.contains(p)) {
                throw new ReponseInvalideException(this, "la proposition « " + p.getLibelle()
                        + " » ne fait pas partie de cette question");
            }
        }
    }
}
