package fr.ut2j.questionnaire.vue;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;

import fr.ut2j.questionnaire.controleur.ControleurResultats;
import fr.ut2j.questionnaire.modele.questionnaire.Proposition;
import fr.ut2j.questionnaire.modele.questionnaire.Question;
import fr.ut2j.questionnaire.modele.questionnaire.QuestionChoix;
import fr.ut2j.questionnaire.modele.questionnaire.Questionnaire;
import fr.ut2j.questionnaire.modele.resultat.ResultatQuestion;
import fr.ut2j.questionnaire.modele.resultat.ResultatQuestionChoix;
import fr.ut2j.questionnaire.modele.resultat.ResultatQuestionOuverte;
import fr.ut2j.questionnaire.modele.resultat.ResultatsQuestionnaire;

/**
 * L'écran des résultats pour l'enquêteur (SD 4) : le nombre de réponses, la
 * liste des questions, et le détail de la question choisie. C'est aussi
 * d'ici qu'on clôture un questionnaire (DSS 3).
 */
public class VueResultats extends JPanel {

    private static final long serialVersionUID = 1L;

    private ControleurResultats controleur;
    private Questionnaire questionnaire;
    private ResultatsQuestionnaire resultats;
    private int nombreReponses;

    private DefaultListModel<Questionnaire> modeleListe = new DefaultListModel<>();
    private JList<Questionnaire> liste = new JList<>(modeleListe);
    private JLabel resume = new JLabel("Choisissez un questionnaire ouvert ou clôturé");
    private DefaultListModel<Question> modeleQuestions = new DefaultListModel<>();
    private JList<Question> listeQuestions = new JList<>(modeleQuestions);
    private JTextArea detail = new JTextArea();
    private JButton boutonCloturer = new JButton("Clôturer le questionnaire");

    public VueResultats(ControleurResultats c) {
        this.controleur = c;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel gauche = new JPanel(new BorderLayout(5, 5));
        gauche.add(new JLabel("Questionnaires"), BorderLayout.NORTH);
        liste.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        liste.setCellRenderer(new VueEditionQuestionnaire.RenduQuestionnaire());
        gauche.add(new JScrollPane(liste), BorderLayout.CENTER);
        gauche.setPreferredSize(new java.awt.Dimension(240, 0));
        add(gauche, BorderLayout.WEST);

        JPanel centre = new JPanel(new BorderLayout(5, 5));
        resume.setFont(resume.getFont().deriveFont(16f));
        centre.add(resume, BorderLayout.NORTH);
        JPanel milieu = new JPanel(new GridLayout(1, 2, 10, 0));
        listeQuestions.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane spQuestions = new JScrollPane(listeQuestions);
        spQuestions.setBorder(BorderFactory.createTitledBorder("Questions"));
        milieu.add(spQuestions);
        detail.setEditable(false);
        detail.setLineWrap(true);
        detail.setWrapStyleWord(true);
        detail.setFont(new java.awt.Font(java.awt.Font.MONOSPACED, java.awt.Font.PLAIN, 13));
        JScrollPane spDetail = new JScrollPane(detail);
        spDetail.setBorder(BorderFactory.createTitledBorder("Détail"));
        milieu.add(spDetail);
        centre.add(milieu, BorderLayout.CENTER);
        add(centre, BorderLayout.CENTER);

        JPanel bas = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bas.add(boutonCloturer);
        add(bas, BorderLayout.SOUTH);
        boutonCloturer.setEnabled(false);

        liste.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && liste.getSelectedValue() != null) {
                demanderResultats(liste.getSelectedValue());
            }
        });
        listeQuestions.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && listeQuestions.getSelectedValue() != null) {
                choisirQuestion(listeQuestions.getSelectedValue());
            }
        });
        boutonCloturer.addActionListener(e -> cliquerCloturer());
    }

    // ===================== appelées par le contrôleur =====================

    public void afficherListe(List<Questionnaire> questionnaires) {
        modeleListe.clear();
        for (Questionnaire q : questionnaires) {
            modeleListe.addElement(q);
        }
        if (questionnaires.isEmpty()) {
            resume.setText("Aucun questionnaire n'a encore été ouvert");
        }
    }

    /** Affiche le nombre de réponses et la liste des questions (SD 4). */
    public void maj(int nb, ResultatsQuestionnaire res) {
        this.nombreReponses = nb;
        this.resultats = res;
        this.questionnaire = res.getQuestionnaire();
        resume.setText(questionnaire.getTitre() + " : " + nb + (nb > 1 ? " réponses reçues" : " réponse reçue")
                + "  (" + VueEditionQuestionnaire.libelleEtat(questionnaire) + ")");
        modeleQuestions.clear();
        for (ResultatQuestion r : res.getResultats()) {
            modeleQuestions.addElement(r.getQuestion());
        }
        detail.setText("Cliquez sur une question pour voir le détail.");
        boutonCloturer.setEnabled(questionnaire.estOuvert());
        liste.repaint(); // l'état a pu changer après une clôture
    }

    /**
     * Le détail d'une question. Pour une question à choix, on fait une petite
     * barre en texte, ça suffit pour voir d'un coup d'œil ce qui ressort.
     */
    public void afficherDetail(ResultatQuestion r) {
        StringBuilder sb = new StringBuilder(r.getQuestion().getLibelle()).append("\n\n");
        if (r instanceof ResultatQuestionChoix) {
            ResultatQuestionChoix rc = (ResultatQuestionChoix) r;
            for (Proposition p : ((QuestionChoix) r.getQuestion()).getPropositions()) {
                int n = rc.getNombreSelections(p);
                int pourcent = (nombreReponses == 0) ? 0 : Math.round(100f * n / nombreReponses);
                // un # pour 10 %, ça tient dans la largeur de la zone
                sb.append(String.format("%-18s %3d (%3d %%) %s%n", p.getLibelle(), n, pourcent,
                        "#".repeat(pourcent / 10)));
            }
        } else if (r instanceof ResultatQuestionOuverte) {
            List<String> l = ((ResultatQuestionOuverte) r).getTextes();
            if (l.isEmpty()) {
                sb.append("(aucune réponse pour l'instant)");
            }
            for (String t : l) {
                sb.append("- ").append(t).append("\n");
            }
        }
        detail.setText(sb.toString());
        detail.setCaretPosition(0);
    }

    public void afficherErreur(String message) {
        JOptionPane.showMessageDialog(this, message, "Impossible", JOptionPane.WARNING_MESSAGE);
    }

    // ===================== les actions de l'utilisateur =====================

    private void demanderResultats(Questionnaire q) {
        controleur.consulterResultats(q);
    }

    private void choisirQuestion(Question q) {
        controleur.voirDetail(q);
    }

    private void cliquerCloturer() {
        int rep = JOptionPane.showConfirmDialog(this,
                "Après la clôture, plus personne ne pourra répondre. Clôturer « " + questionnaire.getTitre() + " » ?",
                "Clôturer", JOptionPane.YES_NO_OPTION);
        if (rep == JOptionPane.YES_OPTION) {
            controleur.cloturerQuestionnaire(questionnaire);
        }
    }
}
