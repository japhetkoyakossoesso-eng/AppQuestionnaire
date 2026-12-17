package fr.ut2j.questionnaire.vue;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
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
    private Style.Pastille reponses = new Style.Pastille(); // le nombre de réponses, bien visible
    private JLabel etat = new JLabel();
    private JPanel detail = new JPanel();
    private JButton boutonCloturer = new Style.Bouton("Clôturer le questionnaire", Style.ROUGE, false);

    public VueResultats(ControleurResultats c) {
        this.controleur = c;
        setLayout(new BorderLayout(20, 14));
        setBackground(Style.FOND);
        setBorder(BorderFactory.createEmptyBorder(18, 20, 14, 20));

        liste.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        liste.setCellRenderer(new VueEditionQuestionnaire.RenduQuestionnaire());
        JPanel gauche = Style.bloc("Questionnaires", liste);
        gauche.setPreferredSize(new java.awt.Dimension(290, 0));
        add(gauche, BorderLayout.WEST);

        JPanel centre = new JPanel(new BorderLayout(0, 14));
        centre.setOpaque(false);
        JPanel haut = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        haut.setOpaque(false);
        haut.add(Style.titre(resume));
        haut.add(Box.createHorizontalStrut(12));
        haut.add(reponses);
        haut.add(Box.createHorizontalStrut(8));
        haut.add(etat);
        centre.add(haut, BorderLayout.NORTH);
        JPanel milieu = new JPanel(new GridLayout(1, 2, 20, 0));
        milieu.setOpaque(false);
        listeQuestions.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listeQuestions.setFixedCellHeight(34);
        listeQuestions.setSelectionBackground(Style.BLEU_CLAIR);
        listeQuestions.setSelectionForeground(Style.TEXTE);
        milieu.add(Style.bloc("Questions", listeQuestions));
        detail.setLayout(new BoxLayout(detail, BoxLayout.Y_AXIS));
        detail.setOpaque(false);
        // en haut d'un BorderLayout, pour que les barres ne s'étirent pas en hauteur
        JPanel enHaut = new JPanel(new BorderLayout());
        enHaut.setBackground(Style.CARTE);
        enHaut.add(detail, BorderLayout.NORTH);
        milieu.add(Style.bloc("Détail", enHaut));
        centre.add(milieu, BorderLayout.CENTER);
        add(centre, BorderLayout.CENTER);

        JPanel bas = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bas.setOpaque(false);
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
        if (questionnaire != null && questionnaires.contains(questionnaire)) {
            liste.setSelectedValue(questionnaire, true); // ses résultats sont recalculés au passage
        } else {
            vider();
        }
    }

    // rien de choisi : on ne laisse pas à l'écran les résultats d'un autre enquêteur
    private void vider() {
        questionnaire = null;
        resultats = null;
        resume.setText(modeleListe.isEmpty() ? "Vous n'avez pas encore ouvert de questionnaire"
                : "Choisissez un questionnaire dans la liste");
        reponses.setVisible(false);
        etat.setText("");
        modeleQuestions.clear();
        viderDetail(" ");
        boutonCloturer.setEnabled(false);
    }

    /** Affiche le nombre de réponses et la liste des questions (SD 4). */
    public void maj(int nb, ResultatsQuestionnaire res) {
        this.nombreReponses = nb;
        this.resultats = res;
        this.questionnaire = res.getQuestionnaire();
        resume.setText(questionnaire.getTitre());
        // en bleu dès qu'on a reçu quelque chose, en gris sinon
        reponses.montrer(nb + (nb > 1 ? " réponses reçues" : " réponse reçue"),
                nb > 0 ? Style.BLEU : Style.TEXTE_DISCRET);
        etat.setText("(" + VueEditionQuestionnaire.libelleEtat(questionnaire) + ")");
        etat.setForeground(Style.couleurEtat(questionnaire));
        Question choisie = listeQuestions.getSelectedValue();
        modeleQuestions.clear();
        for (ResultatQuestion r : res.getResultats()) {
            modeleQuestions.addElement(r.getQuestion());
        }
        viderDetail("Cliquez sur une question");
        boutonCloturer.setEnabled(questionnaire.estOuvert());
        liste.repaint(); // l'état a pu changer après une clôture
        // après une clôture, on réaffiche la question qu'on était en train de regarder
        if (choisie != null && modeleQuestions.contains(choisie)) {
            listeQuestions.setSelectedValue(choisie, true);
        }
    }

    /**
     * Le détail d'une question. Pour une question à choix, on dessine une
     * barre par proposition, pour voir d'un coup d'œil ce qui ressort.
     */
    public void afficherDetail(ResultatQuestion r) {
        viderDetail(r.getQuestion().getLibelle());
        if (r instanceof ResultatQuestionChoix) {
            ResultatQuestionChoix rc = (ResultatQuestionChoix) r;
            for (Proposition p : ((QuestionChoix) r.getQuestion()).getPropositions()) {
                int n = rc.getNombreSelections(p);
                int pourcent = (nombreReponses == 0) ? 0 : Math.round(100f * n / nombreReponses);
                JPanel ligne = new JPanel(new BorderLayout(0, 5));
                ligne.setOpaque(false);
                ligne.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
                ligne.add(new JLabel(p.getLibelle()), BorderLayout.WEST);
                ligne.add(new JLabel(n + " (" + pourcent + " %)"), BorderLayout.EAST);
                ligne.add(new Style.Barre(pourcent), BorderLayout.SOUTH);
                ajouterAuDetail(ligne);
            }
        } else if (r instanceof ResultatQuestionOuverte) {
            List<String> l = ((ResultatQuestionOuverte) r).getTextes();
            if (l.isEmpty()) {
                ajouterAuDetail(new JLabel("(aucune réponse pour l'instant)"));
            }
            for (String t : l) {
                JTextArea texte = new JTextArea(t);
                texte.setEditable(false);
                texte.setLineWrap(true);
                texte.setWrapStyleWord(true);
                texte.setBackground(Style.FOND);
                texte.setForeground(Style.TEXTE);
                texte.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
                ajouterAuDetail(texte);
                detail.add(Box.createVerticalStrut(8));
            }
        }
        detail.revalidate();
        detail.repaint();
    }

    // vide la zone de détail et y met juste un titre
    private void viderDetail(String titre) {
        detail.removeAll();
        JLabel l = new JLabel(titre);
        l.setFont(l.getFont().deriveFont(java.awt.Font.BOLD, 15f));
        l.setForeground(Style.TEXTE);
        ajouterAuDetail(l);
        detail.add(Box.createVerticalStrut(10));
        detail.revalidate();
        detail.repaint();
    }

    private void ajouterAuDetail(JComponent c) {
        c.setAlignmentX(LEFT_ALIGNMENT);
        detail.add(c);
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
