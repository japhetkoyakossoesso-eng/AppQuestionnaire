package fr.ut2j.questionnaire.modele.questionnaire;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.ut2j.questionnaire.modele.utilisateur.Enqueteur;

/**
 * Tests du patron Composite (Section, ElementQuestionnaire) et du cycle de vie
 * du questionnaire.
 *
 * On reprend l'exemple du scénario S1, « Satisfaction BU » :
 * racine
 *   ├── Q1 « Quels espaces utilisez-vous ? » (choix multiple)
 *   └── section « Horaires »
 *         ├── Q2 « Êtes-vous satisfait des horaires ? » (choix unique)
 *         └── Q3 « Vos suggestions » (ouverte)
 */
class SectionTest {

    private Questionnaire bu;
    private Section racine;
    private Section horaires;
    private QuestionChoixMultiple q1;
    private QuestionChoixUnique q2;
    private QuestionOuverte q3;

    @BeforeEach
    void construireLExemple() {
        bu = new Questionnaire("Satisfaction BU", "Enquête auprès des étudiants", new Enqueteur("Durand"));
        racine = bu.getRacine();
        horaires = new Section("Horaires");

        q1 = new QuestionChoixMultiple("Quels espaces utilisez-vous ?", true);
        q1.ajouterProposition("Salles de travail");
        q1.ajouterProposition("Salle informatique");
        q2 = new QuestionChoixUnique("Êtes-vous satisfait des horaires ?", true);
        q2.ajouterProposition("Oui");
        q2.ajouterProposition("Non");
        q2.ajouterProposition("Sans avis");
        q3 = new QuestionOuverte("Vos suggestions", false);

        racine.ajouter(q1);
        racine.ajouter(horaires);
        horaires.ajouter(q2);
        horaires.ajouter(q3);
    }

    // ---------- Composite : parcours de l'arbre ----------

    @Test
    void uneSectionVideNaPasDeQuestion() {
        Section vide = new Section("Vide");
        assertEquals(0, vide.compterQuestions());
        assertTrue(vide.getQuestions().isEmpty());
    }

    @Test
    void compterQuestionsDescendDansLesSousSections() {
        assertEquals(2, horaires.compterQuestions());
        assertEquals(3, racine.compterQuestions());
        assertEquals(3, bu.compterQuestions()); // le questionnaire délègue à sa racine
    }

    @Test
    void getQuestionsRendLesQuestionsDansLOrdre() {
        assertEquals(List.of(q1, q2, q3), bu.getQuestions());
    }

    @Test
    void uneSectionDansUneSectionDansUneSection() {
        Section niveau3 = new Section("Niveau 3");
        niveau3.ajouter(new QuestionOuverte("Tout au fond", false));
        Section niveau2 = new Section("Niveau 2");
        niveau2.ajouter(niveau3);
        horaires.ajouter(niveau2);

        assertEquals(4, bu.compterQuestions());
    }

    // ---------- ajouter / supprimer et le lien vers le parent ----------

    @Test
    void ajouterMetAJourLeParent() {
        assertNull(racine.getParent());
        assertSame(racine, q1.getParent());
        assertSame(racine, horaires.getParent());
        assertSame(horaires, q2.getParent());
    }

    @Test
    void ajouterPlaceLElementALaFin() {
        QuestionOuverte q4 = new QuestionOuverte("Autre chose ?", false);
        horaires.ajouter(q4);
        assertEquals(List.of(q2, q3, q4), horaires.getElements());
    }

    @Test
    void onNePeutPasRangerUnElementADeuxEndroits() {
        Section autre = new Section("Autre");
        assertThrows(IllegalArgumentException.class, () -> autre.ajouter(q2));
    }

    @Test
    void uneSectionNePeutPasSeContenirElleMeme() {
        assertThrows(IllegalArgumentException.class, () -> horaires.ajouter(horaires));

        // ni contenir une section qui est au-dessus d'elle
        Section sousHoraires = new Section("Sous-horaires");
        horaires.ajouter(sousHoraires);
        racine.supprimer(horaires);
        assertThrows(IllegalArgumentException.class, () -> sousHoraires.ajouter(horaires));
    }

    @Test
    void supprimerUneSectionEnleveAussiSesQuestions() {
        racine.supprimer(horaires);
        assertNull(horaires.getParent());
        assertEquals(1, bu.compterQuestions());
        assertEquals(List.of(q1), bu.getQuestions());
    }

    @Test
    void uneQuestionSupprimeePeutEtreRangeeAilleurs() {
        horaires.supprimer(q3);
        racine.ajouter(q3);
        assertSame(racine, q3.getParent());
        assertEquals(List.of(q1, q2, q3), bu.getQuestions());
    }

    @Test
    void laListeDesElementsNeSeModifiePasDeLExterieur() {
        assertThrows(UnsupportedOperationException.class,
                () -> horaires.getElements().add(new QuestionOuverte("Pirate", false)));
    }

    // ---------- monter / descendre ----------

    @Test
    void monterEtDescendreChangentLOrdre() {
        horaires.monter(q3);
        assertEquals(List.of(q3, q2), horaires.getElements());
        horaires.descendre(q3);
        assertEquals(List.of(q2, q3), horaires.getElements());
    }

    @Test
    void monterLePremierOuDescendreLeDernierNeFaitRien() {
        horaires.monter(q2);
        horaires.descendre(q3);
        assertEquals(List.of(q2, q3), horaires.getElements());
    }

    @Test
    void monterUnElementQuiNestPasDansLaSection() {
        assertThrows(IllegalArgumentException.class, () -> horaires.monter(q1));
    }

    // ---------- cycle de vie du questionnaire (diagramme d'états) ----------

    @Test
    void unNouveauQuestionnaireEstEnConstruction() {
        Questionnaire q = new Questionnaire("Test", "", new Enqueteur("Durand"));
        assertEquals(EtatQuestionnaire.EN_CONSTRUCTION, q.getEtat());
        assertTrue(q.estModifiable());
        assertFalse(q.estOuvert());
        assertEquals("Test", q.getRacine().getLibelle());
    }

    @Test
    void unQuestionnaireSansTitreEstRefuse() {
        assertThrows(IllegalArgumentException.class, () -> new Questionnaire("  ", "", new Enqueteur("Durand")));
    }

    @Test
    void onNOuvrePasUnQuestionnaireVide() {
        // scénario S5
        Questionnaire test = new Questionnaire("Test", "", new Enqueteur("Durand"));
        test.getRacine().ajouter(new Section("Section sans question"));
        assertThrows(IllegalStateException.class, test::ouvrir);
        assertEquals(EtatQuestionnaire.EN_CONSTRUCTION, test.getEtat());
    }

    @Test
    void ouvrirPuisCloturer() {
        bu.ouvrir();
        assertEquals(EtatQuestionnaire.OUVERT, bu.getEtat());
        assertTrue(bu.estOuvert());
        assertFalse(bu.estModifiable());

        bu.cloturer();
        assertEquals(EtatQuestionnaire.CLOTURE, bu.getEtat());
        assertFalse(bu.estOuvert());
        assertFalse(bu.estModifiable());
    }

    @Test
    void onNeRevientJamaisEnArriere() {
        assertThrows(IllegalStateException.class, bu::cloturer); // pas encore ouvert
        bu.ouvrir();
        assertThrows(IllegalStateException.class, bu::ouvrir);   // déjà ouvert
        bu.cloturer();
        assertThrows(IllegalStateException.class, bu::ouvrir);   // clôturé
        assertThrows(IllegalStateException.class, bu::cloturer);
    }
}
