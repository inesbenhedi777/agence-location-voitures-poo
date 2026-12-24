package agence;

import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;

public class AgenceGUI extends JFrame {

    private static final Color NUIT = new Color(0x14213D);
    private static final Color FOND = new Color(0xEEF1F6);
    private static final Color BLEU = new Color(0x1D4ED8);
    private static final Color VERT = new Color(0x15803D);
    private static final Color ORANGE = new Color(0xB45309);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final Facturation facturation = new Facturation(Map.of(
            Gamme.ECONOMIQUE, new TarifEconomique(),
            Gamme.STANDARD, new TarifStandard(),
            Gamme.LUXE, new TarifLuxe()));
    private final AgenceFacade agence = new AgenceFacade(new Agence(), facturation);

    // Ce que l'écran affiche (Agence ne fournit pas la liste de ses véhicules)
    private final List<Vehicule> flotte = new ArrayList<>();
    private final Map<String, Location> enCours = new HashMap<>();
    private int prochainIdClient = 1;
    private double recettes = 0;

    private final DefaultTableModel modele = new DefaultTableModel(
            new String[]{"Immatriculation", "Véhicule", "Gamme", "État"}, 0) {
        @Override
        public boolean isCellEditable(int ligne, int colonne) { return false; }
    };
    private final JTable table = new JTable(modele);
    private final JLabel resume = new JLabel();

    private final JLabel titreFiche = new JLabel();
    private final JTextField champClient = new JTextField();
    private final JTextField champDate = new JTextField(LocalDate.now().format(DATE));
    private final JSpinner champDuree = new JSpinner(new SpinnerNumberModel(3, 1, 365, 1));
    private final Map<OptionAssurance, JCheckBox> cases = new EnumMap<>(OptionAssurance.class);
    private final JLabel prix = new JLabel();
    private final JButton boutonLouer = bouton("Louer ce véhicule", BLEU);
    private final JButton boutonRendre = bouton("Restituer et facturer", ORANGE);

    public AgenceGUI() {
        super("Agence de location de voitures");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(FOND);
        add(creerEntete(), BorderLayout.NORTH);
        add(creerTable(), BorderLayout.CENTER);
        add(creerFiche(), BorderLayout.EAST);

        ajouter("215 TU 4821", "Renault", "Clio", Gamme.ECONOMIQUE);
        ajouter("198 TU 1307", "Kia", "Picanto", Gamme.ECONOMIQUE);
        ajouter("221 TU 7754", "Peugeot", "508", Gamme.STANDARD);
        ajouter("209 TU 3390", "Volkswagen", "Passat", Gamme.STANDARD);
        ajouter("230 TU 1001", "Mercedes", "Classe E", Gamme.LUXE);
        table.setRowSelectionInterval(0, 0);

        setSize(1040, 600);
        setMinimumSize(new Dimension(900, 560));
        setLocationRelativeTo(null);
    }

    private JPanel creerEntete() {
        JPanel entete = new JPanel(new BorderLayout());
        entete.setBackground(NUIT);
        entete.setBorder(new EmptyBorder(16, 20, 16, 20));

        JLabel titre = new JLabel("Agence de location");
        titre.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));
        titre.setForeground(Color.WHITE);
        resume.setForeground(new Color(0xCBD5E1));

        JPanel textes = new JPanel(new GridLayout(2, 1, 0, 4));
        textes.setOpaque(false);
        textes.add(titre);
        textes.add(resume);

        JButton nouveau = bouton("Ajouter un véhicule", BLEU);
        nouveau.addActionListener(e -> saisirVehicule());
        JPanel droite = new JPanel(new GridBagLayout());
        droite.setOpaque(false);
        droite.add(nouveau);

        entete.add(textes, BorderLayout.WEST);
        entete.add(droite, BorderLayout.EAST);
        return entete;
    }

    private JScrollPane creerTable() {
        table.setRowHeight(44);
        table.setShowVerticalLines(false);
        table.setGridColor(FOND);
        table.setSelectionBackground(new Color(0xDBEAFE));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        table.getSelectionModel().addListSelectionListener(e -> actualiserFiche());

        table.getColumnModel().getColumn(0).setCellRenderer(new Plaque());
        table.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                           boolean focus, int l, int c) {
                super.getTableCellRendererComponent(t, v, sel, false, l, c);
                setForeground("Disponible".equals(v) ? VERT : ORANGE);
                setFont(getFont().deriveFont(Font.BOLD));
                return this;
            }
        });

        JScrollPane defilement = new JScrollPane(table);
        defilement.setBorder(new EmptyBorder(16, 16, 16, 8));
        defilement.setBackground(FOND);
        defilement.getViewport().setBackground(Color.WHITE);
        return defilement;
    }

    private JPanel creerFiche() {
        JPanel fiche = new JPanel();
        fiche.setLayout(new BoxLayout(fiche, BoxLayout.Y_AXIS));
        fiche.setBackground(Color.WHITE);
        fiche.setBorder(new EmptyBorder(20, 20, 20, 20));
        fiche.setPreferredSize(new Dimension(300, 0));

        titreFiche.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 17));
        empiler(fiche, titreFiche, 16);
        empiler(fiche, new JLabel("Nom du client"), 4);
        empiler(fiche, champClient, 10);
        empiler(fiche, new JLabel("Date de début (jj/mm/aaaa)"), 4);
        empiler(fiche, champDate, 10);
        empiler(fiche, new JLabel("Durée en jours"), 4);
        empiler(fiche, champDuree, 12);

        String[] noms = {"Vol (8 DT/jour)", "Bris de glace (4 DT/jour)", "Tous risques (15 DT/jour)"};
        for (OptionAssurance option : OptionAssurance.values()) {
            JCheckBox boite = new JCheckBox(noms[option.ordinal()]);
            boite.setOpaque(false);
            boite.addActionListener(e -> actualiserPrix());
            cases.put(option, boite);
            empiler(fiche, boite, 2);
        }
        champDuree.addChangeListener(e -> actualiserPrix());

        prix.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
        prix.setForeground(NUIT);
        fiche.add(Box.createVerticalStrut(14));
        empiler(fiche, prix, 14);
        empiler(fiche, boutonLouer, 8);
        empiler(fiche, boutonRendre, 0);

        boutonLouer.addActionListener(e -> louer());
        boutonRendre.addActionListener(e -> restituer());
        return fiche;
    }

    private static void empiler(JPanel panneau, JComponent element, int espace) {
        element.setAlignmentX(LEFT_ALIGNMENT);
        element.setMaximumSize(new Dimension(Integer.MAX_VALUE, element.getPreferredSize().height + 8));
        panneau.add(element);
        panneau.add(Box.createVerticalStrut(espace));
    }

    private static JButton bouton(String texte, Color couleur) {
        JButton b = new JButton(texte);
        b.setBackground(couleur);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setBorder(new EmptyBorder(10, 16, 10, 16));
        return b;
    }

    private Vehicule selection() {
        int ligne = table.getSelectedRow();
        return ligne < 0 ? null : flotte.get(ligne);
    }

    private Set<OptionAssurance> options() {
        Set<OptionAssurance> choisies = EnumSet.noneOf(OptionAssurance.class);
        cases.forEach((option, boite) -> {
            if (boite.isSelected()) choisies.add(option);
        });
        return choisies;
    }

    private void actualiserFiche() {
        Vehicule v = selection();
        if (v == null) return;
        boolean libre = v.estDisponible();
        titreFiche.setText(v.getMarque() + " " + v.getModele());

        Location l = enCours.get(v.getImmatriculation());
        champClient.setText(libre ? "" : l.getClient().getNom());
        champDate.setText((libre ? LocalDate.now() : l.getDateDebut()).format(DATE));
        champDuree.setValue(libre ? 3 : l.getDureeJours());
        cases.forEach((option, boite) -> {
            boite.setSelected(!libre && l.getOptions().contains(option));
            boite.setEnabled(libre);
        });
        champClient.setEnabled(libre);
        champDate.setEnabled(libre);
        champDuree.setEnabled(libre);
        boutonLouer.setVisible(libre);
        boutonRendre.setVisible(!libre);
        actualiserPrix();
    }

    /** Montant calculé par Facturation, sur une location d'essai non enregistrée. */
    private double montant(Vehicule v, int jours, Set<OptionAssurance> choisies) {
        return facturation.calculerMontant(Location.builder()
                .client(new Client(0, "Devis")).vehicule(v).dateDebut(LocalDate.now())
                .dureeJours(jours).options(choisies).build());
    }

    private void actualiserPrix() {
        Vehicule v = selection();
        if (v != null) {
            prix.setText(String.format("Total : %.2f DT", montant(v, (int) champDuree.getValue(), options())));
        }
    }

    private void louer() {
        Vehicule v = selection();
        if (v == null) return;
        try {
            Client client = new Client(prochainIdClient, champClient.getText().trim());
            LocalDate debut = LocalDate.parse(champDate.getText().trim(), DATE);
            Location l = agence.louer(client, v.getImmatriculation(), debut,
                    (int) champDuree.getValue(), options());
            prochainIdClient++;
            enCours.put(v.getImmatriculation(), l);
            actualiserEcran();
        } catch (DateTimeParseException e) {
            erreur("Écrivez la date au format jj/mm/aaaa.");
        } catch (AgenceException | IllegalArgumentException e) {
            erreur(e.getMessage());
        }
    }

    private void restituer() {
        Vehicule v = selection();
        if (v == null) return;
        try {
            Facture facture = agence.restituer(v.getImmatriculation());
            enCours.remove(v.getImmatriculation());
            recettes += facture.getMontantTotal();
            actualiserEcran();
            afficherFacture(facture);
        } catch (AgenceException e) {
            erreur(e.getMessage());
        }
    }

    private void afficherFacture(Facture facture) {
        Location l = facture.getLocation();
        Vehicule v = l.getVehicule();
        int jours = l.getDureeJours();
        double base = montant(v, jours, Set.of());
        double sansReduction = montant(v, 1, Set.of()) * jours;

        StringBuilder texte = new StringBuilder();
        texte.append("Facture n° ").append(l.getIdLocation())
                .append("\nClient : ").append(l.getClient().getNom())
                .append("\n").append(v.getMarque()).append(" ").append(v.getModele())
                .append(" (").append(v.getImmatriculation()).append(")")
                .append("\nÀ partir du ").append(l.getDateDebut().format(DATE))
                .append(", ").append(jours).append(" jour(s)\n\n")
                .append(String.format("Location : %.2f DT%n", sansReduction));
        if (sansReduction - base > 0.001) {
            texte.append(String.format("Réduction durée : -%.2f DT%n", sansReduction - base));
        }
        for (OptionAssurance option : l.getOptions()) {
            texte.append(String.format("%s : %.2f DT%n", cases.get(option).getText().split(" \\(")[0],
                    montant(v, jours, Set.of(option)) - base));
        }
        texte.append(String.format("%nTotal : %.2f DT", facture.getMontantTotal()));
        JOptionPane.showMessageDialog(this, texte.toString(), "Facture", JOptionPane.PLAIN_MESSAGE);
    }

    private void saisirVehicule() {
        JTextField immat = new JTextField();
        JTextField marque = new JTextField();
        JTextField nom = new JTextField();
        JComboBox<Gamme> gamme = new JComboBox<>(Gamme.values());
        Object[] champs = {"Immatriculation", immat, "Marque", marque, "Modèle", nom, "Gamme", gamme};
        if (JOptionPane.showConfirmDialog(this, champs, "Ajouter un véhicule",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            ajouter(immat.getText().trim(), marque.getText().trim(), nom.getText().trim(),
                    (Gamme) gamme.getSelectedItem());
        }
    }

    private void ajouter(String immat, String marque, String nom, Gamme gamme) {
        try {
            flotte.add(agence.enregistrerVehicule(immat, marque, nom, gamme));
            actualiserEcran();
            table.setRowSelectionInterval(flotte.size() - 1, flotte.size() - 1);
        } catch (AgenceException | IllegalArgumentException e) {
            erreur(e.getMessage());
        }
    }

    private void actualiserEcran() {
        int ligne = table.getSelectedRow();
        modele.setRowCount(0);
        for (Vehicule v : flotte) {
            modele.addRow(new Object[]{v.getImmatriculation(), v.getMarque() + " " + v.getModele(),
                    v.getGamme(), v.estDisponible() ? "Disponible" : "Loué"});
        }
        if (ligne >= 0) table.setRowSelectionInterval(ligne, ligne);
        resume.setText(String.format("%d véhicules, %d disponibles, %d loués. Recettes : %.2f DT",
                flotte.size(), flotte.size() - enCours.size(), enCours.size(), recettes));
    }

    private void erreur(String message) {
        JOptionPane.showMessageDialog(this, message, "Action impossible", JOptionPane.ERROR_MESSAGE);
    }

    /** Affiche l'immatriculation comme une plaque. */
    private static class Plaque extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                       boolean focus, int l, int c) {
            super.getTableCellRendererComponent(t, v, sel, false, l, c);
            setHorizontalAlignment(CENTER);
            setFont(new Font(Font.MONOSPACED, Font.BOLD, 14));
            setForeground(Color.WHITE);
            setBackground(sel ? t.getSelectionBackground() : Color.WHITE);
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            g.setColor(getBackground());
            g.fillRect(0, 0, getWidth(), getHeight());
            g.setColor(new Color(0x111827));
            g.fillRoundRect(8, 8, getWidth() - 16, getHeight() - 16, 8, 8);
            setOpaque(false);
            super.paintComponent(g);
            setOpaque(true);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AgenceGUI().setVisible(true));
    }
}