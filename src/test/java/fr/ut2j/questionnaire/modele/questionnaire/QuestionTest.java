package fr.ut2j.questionnaire.modele.questionnaire;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.ut2j.questionnaire.modele.reponse.ReponseChoix;
import fr.ut2j.questionnaire.modele.reponse.ReponseInvalideException;
import fr.ut2j.questionnaire.modele.reponse.ReponseTexte;

/**
 * Tests des trois types de question et surtout de verifier(), qui est
 * redéfinie à chaque niveau de l'héritage. Pour chaque type, on teste une
 * réponse correcte et les différentes façons de se tromper.
 */
class QuestionTest {

    private QuestionChoixUnique unique;
    private QuestionChoixMultiple multiple;
    private QuestionOuverte ouverte;
    private Proposition oui;
    private Proposition non;

    @BeforeEach
    void creerLesQuestions() {
        unique = new QuestionChoixUnique("Êtes-vous satisfait des horaires ?", true);
        unique.ajouterProposition("Oui");
        unique.ajouterProposition("Non");
        oui = unique.getPropositions().get(0);
        non = unique.getPropositions().get(1);

        multiple = new QuestionChoixMultiple("Quels espaces utilisez-vous ?", false);
        multiple.ajouterProposition("Salles de travail");
        multiple.ajouterProposition("Salle informatique");
        multiple.ajouterProposition("Cafétéria");

        ouverte = new QuestionOuverte("Vos suggestions", true);
    }

    // ---------- construction ----------

    @Test
    void uneQuestionCompteCommeUneSeuleQuestion() {
        assertEquals(1, ouverte.compterQuestions());
        assertEquals(List.of(ouverte), ouverte.getQuestions());
    }

    @Test
    void unIntituleVideEstRefuse() {
        assertThrows(IllegalArgumentException.class, () -> new QuestionOuverte("", true));
        assertThrows(IllegalArgumentException.class, () -> new QuestionChoixUnique(null, true));
    }

    @Test
    void lesPropositionsGardentLeurOrdre() {
        assertEquals(3, multiple.getPropositions().size());
        assertEquals("Salles de travail", multiple.getPropositions().get(0).getLibelle());
        assertEquals("Cafétéria", multiple.getPropositions().get(2).getLibelle());
    }

    @Test
    void uneSecondePropositionIdentiqueEstRefusee() {
        assertThrows(IllegalArgumentException.class, () -> unique.ajouterProposition("oui"));
        assertThrows(IllegalArgumentException.class, () -> unique.ajouterProposition(" "));
    }

    // ---------- Question : obligatoire ou pas ----------

    @Test
    void uneQuestionObligatoireSansReponseEstRefusee() {
        ReponseInvalideException e = assertThrows(ReponseInvalideException.class, () -> ouverte.verifier(null));
        assertSame(ouverte, e.getQuestion()); // le contrôleur en a besoin pour revenir à la bonne section
        assertThrows(ReponseInvalideException.class, () -> ouverte.verifier(new ReponseTexte(ouverte, "   ")));
        assertThrows(ReponseInvalideException.class, () -> unique.verifier(new ReponseChoix(unique, List.of())));
    }

    @Test
    void uneQuestionFacultativePeutResterSansReponse() {
        assertDoesNotThrow(() -> multiple.verifier(null));
        assertDoesNotThrow(() -> multiple.verifier(new ReponseChoix(multiple, List.of())));
    }

    @Test
    void laReponseDUneAutreQuestionEstRefusee() {
        QuestionOuverte autre = new QuestionOuverte("Une autre question", false);
        assertThrows(ReponseInvalideException.class, () -> ouverte.verifier(new ReponseTexte(autre, "bonjour")));
    }

    // ---------- QuestionChoixUnique ----------

    @Test
    void choixUniqueAvecUnSeulChoix() {
        assertDoesNotThrow(() -> unique.verifier(new ReponseChoix(unique, List.of(oui))));
    }

    @Test
    void choixUniqueAvecDeuxChoixEstRefuse() {
        assertThrows(ReponseInvalideException.class,
                () -> unique.verifier(new ReponseChoix(unique, List.of(oui, non))));
    }

    @Test
    void unePropositionDUneAutreQuestionEstRefusee() {
        Proposition cafeteria = multiple.getPropositions().get(2);
        assertThrows(ReponseInvalideException.class,
                () -> unique.verifier(new ReponseChoix(unique, List.of(cafeteria))));
    }

    @Test
    void uneReponseTexteAUneQuestionAChoixEstRefusee() {
        // on triche un peu : on construit la réponse sur la question ouverte puis on la donne à unique
        // (getQuestion() ne correspond pas), et le contrôle de Question l'arrête déjà
        assertThrows(ReponseInvalideException.class,
                () -> unique.verifier(new ReponseTexte(ouverte, "Oui")));
    }

    // ---------- QuestionChoixMultiple ----------

    @Test
    void choixMultipleAvecPlusieursChoix() {
        List<Proposition> p = multiple.getPropositions();
        assertDoesNotThrow(() -> multiple.verifier(new ReponseChoix(multiple, List.of(p.get(0), p.get(2)))));
    }

    @Test
    void choixMultipleAvecUnePropositionInconnue() {
        assertThrows(ReponseInvalideException.class,
                () -> multiple.verifier(new ReponseChoix(multiple, List.of(oui))));
    }

    // ---------- QuestionOuverte ----------

    @Test
    void questionOuverteAvecUnTexte() {
        assertDoesNotThrow(() -> ouverte.verifier(new ReponseTexte(ouverte, "Ouvrir le dimanche")));
    }
}
