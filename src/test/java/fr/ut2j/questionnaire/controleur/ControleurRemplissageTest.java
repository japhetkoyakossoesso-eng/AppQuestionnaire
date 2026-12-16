package fr.ut2j.questionnaire.controleur;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.ut2j.questionnaire.ExempleBU;
import fr.ut2j.questionnaire.modele.questionnaire.Questionnaire;
import fr.ut2j.questionnaire.modele.questionnaire.Section;
import fr.ut2j.questionnaire.stockage.DepotQuestionnaires;
import fr.ut2j.questionnaire.vue.VueRemplissage;

/**
 * Tests du contrôleur de remplissage, en suivant la séquence SD 3.
 *
 * On ne veut pas ouvrir de vraies fenêtres pendant les tests : on remplace la
 * vue par une « fausse vue » qui hérite de VueRemplissage et qui se contente de
 * noter ce que le contrôleur lui demande d'afficher.
 */
class ControleurRemplissageTest {

    /** Fausse vue : elle retient les appels au lieu d'afficher. */
    static class FausseVue extends VueRemplissage {
        private static final long serialVersionUID = 1L;
        List<Questionnaire> liste;
        Section sectionAffichee;
        List<String> erreurs = new ArrayList<>();
        boolean confirmation;

        FausseVue(ControleurRemplissage c) {
            super(c);
        }

        @Override public void afficherListe(List<Questionnaire> l) { liste = l; }
        @Override public void afficherSection(Section s) { sectionAffichee = s; }
        @Override public void afficherErreur(String m) { erreurs.add(m); }
        @Override public void afficherConfirmation() { confirmation = true; }
    }

    private ExempleBU ex;
    private DepotQuestionnaires depot;
    private ControleurRemplissage c;
    private FausseVue vue;

    @BeforeEach
    void preparer() {
        ex = new ExempleBU();
        depot = new DepotQuestionnaires();
        depot.enregistrer(ex.bu);
        ex.bu.ouvrir();
        c = new ControleurRemplissage(depot);
        vue = new FausseVue(c);
        c.setVue(vue);
        c.connecter("Tom");
    }

    @Test
    void seConnecterAfficheLesQuestionnairesOuverts() {
        assertEquals("Tom", c.getParticipant().getNom());
        assertEquals(List.of(ex.bu), vue.liste);
    }

    @Test
    void choisirUnQuestionnaireCreeUneSoumission() {
        c.choisirQuestionnaire(ex.bu);
        assertNotNull(c.getEnCours());
        assertSame(ex.bu.getRacine(), vue.sectionAffichee);
    }

    @Test
    void soumissionCorrecteEnregistree() {
        // scénario S2
        c.choisirQuestionnaire(ex.bu);
        c.repondre(ex.q1, List.of(ex.sallesTravail));
        c.allerSection(ex.horaires);
        c.repondre(ex.q2, List.of(ex.oui));
        c.repondre(ex.q3, "Plus de places");
        c.soumettre();

        assertTrue(vue.confirmation);
        assertTrue(vue.erreurs.isEmpty());
        assertEquals(1, depot.getSoumissions(ex.bu).size());
        assertNull(c.getEnCours()); // on repart de zéro pour la prochaine fois
    }

    @Test
    void questionObligatoireOublieeOnRevientALaBonneSection() {
        // scénario S3 : Tom oublie Q2
        c.choisirQuestionnaire(ex.bu);
        c.repondre(ex.q1, List.of(ex.sallesTravail));
        c.soumettre();

        assertFalse(vue.confirmation);
        assertEquals(1, vue.erreurs.size());
        assertSame(ex.horaires, vue.sectionAffichee);
        assertEquals(0, depot.getSoumissions(ex.bu).size());
        assertNotNull(c.getEnCours()); // ses réponses sont gardées, il peut corriger

        // il corrige et renvoie
        c.repondre(ex.q2, List.of(ex.non));
        c.soumettre();
        assertTrue(vue.confirmation);
        assertEquals(1, depot.getSoumissions(ex.bu).size());
    }

    @Test
    void questionnaireClotureEntreTemps() {
        c.choisirQuestionnaire(ex.bu);
        c.repondre(ex.q1, List.of(ex.sallesTravail));
        c.repondre(ex.q2, List.of(ex.oui));
        ex.bu.cloturer(); // l'enquêteur clôture pendant que Tom remplit
        c.soumettre();

        assertFalse(vue.confirmation);
        assertEquals(1, vue.erreurs.size());
        assertEquals(0, depot.getSoumissions(ex.bu).size());
    }

    @Test
    void onNePeutPasChoisirUnQuestionnaireFerme() {
        ex.bu.cloturer();
        c.choisirQuestionnaire(ex.bu);
        assertNull(c.getEnCours());
        assertEquals(1, vue.erreurs.size());
    }

    @Test
    void soumettreSansAvoirChoisi() {
        c.soumettre();
        assertEquals(1, vue.erreurs.size());
    }
}
