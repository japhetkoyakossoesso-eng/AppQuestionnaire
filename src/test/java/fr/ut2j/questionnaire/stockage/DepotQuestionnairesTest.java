package fr.ut2j.questionnaire.stockage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.ut2j.questionnaire.ExempleBU;
import fr.ut2j.questionnaire.modele.questionnaire.Questionnaire;
import fr.ut2j.questionnaire.modele.reponse.Soumission;
import fr.ut2j.questionnaire.modele.utilisateur.Enqueteur;

/**
 * Petits tests du dépôt : il ne doit pas ranger deux fois le même
 * questionnaire, et ne doit accepter des soumissions que pour un questionnaire ouvert.
 */
class DepotQuestionnairesTest {

    private DepotQuestionnaires depot;
    private ExempleBU ex;

    @BeforeEach
    void preparer() {
        depot = new DepotQuestionnaires();
        ex = new ExempleBU();
    }

    @Test
    void enregistrerDeuxFoisNeCreePasDeDoublon() {
        depot.enregistrer(ex.bu);
        depot.enregistrer(ex.bu); // c'est ce qui se passe à la création puis à l'ouverture
        assertEquals(1, depot.getQuestionnaires().size());
    }

    @Test
    void seulsLesOuvertsSontProposesAuxParticipants() {
        Questionnaire brouillon = new Questionnaire("Brouillon", "", new Enqueteur("Durand"));
        depot.enregistrer(brouillon);
        depot.enregistrer(ex.bu);
        ex.bu.ouvrir();
        assertEquals(List.of(ex.bu), depot.getQuestionnairesOuverts());
    }

    @Test
    void soumissionsDUnQuestionnaire() {
        depot.enregistrer(ex.bu);
        assertTrue(depot.getSoumissions(ex.bu).isEmpty());
        ex.bu.ouvrir();
        Soumission s = new Soumission(ex.bu);
        depot.enregistrerSoumission(ex.bu, s);
        assertEquals(List.of(s), depot.getSoumissions(ex.bu));
    }

    @Test
    void pasDeSoumissionPourUnQuestionnaireFerme() {
        depot.enregistrer(ex.bu);
        assertThrows(IllegalStateException.class, () -> depot.enregistrerSoumission(ex.bu, new Soumission(ex.bu)));
    }
}
