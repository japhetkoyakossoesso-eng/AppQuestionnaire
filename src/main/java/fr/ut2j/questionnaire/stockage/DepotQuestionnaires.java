package fr.ut2j.questionnaire.stockage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import fr.ut2j.questionnaire.modele.questionnaire.Questionnaire;
import fr.ut2j.questionnaire.modele.reponse.Soumission;

/**
 * Là où on range les questionnaires et les soumissions validées.
 *
 * Pour l'instant tout est en mémoire (des listes) : quand on ferme
 * l'application, tout est perdu. Le sujet ne demandait pas de sauvegarde, et
 * comme les contrôleurs ne passent que par cette classe, on pourrait plus tard
 * écrire dans un fichier sans toucher au reste.
 */
public class DepotQuestionnaires {

    private List<Questionnaire> questionnaires;
    private Map<Questionnaire, List<Soumission>> soumissions;

    public DepotQuestionnaires() {
        questionnaires = new ArrayList<>();
        soumissions = new HashMap<>();
    }

    /**
     * Range le questionnaire. On l'appelle à la création et à l'ouverture
     * (SD 2) : s'il est déjà là, on ne le met pas deux fois.
     */
    public void enregistrer(Questionnaire q) {
        if (!questionnaires.contains(q)) {
            questionnaires.add(q);
            soumissions.put(q, new ArrayList<>());
        }
    }

    public List<Questionnaire> getQuestionnaires() {
        return Collections.unmodifiableList(questionnaires);
    }

    /** Seulement ceux auxquels un participant peut répondre en ce moment. */
    public List<Questionnaire> getQuestionnairesOuverts() {
        List<Questionnaire> ouverts = new ArrayList<>();
        for (Questionnaire q : questionnaires) {
            if (q.estOuvert()) {
                ouverts.add(q);
            }
        }
        return ouverts;
    }

    /**
     * Garde une soumission déjà validée par le contrôleur.
     *
     * @throws IllegalStateException si le questionnaire n'est plus ouvert
     *         (sécurité en plus du contrôle fait dans ControleurRemplissage)
     */
    public void enregistrerSoumission(Questionnaire q, Soumission s) {
        if (!q.estOuvert()) {
            throw new IllegalStateException("Le questionnaire n'est pas ouvert");
        }
        enregistrer(q);
        soumissions.get(q).add(s);
    }

    /** @return les soumissions du questionnaire (une liste vide s'il n'y en a pas) */
    public List<Soumission> getSoumissions(Questionnaire q) {
        List<Soumission> l = soumissions.get(q);
        if (l == null) {
            return new ArrayList<>();
        }
        return Collections.unmodifiableList(l);
    }
}
