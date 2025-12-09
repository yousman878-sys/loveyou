package com.agenda.view;

import com.agenda.controller.AgendaController;
import com.agenda.model.Agenda;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class AgendaView extends JFrame {
    private final AgendaController controller;
    private final AgendaPanel panelListe;
    private final HebdoPanelNew panelHebdo;
    private final MensuelPanel panelMensuel;
    private final JLabel statusLabel;
    private final Set<String> reminded = new HashSet<>();
    private final Timer reminderTimer;
    private final JTabbedPane tabs;

    public AgendaView() {
        setTitle("🗓️ PlannerPro - Organisateur Personnel");
        setSize(1080, 720);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(ModernUI.WINDOW_BG);

        controller = new AgendaController();
        panelListe = new AgendaPanel(controller.getEvenements());
        panelHebdo = new HebdoPanelNew(controller);
        panelMensuel = new MensuelPanel(controller);

        tabs = buildTabs();

        JButton ajouterBtn = new JButton("➕ NOUVEL EVENEMENT");
        ModernUI.stylePrimaryButton(ajouterBtn);
        ajouterBtn.addActionListener(e -> {
            AgendaForm form = new AgendaForm(this);
            form.setVisible(true);
            if (form.estValide()) {
                Agenda evt = form.getEvenement();
                controller.ajouterEvenement(evt);
                actualiserToutesLesVues();
            }
        });

        JButton aideBtn = new JButton("📖 MANUEL");
        ModernUI.stylePrimaryButton(aideBtn);
        aideBtn.addActionListener(e -> {
            JOptionPane.showMessageDialog(this,
                "📖 Guide d'utilisation - Gestionnaire d'Événements Pro\n\n" +
                "🎯 Créer un événement :\n" +
                "- Cliquez sur « ➕ Ajouter un événement ».\n" +
                "- Remplissez le formulaire et validez.\n\n" +
                "*️ Vue Mensuelle :\n" +
                "- Clic gauche : ajouter un événement.\n" +
                "- Clic droit : supprimer un événement.\n\n" +
                "* Vue Hebdomadaire :\n" +
                "- Clic gauche : ajouter un événement.\n" +
                "- Clic droit : supprimer un événement.\n\n" +
                "* Vue Liste :\n" +
                "- Affiche les événements du jour.\n\n" +
                "* Astuce :\n" +
                "- Les événements sont triés par heure.",
                "Aide", JOptionPane.INFORMATION_MESSAGE);
        });

        JPanel headerSection = buildHeaderSection(aideBtn, ajouterBtn);
        JPanel chipsStrip = buildInfoStrip();
        JPanel northWrapper = new JPanel(new BorderLayout());
        northWrapper.setBackground(ModernUI.WINDOW_BG);
        northWrapper.add(headerSection, BorderLayout.NORTH);
        northWrapper.add(chipsStrip, BorderLayout.CENTER);
        getContentPane().add(northWrapper, BorderLayout.NORTH);

        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.setBackground(ModernUI.WINDOW_BG);
        centerWrapper.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        centerWrapper.add(tabs, BorderLayout.CENTER);
        getContentPane().add(centerWrapper, BorderLayout.CENTER);

        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(ModernUI.CARD_BG);
        statusBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, ModernUI.OUTLINE));
        statusLabel = new JLabel("Prêt");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        statusBar.add(statusLabel, BorderLayout.WEST);
        getContentPane().add(statusBar, BorderLayout.SOUTH);

        registerShortcuts();

        reminderTimer = new Timer(60_000, e -> checkReminders());
        reminderTimer.setInitialDelay(5_000);
        reminderTimer.start();

        setVisible(true);
    }

    private JTabbedPane buildTabs() {
        JTabbedPane pane = new JTabbedPane();
        pane.setBackground(ModernUI.CARD_BG);
        pane.setForeground(ModernUI.PRIMARY_TEXT);
        pane.setFont(new Font("Segoe UI Semibold", Font.BOLD, 13));
        pane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ModernUI.OUTLINE),
                BorderFactory.createEmptyBorder(0, 0, 0, 0)));
        pane.setFocusable(false);
        pane.addTab("⚡ VUE RAPIDE", panelListe);
        pane.addTab("📊 PLANNING 7J", panelHebdo);
        pane.addTab("🗓️ CALENDRIER", panelMensuel);
        return pane;
    }

    public void actualiserToutesLesVues() {
        panelListe.mettreAJour(controller.getEvenements());
        panelHebdo.actualiser();
        panelMensuel.actualiser();
    }
    
    public AgendaController getController() {
        return controller;
    }

    public void notifierAction(String message) {
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(this, message);
            setStatus("Dernière action : " + message);
        });
    }

    public void setStatus(String message) {
        SwingUtilities.invokeLater(() -> statusLabel.setText(message));
    }

    private void registerShortcuts() {
        var pane = getRootPane();
        var im = pane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        var am = pane.getActionMap();

        im.put(KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_N, java.awt.event.InputEvent.CTRL_DOWN_MASK), "nouveau");
        am.put("nouveau", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                AgendaForm form = new AgendaForm(AgendaView.this);
                form.setVisible(true);
                if (form.estValide()) {
                    controller.ajouterEvenement(form.getEvenement());
                    actualiserToutesLesVues();
                    notifierAction("Nouvel événement ajouté avec succès.");
                }
            }
        });

        im.put(KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_DELETE, 0), "supprimerSelection");
        am.put("supprimerSelection", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                Agenda sel = getSelectedEventFromActiveTab();
                if (sel != null) {
                    int choix = JOptionPane.showConfirmDialog(AgendaView.this,
                            "Voulez-vous vraiment supprimer cet événement ?",
                            "Confirmation", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                    if (choix == JOptionPane.YES_OPTION) {
                        controller.supprimerEvenement(sel.getDate(), sel.getTitre());
                        actualiserToutesLesVues();
                        JOptionPane.showMessageDialog(
                                AgendaView.this,
                                "L'événement a été supprimé avec succès.",
                                "Suppression confirmée",
                                JOptionPane.INFORMATION_MESSAGE
                        );
                        setStatus("L'événement a été supprimé avec succès.");
                    }
                } else {
                    setStatus("Aucun événement sélectionné");
                }
            }
        });
    }

    public Agenda getSelectedEventFromActiveTab() {
        Component selected = tabs.getSelectedComponent();
        if (selected instanceof AgendaPanel agendaPanel) return agendaPanel.getSelectedEvent();
        if (selected instanceof HebdoPanelNew hebdoPanelNew) return hebdoPanelNew.getSelectedEvent();
        if (selected instanceof MensuelPanel mensuelPanel) return mensuelPanel.getSelectedEvent();
        return null;
    }

    private void checkReminders() {
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        for (Agenda evt : controller.getEvenements()) {
            try {
                if (evt.getDate() == null || evt.getHeure() == null) continue;
                java.time.LocalTime lt = java.time.LocalTime.parse(evt.getHeure());
                java.time.LocalDateTime when = java.time.LocalDateTime.of(evt.getDate(), lt);
                long minutes = java.time.Duration.between(now, when).toMinutes();
                String key = evt.getDate() + "|" + evt.getHeure() + "|" + evt.getTitre();
                if (minutes > 0 && minutes <= 60 && !reminded.contains(key)) {
                    reminded.add(key);
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(AgendaView.this,
                                "Rappel : L'événement '" + evt.getTitre() + "' commence dans " + minutes + " min.",
                                "Rappel", JOptionPane.INFORMATION_MESSAGE);
                        setStatus("Rappel : '" + evt.getTitre() + "' dans " + minutes + " min");
                    });
                }
            } catch (Exception ignored) {}
        }
    }

    private JPanel buildHeaderSection(JButton aideBtn, JButton ajouterBtn) {
        GradientHeaderPanel hero = new GradientHeaderPanel();
        hero.setLayout(new BorderLayout());
        hero.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));

        JPanel textBlock = new JPanel();
        textBlock.setOpaque(false);
        textBlock.setLayout(new BoxLayout(textBlock, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("PlannerPro");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Nouvelle présentation, même fiabilité pour vos rendez-vous.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(new Color(255, 255, 255, 200));

        LocalDate today = LocalDate.now();
        String dayLabel = capitalize(today.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.FRENCH));
        String formatted = today.format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.FRENCH));
        JLabel dateLabel = new JLabel("Aujourd'hui · " + dayLabel + " " + formatted);
        dateLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        dateLabel.setForeground(new Color(255, 255, 255, 230));

        textBlock.add(title);
        textBlock.add(Box.createVerticalStrut(6));
        textBlock.add(subtitle);
        textBlock.add(Box.createVerticalStrut(12));
        textBlock.add(dateLabel);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        actions.setOpaque(false);
        actions.add(aideBtn);
        actions.add(ajouterBtn);

        hero.add(textBlock, BorderLayout.CENTER);
        hero.add(actions, BorderLayout.EAST);
        return hero;
    }

    private JPanel buildInfoStrip() {
        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        wrapper.setBackground(ModernUI.WINDOW_BG);
        wrapper.setBorder(BorderFactory.createEmptyBorder(14, 26, 6, 26));

        wrapper.add(ModernUI.createInfoChip("⏱️", "Rappels actifs", "Vérification toutes les 60 minutes"));
        wrapper.add(ModernUI.createInfoChip("🖱️", "Glisser-déposer", "Déplacez vos créneaux hebdo et mensuels"));
        wrapper.add(ModernUI.createInfoChip("⌨️", "Raccourcis", "Ctrl+N pour créer · Suppr pour retirer"));
        return wrapper;
    }

    private String capitalize(String text) {
        if (text == null || text.isEmpty()) return text;
        return text.substring(0, 1).toUpperCase(Locale.FRENCH) + text.substring(1);
    }

    private static class GradientHeaderPanel extends JPanel {
        GradientHeaderPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            GradientPaint paint = new GradientPaint(
                    0, 0, new Color(28, 41, 59),
                    getWidth(), getHeight(), new Color(72, 104, 150));
            g2.setPaint(paint);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
