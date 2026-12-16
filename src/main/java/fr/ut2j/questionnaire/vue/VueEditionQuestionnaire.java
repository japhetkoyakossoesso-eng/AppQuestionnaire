package fr.ut2j.questionnaire.vue;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JTree;
import javax.swing.ListSelectionModel;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;

import fr.ut2j.questionnaire.controleur.ControleurEdition;
import fr.ut2j.questionnaire.controleur.TypeQuestion;
import fr.ut2j.questionnaire.modele.questionnaire.ElementQuestionnaire;
import fr.ut2j.questionnaire.modele.questionnaire.Question;
import fr.ut2j.questionnaire.modele.questionnaire.QuestionChoixMultiple;
import fr.ut2j.questionnaire.modele.questionnaire.QuestionChoixUnique;
import fr.ut2j.questionnaire.modele.questionnaire.Questionnaire;
import fr.ut2j.questionnaire.modele.questionnaire.Section;

/**
 * L'écran où l'enquêteur construit ses questionnaires.
 *
 * À gauche la liste de ses questionnaires, au centre l'arbre des sections et
 * des questions (un JTree, ce qui colle bien avec le Composite), en bas les
 * boutons. Comme dans le cours, les méthodes privées « cliquer… » ne font que
 * lire ce que l'utilisateur a saisi et appeler le contrôleur. La vue ne
 * modifie jamais le modèle elle-même.
 */
public class VueEditionQuestionnaire extends JPanel {

    private static final long serialVersionUID = 1L;

    private ControleurEdition controleur;
    private Questionnaire questionnaire; // celui qui est affiché

    private DefaultListModel<Questionnaire> modeleListe = new DefaultListModel<>();
    private JList<Questionnaire> liste = new JList<>(modeleListe);
    private JLabel titre = new JLabel("Choisissez ou créez un questionnaire");
    private JTree arbre = new JTree(new DefaultMutableTreeNode());

    private JButton boutonNouveau = new JButton("Nouveau questionnaire");
    private JButton boutonSection = new JButton("Ajouter une section");
    private JButton boutonQuestion = new JButton("Ajouter une question");
    private JButton boutonMonter = new JButton("Monter");
    private JButton boutonDescendre = new JButton("Descendre");
    private JButton boutonSupprimer = new JButton("Supprimer");
    private JButton boutonOuvrir = new JButton("Ouvrir aux participants");

    public VueEditionQuestionnaire(ControleurEdition c) {
        this.controleur = c;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // --- à gauche : mes questionnaires ---
        JPanel gauche = new JPanel(new BorderLayout(5, 5));
        gauche.add(new JLabel("Mes questionnaires"), BorderLayout.NORTH);
        liste.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        liste.setCellRenderer(new RenduQuestionnaire());
        gauche.add(new JScrollPane(liste), BorderLayout.CENTER);
        gauche.add(boutonNouveau, BorderLayout.SOUTH);
        gauche.setPreferredSize(new java.awt.Dimension(240, 0));
        add(gauche, BorderLayout.WEST);

        // --- au centre : l'arbre ---
        JPanel centre = new JPanel(new BorderLayout(5, 5));
        titre.setFont(titre.getFont().deriveFont(16f));
        centre.add(titre, BorderLayout.NORTH);
        arbre.setCellRenderer(new RenduElement());
        arbre.setRootVisible(true);
        centre.add(new JScrollPane(arbre), BorderLayout.CENTER);
        add(centre, BorderLayout.CENTER);

        // --- en bas : les boutons d'édition ---
        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        boutons.add(boutonSection);
        boutons.add(boutonQuestion);
        boutons.add(boutonMonter);
        boutons.add(boutonDescendre);
        boutons.add(boutonSupprimer);
        boutons.add(boutonOuvrir);
        add(boutons, BorderLayout.SOUTH);

        // --- les actions de l'utilisateur ---
        liste.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && liste.getSelectedValue() != null
                    && liste.getSelectedValue() != questionnaire) {
                controleur.editer(liste.getSelectedValue());
            }
        });
        boutonNouveau.addActionListener(e -> cliquerNouveau());
        boutonSection.addActionListener(e -> cliquerAjouterSection());
        boutonQuestion.addActionListener(e -> cliquerAjouterQuestion());
        boutonMonter.addActionListener(e -> cliquerMonter());
        boutonDescendre.addActionListener(e -> cliquerDescendre());
        boutonSupprimer.addActionListener(e -> cliquerSupprimer());
        boutonOuvrir.addActionListener(e -> cliquerOuvrir());

        activerBoutons(false);
    }

    // ===================== appelées par le contrôleur =====================

    /** Remplit la liste de gauche. */
    public void afficherListe(List<Questionnaire> questionnaires) {
        modeleListe.clear();
        for (Questionnaire q : questionnaires) {
            modeleListe.addElement(q);
        }
        if (questionnaires.isEmpty()) {
            questionnaire = null;
            titre.setText("Vous n'avez pas encore de questionnaire, créez-en un");
            arbre.setModel(new DefaultTreeModel(new DefaultMutableTreeNode()));
            activerBoutons(false);
        }
    }

    /** Après la création, le choix ou l'ouverture d'un questionnaire (SD 2). */
    public void maj(Questionnaire q) {
        questionnaire = q;
        liste.setSelectedValue(q, true);
        liste.repaint();
        titre.setText(q.getTitre() + "  (" + libelleEtat(q) + ")");
        afficherArbre(q.getRacine());
        activerBoutons(q.estModifiable());
    }

    /** Après un ajout, un déplacement ou une suppression : on redessine l'arbre (SD 1). */
    public void maj(Section racine) {
        afficherArbre(racine);
    }

    public void afficherErreur(String message) {
        JOptionPane.showMessageDialog(this, message, "Impossible", JOptionPane.WARNING_MESSAGE);
    }

    // ===================== l'arbre =====================

    private void afficherArbre(Section racine) {
        DefaultMutableTreeNode noeud = construireNoeud(racine);
        arbre.setModel(new DefaultTreeModel(noeud));
        // on déplie tout, sinon l'enquêteur ne voit pas ce qu'il vient d'ajouter
        for (int i = 0; i < arbre.getRowCount(); i++) {
            arbre.expandRow(i);
        }
    }

    // on recopie le Composite dans des nœuds Swing, récursivement
    private DefaultMutableTreeNode construireNoeud(ElementQuestionnaire e) {
        DefaultMutableTreeNode n = new DefaultMutableTreeNode(e);
        if (e instanceof Section) {
            for (ElementQuestionnaire enfant : ((Section) e).getElements()) {
                n.add(construireNoeud(enfant));
            }
        }
        return n;
    }

    // l'élément sélectionné dans l'arbre, ou null
    private ElementQuestionnaire elementSelectionne() {
        TreePath chemin = arbre.getSelectionPath();
        if (chemin == null) {
            return null;
        }
        Object o = ((DefaultMutableTreeNode) chemin.getLastPathComponent()).getUserObject();
        return (o instanceof ElementQuestionnaire) ? (ElementQuestionnaire) o : null;
    }

    // la section où ajouter : celle sélectionnée, ou celle de la question sélectionnée, ou la racine
    private Section sectionSelectionnee() {
        ElementQuestionnaire e = elementSelectionne();
        if (e instanceof Section) {
            return (Section) e;
        }
        if (e != null && e.getParent() != null) {
            return e.getParent();
        }
        return questionnaire.getRacine();
    }

    // ===================== les actions de l'utilisateur =====================

    private void cliquerNouveau() {
        JTextField champTitre = new JTextField(25);
        JTextField champDescription = new JTextField(25);
        JPanel p = new JPanel(new GridLayout(0, 1));
        p.add(new JLabel("Titre :"));
        p.add(champTitre);
        p.add(new JLabel("Description (facultative) :"));
        p.add(champDescription);
        int rep = JOptionPane.showConfirmDialog(this, p, "Nouveau questionnaire", JOptionPane.OK_CANCEL_OPTION);
        if (rep == JOptionPane.OK_OPTION) {
            controleur.creerQuestionnaire(champTitre.getText().trim(), champDescription.getText().trim());
        }
    }

    private void cliquerAjouterSection() {
        Section parent = sectionSelectionnee();
        String t = JOptionPane.showInputDialog(this, "Titre de la section (elle sera ajoutée dans « "
                + parent.getLibelle() + " ») :");
        if (t != null) {
            controleur.ajouterSection(parent, t.trim());
        }
    }

    private void cliquerAjouterQuestion() {
        Section s = sectionSelectionnee();
        JComboBox<String> choixType = new JComboBox<>(new String[] { "Choix unique", "Choix multiple", "Ouverte" });
        JTextField champIntitule = new JTextField(30);
        JCheckBox caseObligatoire = new JCheckBox("Obligatoire");
        JTextArea zonePropositions = new JTextArea(5, 30);

        JPanel p = new JPanel(new BorderLayout(5, 5));
        JPanel haut = new JPanel(new GridLayout(0, 1));
        haut.add(new JLabel("Dans la section « " + s.getLibelle() + " »"));
        haut.add(choixType);
        haut.add(new JLabel("Intitulé :"));
        haut.add(champIntitule);
        haut.add(caseObligatoire);
        haut.add(new JLabel("Propositions, une par ligne (pas pour une question ouverte) :"));
        p.add(haut, BorderLayout.NORTH);
        p.add(new JScrollPane(zonePropositions), BorderLayout.CENTER);
        choixType.addActionListener(e -> zonePropositions.setEnabled(choixType.getSelectedIndex() != 2));

        int rep = JOptionPane.showConfirmDialog(this, p, "Ajouter une question", JOptionPane.OK_CANCEL_OPTION);
        if (rep != JOptionPane.OK_OPTION) {
            return;
        }
        TypeQuestion type;
        switch (choixType.getSelectedIndex()) {
            case 0: type = TypeQuestion.CHOIX_UNIQUE; break;
            case 1: type = TypeQuestion.CHOIX_MULTIPLE; break;
            default: type = TypeQuestion.OUVERTE;
        }
        List<String> propositions = new ArrayList<>();
        for (String ligne : zonePropositions.getText().split("\n")) {
            if (!ligne.isBlank()) {
                propositions.add(ligne.trim());
            }
        }
        controleur.ajouterQuestion(s, type, champIntitule.getText().trim(), caseObligatoire.isSelected(),
                propositions);
    }

    private void cliquerMonter() {
        ElementQuestionnaire e = elementSelectionne();
        controleur.monter(e);
        reselectionner(e);
    }

    private void cliquerDescendre() {
        ElementQuestionnaire e = elementSelectionne();
        controleur.descendre(e);
        reselectionner(e);
    }

    private void cliquerSupprimer() {
        ElementQuestionnaire e = elementSelectionne();
        if (e != null && e.getParent() != null) {
            int rep = JOptionPane.showConfirmDialog(this, "Supprimer « " + e.getLibelle() + " »"
                    + (e instanceof Section ? " et tout ce qu'elle contient" : "") + " ?",
                    "Supprimer", JOptionPane.YES_NO_OPTION);
            if (rep != JOptionPane.YES_OPTION) {
                return;
            }
        }
        controleur.supprimer(e);
    }

    private void cliquerOuvrir() {
        int rep = JOptionPane.showConfirmDialog(this,
                "Une fois ouvert, le questionnaire ne pourra plus être modifié. On continue ?",
                "Ouvrir le questionnaire", JOptionPane.YES_NO_OPTION);
        if (rep == JOptionPane.YES_OPTION) {
            controleur.ouvrirQuestionnaire(questionnaire);
        }
    }

    // après monter/descendre, on garde la sélection pour pouvoir cliquer plusieurs fois
    private void reselectionner(ElementQuestionnaire e) {
        for (int i = 0; i < arbre.getRowCount(); i++) {
            DefaultMutableTreeNode n = (DefaultMutableTreeNode) arbre.getPathForRow(i).getLastPathComponent();
            if (n.getUserObject() == e) {
                arbre.setSelectionRow(i);
                return;
            }
        }
    }

    private void activerBoutons(boolean modifiable) {
        boutonSection.setEnabled(modifiable);
        boutonQuestion.setEnabled(modifiable);
        boutonMonter.setEnabled(modifiable);
        boutonDescendre.setEnabled(modifiable);
        boutonSupprimer.setEnabled(modifiable);
        boutonOuvrir.setEnabled(modifiable);
    }

    static String libelleEtat(Questionnaire q) {
        switch (q.getEtat()) {
            case EN_CONSTRUCTION: return "en construction";
            case OUVERT: return "ouvert";
            default: return "clôturé";
        }
    }

    // ===================== petits rendus pour que ce soit lisible =====================

    /** Dans la liste : le titre suivi de l'état. */
    static class RenduQuestionnaire extends javax.swing.DefaultListCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                boolean isSelected, boolean cellHasFocus) {
            Questionnaire q = (Questionnaire) value;
            return super.getListCellRendererComponent(list, q.getTitre() + " (" + libelleEtat(q) + ")",
                    index, isSelected, cellHasFocus);
        }
    }

    /** Dans l'arbre : le type de la question devant son intitulé, et une étoile si elle est obligatoire. */
    static class RenduElement extends DefaultTreeCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTreeCellRendererComponent(JTree tree, Object value, boolean sel, boolean expanded,
                boolean leaf, int row, boolean hasFocus) {
            super.getTreeCellRendererComponent(tree, value, sel, expanded, leaf, row, hasFocus);
            Object o = ((DefaultMutableTreeNode) value).getUserObject();
            if (o instanceof Question) {
                Question q = (Question) o;
                String type = (q instanceof QuestionChoixUnique) ? "[choix unique] "
                        : (q instanceof QuestionChoixMultiple) ? "[choix multiple] " : "[ouverte] ";
                setText(type + q.getLibelle() + (q.estObligatoire() ? " *" : ""));
            } else if (o instanceof Section) {
                setText("§ " + ((Section) o).getLibelle());
            }
            return this;
        }
    }
}
