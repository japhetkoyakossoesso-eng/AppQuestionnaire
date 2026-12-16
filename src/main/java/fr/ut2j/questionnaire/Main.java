package fr.ut2j.questionnaire;

import javax.swing.SwingUtilities;

import fr.ut2j.questionnaire.controleur.ControleurEdition;
import fr.ut2j.questionnaire.controleur.ControleurRemplissage;
import fr.ut2j.questionnaire.controleur.ControleurResultats;
import fr.ut2j.questionnaire.stockage.DepotQuestionnaires;
import fr.ut2j.questionnaire.vue.FenetrePrincipale;

/**
 * Point d'entrée : on crée le dépôt, les trois contrôleurs et la fenêtre,
 * puis on relie chaque contrôleur à sa vue (setVue), comme sur le
 * diagramme classes-4-mvc.
 */
public class Main {

    public static void main(String[] args) {
        // Swing veut qu'on crée l'interface dans son propre fil d'exécution
        SwingUtilities.invokeLater(() -> {
            DepotQuestionnaires depot = new DepotQuestionnaires();
            ControleurEdition ce = new ControleurEdition(depot);
            ControleurRemplissage cr = new ControleurRemplissage(depot);
            ControleurResultats cres = new ControleurResultats(depot);

            FenetrePrincipale fenetre = new FenetrePrincipale(ce, cr, cres);
            ce.setVue(fenetre.getVueEdition());
            cr.setVue(fenetre.getVueRemplissage());
            cres.setVue(fenetre.getVueResultats());

            fenetre.setVisible(true);
        });
    }
}
