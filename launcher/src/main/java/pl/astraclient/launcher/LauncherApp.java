package pl.astraclient.launcher;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.prefs.Preferences;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class LauncherApp {
    private static final Color BG = new Color(7, 11, 20);
    private static final Color SIDEBAR = new Color(9, 15, 27);
    private static final Color PANEL = new Color(13, 21, 36);
    private static final Color PANEL_LIGHT = new Color(18, 30, 50);
    private static final Color LINE = new Color(30, 45, 68);
    private static final Color TEXT = new Color(240, 244, 252);
    private static final Color MUTED = new Color(133, 148, 173);
    private static final Color BLUE = new Color(75, 135, 255);
    private static final Color CYAN = new Color(91, 178, 255);

    private LauncherApp() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Keep Swing's default look and feel if the system one is unavailable.
            }
            new LauncherFrame().setVisible(true);
        });
    }

    private static final class LauncherFrame extends JFrame {
        private final Preferences preferences = Preferences.userNodeForPackage(LauncherApp.class);
        private final List<VersionInfo> versions = loadVersions();
        private final CardLayout pageLayout = new CardLayout();
        private final JPanel pageCards = new JPanel(pageLayout);
        private final JLabel footerStatus = new JLabel("ASTRA CLIENT  •  READY");
        private final List<SidebarButton> navButtons = new ArrayList<>();
        private HomePage homePage;
        private String selectedVersion;

        private LauncherFrame() {
            super("ASTRA CLIENT");
            selectedVersion = preferences.get("selectedVersion", "1.21.11");
            if (findVersion(selectedVersion) == null && !versions.isEmpty()) {
                selectedVersion = versions.get(versions.size() - 1).id;
            }

            setUndecorated(true);
            setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            setMinimumSize(new Dimension(960, 640));
            setSize(1160, 760);
            setLocationRelativeTo(null);
            setContentPane(buildWindow());
        }

        private JPanel buildWindow() {
            JPanel window = new JPanel(new BorderLayout());
            window.setBackground(BG);
            window.setBorder(BorderFactory.createLineBorder(new Color(36, 52, 78)));

            window.add(buildTitleBar(), BorderLayout.NORTH);

            JPanel body = new JPanel(new BorderLayout());
            body.add(buildSidebar(), BorderLayout.WEST);
            body.add(buildPages(), BorderLayout.CENTER);
            window.add(body, BorderLayout.CENTER);

            JPanel footer = new JPanel(new BorderLayout());
            footer.setBackground(new Color(10, 15, 26));
            footer.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(1, 0, 0, 0, LINE),
                    new EmptyBorder(9, 20, 9, 20)
            ));
            footerStatus.setForeground(new Color(116, 137, 171));
            footerStatus.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            footer.add(footerStatus, BorderLayout.WEST);
            JLabel build = new JLabel("ASTRA 0.1.0  /  PREVIEW");
            build.setForeground(new Color(116, 137, 171));
            build.setFont(new Font("Segoe UI", Font.BOLD, 10));
            footer.add(build, BorderLayout.EAST);
            window.add(footer, BorderLayout.SOUTH);

            return window;
        }

        private JPanel buildTitleBar() {
            JPanel bar = new JPanel(new BorderLayout());
            bar.setPreferredSize(new Dimension(100, 48));
            bar.setBackground(new Color(10, 15, 26));
            bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, LINE));

            JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
            brand.setOpaque(false);
            JLabel mark = new JLabel("A");
            mark.setHorizontalAlignment(SwingConstants.CENTER);
            mark.setOpaque(true);
            mark.setBackground(BLUE);
            mark.setForeground(Color.WHITE);
            mark.setFont(new Font("Segoe UI", Font.BOLD, 15));
            mark.setPreferredSize(new Dimension(27, 27));
            JLabel title = new JLabel("ASTRA CLIENT");
            title.setForeground(TEXT);
            title.setFont(new Font("Segoe UI", Font.BOLD, 12));
            JLabel preview = new JLabel("MINECRAFT CLIENT");
            preview.setForeground(MUTED);
            preview.setFont(new Font("Segoe UI", Font.PLAIN, 9));
            brand.add(mark);
            brand.add(title);
            brand.add(preview);
            bar.add(brand, BorderLayout.WEST);

            JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 7));
            controls.setOpaque(false);
            JButton minimize = windowControl("—");
            minimize.addActionListener(event -> setState(Frame.ICONIFIED));
            JButton close = windowControl("×");
            close.addActionListener(event -> dispose());
            controls.add(minimize);
            controls.add(close);
            bar.add(controls, BorderLayout.EAST);

            MouseAdapter drag = new MouseAdapter() {
                private Point offset;

                @Override
                public void mousePressed(MouseEvent event) {
                    offset = event.getPoint();
                }

                @Override
                public void mouseDragged(MouseEvent event) {
                    if (offset != null) {
                        Point screen = event.getLocationOnScreen();
                        setLocation(screen.x - offset.x, screen.y - offset.y);
                    }
                }
            };
            bar.addMouseListener(drag);
            bar.addMouseMotionListener(drag);
            brand.addMouseListener(drag);
            brand.addMouseMotionListener(drag);
            return bar;
        }

        private JButton windowControl(String text) {
            JButton button = new JButton(text);
            button.setForeground(MUTED);
            button.setBackground(PANEL);
            button.setFont(new Font("Segoe UI", Font.BOLD, 15));
            button.setPreferredSize(new Dimension(34, 30));
            button.setFocusPainted(false);
            button.setBorderPainted(false);
            button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            button.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent event) {
                    button.setBackground(text.equals("×") ? new Color(170, 55, 70) : PANEL_LIGHT);
                    button.setForeground(TEXT);
                }

                @Override
                public void mouseExited(MouseEvent event) {
                    button.setBackground(PANEL);
                    button.setForeground(MUTED);
                }
            });
            return button;
        }

        private JPanel buildSidebar() {
            JPanel sidebar = new JPanel();
            sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
            sidebar.setBackground(SIDEBAR);
            sidebar.setPreferredSize(new Dimension(214, 100));
            sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, LINE));

            JPanel logo = new JPanel();
            logo.setOpaque(false);
            logo.setLayout(new BoxLayout(logo, BoxLayout.Y_AXIS));
            logo.setBorder(new EmptyBorder(27, 21, 30, 18));
            logo.setAlignmentX(Component.LEFT_ALIGNMENT);

            JPanel brandLine = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 0));
            brandLine.setOpaque(false);
            JLabel mark = new JLabel("A");
            mark.setHorizontalAlignment(SwingConstants.CENTER);
            mark.setOpaque(true);
            mark.setBackground(BLUE);
            mark.setForeground(Color.WHITE);
            mark.setFont(new Font("Segoe UI", Font.BOLD, 17));
            mark.setPreferredSize(new Dimension(32, 32));
            JLabel name = new JLabel("ASTRA");
            name.setForeground(TEXT);
            name.setFont(new Font("Segoe UI", Font.BOLD, 23));
            brandLine.add(mark);
            brandLine.add(name);

            JLabel sub = new JLabel("CLIENT PLATFORM");
            sub.setForeground(MUTED);
            sub.setFont(new Font("Segoe UI", Font.BOLD, 9));
            sub.setBorder(new EmptyBorder(8, 2, 0, 0));
            logo.add(brandLine);
            logo.add(sub);
            sidebar.add(logo);

            JLabel section = new JLabel("WORKSPACE");
            section.setForeground(new Color(91, 110, 139));
            section.setFont(new Font("Segoe UI", Font.BOLD, 9));
            section.setBorder(new EmptyBorder(7, 22, 12, 0));
            section.setAlignmentX(Component.LEFT_ALIGNMENT);
            sidebar.add(section);

            addNavigation(sidebar, "◈", "GRAJ", "home");
            addNavigation(sidebar, "▦", "WERSJE", "versions");
            addNavigation(sidebar, "⚙", "USTAWIENIA", "settings");
            navButtons.get(0).setNavSelected(true);

            sidebar.add(Box.createVerticalGlue());

            JPanel bottomCard = new JPanel();
            bottomCard.setLayout(new BoxLayout(bottomCard, BoxLayout.Y_AXIS));
            bottomCard.setBackground(new Color(13, 23, 39));
            bottomCard.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(LINE),
                    new EmptyBorder(13, 13, 13, 13)
            ));
            bottomCard.setAlignmentX(Component.LEFT_ALIGNMENT);
            bottomCard.setMaximumSize(new Dimension(180, 90));

            JLabel status = new JLabel("●  SYSTEM READY");
            status.setForeground(new Color(104, 210, 165));
            status.setFont(new Font("Segoe UI", Font.BOLD, 9));
            JLabel version = new JLabel("ASTRA  /  BUILD 0.1.0");
            version.setForeground(MUTED);
            version.setFont(new Font("Segoe UI", Font.PLAIN, 9));
            bottomCard.add(status);
            bottomCard.add(Box.createVerticalStrut(7));
            bottomCard.add(version);

            JPanel bottomWrap = new JPanel(new BorderLayout());
            bottomWrap.setOpaque(false);
            bottomWrap.setBorder(new EmptyBorder(0, 16, 18, 16));
            bottomWrap.add(bottomCard, BorderLayout.CENTER);
            bottomWrap.setAlignmentX(Component.LEFT_ALIGNMENT);
            sidebar.add(bottomWrap);
            return sidebar;
        }

        private void addNavigation(JPanel sidebar, String icon, String label, String page) {
            SidebarButton button = new SidebarButton(icon + "    " + label);
            button.setAlignmentX(Component.LEFT_ALIGNMENT);
            button.addActionListener(event -> {
                pageLayout.show(pageCards, page);
                for (SidebarButton item : navButtons) {
                    item.setNavSelected(item == button);
                }
                footerStatus.setText("READY  /  " + label);
            });
            navButtons.add(button);
            sidebar.add(button);
        }

        private JPanel buildPages() {
            homePage = new HomePage();
            pageCards.setBackground(BG);
            pageCards.add(homePage, "home");
            pageCards.add(new VersionsPage(), "versions");
            pageCards.add(new SettingsPage(), "settings");
            return pageCards;
        }

        private void chooseVersion(VersionInfo version) {
            selectedVersion = version.id;
            preferences.put("selectedVersion", selectedVersion);
            if (homePage != null) {
                homePage.refreshVersion();
            }
            footerStatus.setText("WYBRANO WERSJĘ  /  " + selectedVersion);
        }

        private VersionInfo findVersion(String id) {
            for (VersionInfo version : versions) {
                if (version.id.equals(id)) {
                    return version;
                }
            }
            return null;
        }

        private JPanel pageBase(String title, String subtitle) {
            JPanel page = new JPanel(new BorderLayout(0, 22));
            page.setBackground(BG);
            page.setBorder(new EmptyBorder(30, 34, 28, 34));

            JPanel heading = new JPanel();
            heading.setOpaque(false);
            heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
            JLabel titleLabel = new JLabel(title);
            titleLabel.setForeground(TEXT);
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 25));
            JLabel subtitleLabel = new JLabel(subtitle);
            subtitleLabel.setForeground(MUTED);
            subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            heading.add(titleLabel);
            heading.add(Box.createVerticalStrut(5));
            heading.add(subtitleLabel);
            page.add(heading, BorderLayout.NORTH);
            return page;
        }

        private final class HomePage extends JPanel {
            private final JComboBox<VersionInfo> versionPicker = new JComboBox<>(versions.toArray(new VersionInfo[0]));

            private HomePage() {
                setLayout(new BorderLayout(0, 25));
                setBackground(BG);
                setBorder(new EmptyBorder(34, 36, 30, 36));

                JPanel heading = new JPanel();
                heading.setOpaque(false);
                heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));

                JLabel eyebrow = new JLabel("OVERVIEW  /  ASTRA CLIENT");
                eyebrow.setForeground(CYAN);
                eyebrow.setFont(new Font("Segoe UI", Font.BOLD, 10));

                JLabel title = new JLabel("Witaj w ASTRA.");
                title.setForeground(TEXT);
                title.setFont(new Font("Segoe UI", Font.BOLD, 29));

                JLabel subtitle = new JLabel("Wszystko, czego potrzebujesz do swojej rozgrywki, w jednym miejscu.");
                subtitle.setForeground(MUTED);
                subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));

                heading.add(eyebrow);
                heading.add(Box.createVerticalStrut(9));
                heading.add(title);
                heading.add(Box.createVerticalStrut(6));
                heading.add(subtitle);
                add(heading, BorderLayout.NORTH);

                JPanel content = new JPanel();
                content.setOpaque(false);
                content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

                HeroPanel hero = new HeroPanel();
                hero.setLayout(new BorderLayout(20, 10));
                hero.setBorder(new EmptyBorder(26, 28, 26, 28));
                hero.setPreferredSize(new Dimension(700, 285));
                hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 285));

                JPanel copy = new JPanel();
                copy.setOpaque(false);
                copy.setLayout(new BoxLayout(copy, BoxLayout.Y_AXIS));

                JLabel badge = new JLabel("  ASTRA LAUNCHER  •  PREVIEW  ");
                badge.setOpaque(true);
                badge.setBackground(new Color(34, 58, 91));
                badge.setForeground(new Color(164, 202, 255));
                badge.setFont(new Font("Segoe UI", Font.BOLD, 9));
                badge.setBorder(new EmptyBorder(7, 2, 7, 2));
                badge.setAlignmentX(Component.LEFT_ALIGNMENT);

                JLabel heroTitle = new JLabel("<html><div style='width:320px'>Jedno miejsce.<br>Wiele możliwości.</div></html>");
                heroTitle.setForeground(TEXT);
                heroTitle.setFont(new Font("Segoe UI", Font.BOLD, 29));

                JLabel heroSub = new JLabel("<html><div style='width:320px'>Wybierz wersję Minecrafta, przygotuj profil i miej swoje ustawienia zawsze pod ręką.</div></html>");
                heroSub.setForeground(new Color(169, 184, 207));
                heroSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));

                JPanel miniStats = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
                miniStats.setOpaque(false);
                JLabel statOne = miniStat("14 WYDAŃ");
                JLabel statTwo = miniStat("3 SEKCJE");
                JLabel statThree = miniStat("DARK UI");
                miniStats.add(statOne);
                miniStats.add(Box.createHorizontalStrut(9));
                miniStats.add(statTwo);
                miniStats.add(Box.createHorizontalStrut(9));
                miniStats.add(statThree);

                copy.add(badge);
                copy.add(Box.createVerticalStrut(19));
                copy.add(heroTitle);
                copy.add(Box.createVerticalStrut(9));
                copy.add(heroSub);
                copy.add(Box.createVerticalStrut(19));
                copy.add(miniStats);
                hero.add(copy, BorderLayout.CENTER);

                JPanel chooser = new JPanel();
                chooser.setLayout(new BoxLayout(chooser, BoxLayout.Y_AXIS));
                chooser.setBackground(new Color(10, 18, 32));
                chooser.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(43, 64, 94)),
                        new EmptyBorder(17, 17, 17, 17)
                ));
                chooser.setPreferredSize(new Dimension(238, 220));
                chooser.setMinimumSize(new Dimension(220, 220));
                chooser.setMaximumSize(new Dimension(238, 220));

                JLabel chooserEyebrow = new JLabel("GAME CONFIGURATION");
                chooserEyebrow.setForeground(MUTED);
                chooserEyebrow.setFont(new Font("Segoe UI", Font.BOLD, 9));

                JLabel chooserTitle = new JLabel("Wybierz wersję");
                chooserTitle.setForeground(TEXT);
                chooserTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));

                JLabel versionLabel = new JLabel("WERSJA MINECRAFT");
                versionLabel.setForeground(new Color(147, 164, 190));
                versionLabel.setFont(new Font("Segoe UI", Font.BOLD, 9));

                styleCombo(versionPicker);
                versionPicker.setPreferredSize(new Dimension(200, 39));
                versionPicker.setMaximumSize(new Dimension(Integer.MAX_VALUE, 39));
                versionPicker.setAlignmentX(Component.LEFT_ALIGNMENT);
                versionPicker.addActionListener(event -> {
                    VersionInfo selected = (VersionInfo) versionPicker.getSelectedItem();
                    if (selected != null) {
                        chooseVersion(selected);
                    }
                });

                RoundedButton launch = new RoundedButton("URUCHOM MINECRAFT   →", true);
                launch.setPreferredSize(new Dimension(200, 43));
                launch.setMaximumSize(new Dimension(Integer.MAX_VALUE, 43));
                launch.setAlignmentX(Component.LEFT_ALIGNMENT);
                launch.addActionListener(event -> {
                    footerStatus.setText("PREVIEW  /  URUCHAMIANIE GRY W PRZYGOTOWANIU");
                    JOptionPane.showMessageDialog(
                            LauncherFrame.this,
                            "Launcher ASTRA jest w wersji preview.\\n\\nLogowanie Microsoft i uruchamianie Minecrafta zostaną dodane w kolejnym etapie.",
                            "ASTRA CLIENT",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                });

                JLabel availability = new JLabel("●  INSTALATOR W PRZYGOTOWANIU");
                availability.setForeground(new Color(226, 179, 105));
                availability.setFont(new Font("Segoe UI", Font.BOLD, 8));

                chooser.add(chooserEyebrow);
                chooser.add(Box.createVerticalStrut(8));
                chooser.add(chooserTitle);
                chooser.add(Box.createVerticalStrut(19));
                chooser.add(versionLabel);
                chooser.add(Box.createVerticalStrut(7));
                chooser.add(versionPicker);
                chooser.add(Box.createVerticalStrut(13));
                chooser.add(launch);
                chooser.add(Box.createVerticalStrut(11));
                chooser.add(availability);
                hero.add(chooser, BorderLayout.EAST);

                content.add(hero);
                content.add(Box.createVerticalStrut(17));

                JPanel sectionHeader = new JPanel(new BorderLayout());
                sectionHeader.setOpaque(false);
                JLabel sectionTitle = new JLabel("TWOJE CENTRUM");
                sectionTitle.setForeground(TEXT);
                sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
                JLabel sectionInfo = new JLabel("STATUS PROJEKTU");
                sectionInfo.setForeground(MUTED);
                sectionInfo.setFont(new Font("Segoe UI", Font.BOLD, 9));
                sectionHeader.add(sectionTitle, BorderLayout.WEST);
                sectionHeader.add(sectionInfo, BorderLayout.EAST);
                sectionHeader.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
                content.add(sectionHeader);
                content.add(Box.createVerticalStrut(10));

                JPanel cards = new JPanel(new GridLayout(1, 3, 12, 0));
                cards.setOpaque(false);
                cards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 112));
                cards.add(metricCard("01", "WERSJE", "14", "wydań na liście"));
                cards.add(metricCard("02", "INTERFEJS", "READY", "launcher preview"));
                cards.add(metricCard("03", "KOMPATYBILNOŚĆ", "PLAN", "adaptery w budowie"));
                content.add(cards);
                content.add(Box.createVerticalStrut(15));

                JPanel note = new JPanel(new BorderLayout(10, 0));
                note.setOpaque(false);
                note.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(1, 0, 0, 0, LINE),
                        new EmptyBorder(13, 2, 0, 2)
                ));
                JLabel noteMark = new JLabel("i");
                noteMark.setHorizontalAlignment(SwingConstants.CENTER);
                noteMark.setOpaque(true);
                noteMark.setBackground(new Color(24, 43, 69));
                noteMark.setForeground(CYAN);
                noteMark.setFont(new Font("Segoe UI", Font.BOLD, 11));
                noteMark.setPreferredSize(new Dimension(22, 22));
                JLabel noteText = new JLabel("Wersje są widoczne w launcherze, ale żadna nie jest jeszcze oznaczona jako obsługiwana.");
                noteText.setForeground(MUTED);
                noteText.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                note.add(noteMark, BorderLayout.WEST);
                note.add(noteText, BorderLayout.CENTER);
                content.add(note);

                add(content, BorderLayout.CENTER);
                refreshVersion();
            }

            private JLabel miniStat(String text) {
                JLabel label = new JLabel("  " + text + "  ");
                label.setOpaque(true);
                label.setBackground(new Color(19, 34, 55));
                label.setForeground(new Color(168, 193, 225));
                label.setFont(new Font("Segoe UI", Font.BOLD, 8));
                label.setBorder(new EmptyBorder(6, 3, 6, 3));
                return label;
            }

            private JPanel metricCard(String number, String title, String value, String detail) {
                JPanel card = new JPanel();
                card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
                card.setBackground(PANEL);
                card.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(LINE),
                        new EmptyBorder(13, 15, 12, 15)
                ));

                JLabel top = new JLabel(number + "  /  " + title);
                top.setForeground(MUTED);
                top.setFont(new Font("Segoe UI", Font.BOLD, 8));
                JLabel main = new JLabel(value);
                main.setForeground(TEXT);
                main.setFont(new Font("Segoe UI", Font.BOLD, 18));
                JLabel sub = new JLabel(detail);
                sub.setForeground(MUTED);
                sub.setFont(new Font("Segoe UI", Font.PLAIN, 9));

                card.add(top);
                card.add(Box.createVerticalStrut(8));
                card.add(main);
                card.add(Box.createVerticalStrut(2));
                card.add(sub);
                return card;
            }

            private void refreshVersion() {
                for (int i = 0; i < versionPicker.getItemCount(); i++) {
                    if (versionPicker.getItemAt(i).id.equals(selectedVersion)) {
                        versionPicker.setSelectedIndex(i);
                        break;
                    }
                }
            }
        }

        private final class VersionsPage extends JPanel {
            private VersionsPage() {
                setLayout(new BorderLayout(0, 18));
                setBackground(BG);
                setBorder(new EmptyBorder(30, 34, 28, 34));

                JPanel heading = new JPanel();
                heading.setOpaque(false);
                heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
                JLabel title = new JLabel("Wersje Minecrafta");
                title.setForeground(TEXT);
                title.setFont(new Font("Segoe UI", Font.BOLD, 25));
                JLabel subtitle = new JLabel("Wybierz wydanie, dla którego chcesz przygotować profil.");
                subtitle.setForeground(MUTED);
                subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                heading.add(title);
                heading.add(Box.createVerticalStrut(5));
                heading.add(subtitle);
                add(heading, BorderLayout.NORTH);

                JPanel list = new JPanel();
                list.setOpaque(false);
                list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
                for (VersionInfo version : versions) {
                    list.add(versionRow(version));
                    list.add(Box.createVerticalStrut(8));
                }

                JScrollPane scroll = new JScrollPane(list);
                scroll.setBorder(null);
                scroll.getViewport().setBackground(BG);
                scroll.setBackground(BG);
                scroll.getVerticalScrollBar().setUnitIncrement(18);
                scroll.getVerticalScrollBar().setPreferredSize(new Dimension(7, 0));
                add(scroll, BorderLayout.CENTER);
            }

            private JPanel versionRow(VersionInfo version) {
                JPanel row = new JPanel(new BorderLayout(12, 0));
                row.setBackground(PANEL);
                row.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(LINE),
                        new EmptyBorder(10, 15, 10, 13)
                ));
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 59));
                row.setPreferredSize(new Dimension(600, 59));

                JLabel name = new JLabel("Minecraft  " + version.id);
                name.setForeground(TEXT);
                name.setFont(new Font("Segoe UI", Font.BOLD, 13));
                JLabel details = new JLabel("Java " + version.java + "  •  " + version.loader);
                details.setForeground(MUTED);
                details.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                JPanel labels = new JPanel();
                labels.setOpaque(false);
                labels.setLayout(new BoxLayout(labels, BoxLayout.Y_AXIS));
                labels.add(name);
                labels.add(Box.createVerticalStrut(3));
                labels.add(details);
                row.add(labels, BorderLayout.CENTER);

                JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
                actions.setOpaque(false);
                JLabel badge = new JLabel("PLANOWANA");
                badge.setForeground(new Color(255, 197, 108));
                badge.setFont(new Font("Segoe UI", Font.BOLD, 9));
                RoundedButton select = new RoundedButton(
                        version.id.equals(selectedVersion) ? "WYBRANO" : "WYBIERZ",
                        version.id.equals(selectedVersion)
                );
                select.setPreferredSize(new Dimension(92, 33));
                select.addActionListener(event -> {
                    chooseVersion(version);
                    JOptionPane.showMessageDialog(
                            LauncherFrame.this,
                            "Wybrano Minecraft " + version.id + ".\\nTa wersja nadal ma status PLANOWANA.",
                            "Zapisano wybór",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                });
                actions.add(badge);
                actions.add(select);
                row.add(actions, BorderLayout.EAST);
                return row;
            }
        }

        private final class SettingsPage extends JPanel {
            private SettingsPage() {
                setLayout(new BorderLayout(0, 22));
                setBackground(BG);
                setBorder(new EmptyBorder(30, 34, 28, 34));

                JPanel heading = new JPanel();
                heading.setOpaque(false);
                heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
                JLabel title = new JLabel("Ustawienia");
                title.setForeground(TEXT);
                title.setFont(new Font("Segoe UI", Font.BOLD, 25));
                JLabel subtitle = new JLabel("Podstawowe preferencje przyszłej instalacji ASTRA CLIENT.");
                subtitle.setForeground(MUTED);
                subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                heading.add(title);
                heading.add(Box.createVerticalStrut(5));
                heading.add(subtitle);
                add(heading, BorderLayout.NORTH);

                JPanel settings = new JPanel();
                settings.setBackground(PANEL);
                settings.setBorder(new EmptyBorder(22, 24, 22, 24));
                settings.setLayout(new BoxLayout(settings, BoxLayout.Y_AXIS));

                JLabel ramTitle = settingTitle("PAMIĘĆ RAM");
                JLabel ramValue = new JLabel();
                ramValue.setForeground(CYAN);
                ramValue.setFont(new Font("Segoe UI", Font.BOLD, 14));
                JSlider ram = new JSlider(2, 16, preferences.getInt("ram", 4));
                ram.setOpaque(false);
                ram.setForeground(BLUE);
                ram.setMajorTickSpacing(2);
                ram.setPaintTicks(true);
                ram.addChangeListener(event -> ramValue.setText(ram.getValue() + " GB"));
                ramValue.setText(ram.getValue() + " GB");

                JLabel profileTitle = settingTitle("PROFIL GRAFICZNY");
                JComboBox<String> profile = new JComboBox<>(new String[]{"Domyślny", "Wydajność", "Jakość obrazu"});
                styleCombo(profile);
                profile.setMaximumSize(new Dimension(280, 38));
                profile.setSelectedItem(preferences.get("graphicsProfile", "Domyślny"));

                JLabel notice = new JLabel("<html><div style='width:570px'>Te ustawienia zapisują się lokalnie, ale zostaną wykorzystane dopiero po dodaniu instalatora i uruchamiania Minecrafta.</div></html>");
                notice.setForeground(MUTED);
                notice.setFont(new Font("Segoe UI", Font.PLAIN, 11));

                RoundedButton save = new RoundedButton("ZAPISZ USTAWIENIA", true);
                save.setPreferredSize(new Dimension(190, 42));
                save.setMaximumSize(new Dimension(190, 42));
                save.setAlignmentX(Component.LEFT_ALIGNMENT);
                save.addActionListener(event -> {
                    preferences.putInt("ram", ram.getValue());
                    preferences.put("graphicsProfile", (String) profile.getSelectedItem());
                    footerStatus.setText("USTAWIENIA ZAPISANE LOKALNIE");
                    JOptionPane.showMessageDialog(LauncherFrame.this, "Zapisano ustawienia launchera.", "ASTRA CLIENT", JOptionPane.INFORMATION_MESSAGE);
                });

                settings.add(ramTitle);
                settings.add(Box.createVerticalStrut(8));
                settings.add(ramValue);
                settings.add(Box.createVerticalStrut(4));
                settings.add(ram);
                settings.add(Box.createVerticalStrut(22));
                settings.add(profileTitle);
                settings.add(Box.createVerticalStrut(8));
                settings.add(profile);
                settings.add(Box.createVerticalStrut(22));
                settings.add(notice);
                settings.add(Box.createVerticalStrut(24));
                settings.add(save);

                JPanel wrapper = new JPanel(new BorderLayout());
                wrapper.setOpaque(false);
                wrapper.add(settings, BorderLayout.NORTH);
                add(wrapper, BorderLayout.CENTER);
            }

            private JLabel settingTitle(String text) {
                JLabel label = new JLabel(text);
                label.setForeground(TEXT);
                label.setFont(new Font("Segoe UI", Font.BOLD, 10));
                label.setAlignmentX(Component.LEFT_ALIGNMENT);
                return label;
            }
        }

        private JPanel infoCard(String title, String description) {
            JPanel card = new JPanel();
            card.setBackground(PANEL);
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(LINE),
                    new EmptyBorder(17, 18, 17, 18)
            ));
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            JLabel heading = new JLabel(title);
            heading.setForeground(CYAN);
            heading.setFont(new Font("Segoe UI", Font.BOLD, 9));
            JLabel body = new JLabel("<html><div style='width:260px'>" + description + "</div></html>");
            body.setForeground(MUTED);
            body.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            card.add(heading);
            card.add(Box.createVerticalStrut(10));
            card.add(body);
            return card;
        }
    }

    private static void styleCombo(JComboBox<?> combo) {
        combo.setBackground(PANEL_LIGHT);
        combo.setForeground(TEXT);
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        combo.setFocusable(false);
        combo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(69, 100, 151)),
                new EmptyBorder(3, 7, 3, 7)
        ));
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus
                );
                label.setOpaque(true);
                label.setBackground(isSelected ? new Color(42, 75, 125) : PANEL_LIGHT);
                label.setForeground(TEXT);
                label.setBorder(new EmptyBorder(6, 8, 6, 8));
                if (value instanceof VersionInfo) {
                    VersionInfo version = (VersionInfo) value;
                    label.setText("Minecraft " + version.id + "  •  planowana");
                }
                return label;
            }
        });
    }

    private static final class SidebarButton extends JButton {
        private boolean selected;

        private SidebarButton(String text) {
            super(text);
            setFont(new Font("Segoe UI", Font.BOLD, 11));
            setForeground(MUTED);
            setHorizontalAlignment(SwingConstants.LEFT);
            setBorder(new EmptyBorder(13, 22, 13, 12));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
            setPreferredSize(new Dimension(218, 45));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        private void setNavSelected(boolean selected) {
            this.selected = selected;
            setForeground(selected ? TEXT : MUTED);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (selected) {
                g.setColor(new Color(27, 48, 79));
                g.fillRoundRect(9, 2, getWidth() - 18, getHeight() - 4, 10, 10);
                g.setColor(CYAN);
                g.fillRoundRect(9, 10, 3, getHeight() - 20, 4, 4);
            }
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    private static final class RoundedButton extends JButton {
        private final boolean primary;

        private RoundedButton(String text, boolean primary) {
            super(text);
            this.primary = primary;
            setFont(new Font("Segoe UI", Font.BOLD, 10));
            setForeground(Color.WHITE);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(10, 15, 10, 15));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color first = primary ? BLUE : new Color(37, 58, 88);
            Color second = primary ? new Color(47, 184, 231) : new Color(46, 70, 105);
            if (getModel().isPressed()) {
                first = first.darker();
                second = second.darker();
            } else if (getModel().isRollover()) {
                first = first.brighter();
                second = second.brighter();
            }
            g.setPaint(new GradientPaint(0, 0, first, getWidth(), getHeight(), second));
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    private static final class HeroPanel extends JPanel {
        private HeroPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setPaint(new GradientPaint(0, 0, new Color(14, 25, 44),
                    getWidth(), getHeight(), new Color(16, 37, 66)));
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

            g.setColor(new Color(38, 77, 130, 45));
            g.fillOval(getWidth() - 280, -155, 360, 360);
            g.setColor(new Color(65, 137, 255, 18));
            g.fillOval(getWidth() - 230, -105, 250, 250);

            g.setColor(new Color(71, 132, 221, 100));
            g.fillRoundRect(0, 22, 3, getHeight() - 44, 3, 3);

            g.setColor(new Color(54, 80, 119, 130));
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    private static List<VersionInfo> loadVersions() {
        Pattern versionPattern = Pattern.compile(
                "\\{\\s*\"id\"\\s*:\\s*\"([^\"]+)\"\\s*,\\s*"
                        + "\"status\"\\s*:\\s*\"([^\"]+)\"\\s*,\\s*"
                        + "\"java\"\\s*:\\s*(\\d+)\\s*,\\s*"
                        + "\"loader\"\\s*:\\s*\"([^\"]+)\"\\s*}"
        );
        try (InputStream input = LauncherApp.class.getResourceAsStream("/versions.json")) {
            if (input != null) {
                ByteArrayOutputStream output = new ByteArrayOutputStream();
                byte[] buffer = new byte[4096];
                int read;
                while ((read = input.read(buffer)) != -1) {
                    output.write(buffer, 0, read);
                }
                String json = new String(output.toByteArray(), StandardCharsets.UTF_8);
                Matcher matcher = versionPattern.matcher(json);
                List<VersionInfo> parsed = new ArrayList<>();
                while (matcher.find()) {
                    parsed.add(new VersionInfo(
                            matcher.group(1), matcher.group(2),
                            Integer.parseInt(matcher.group(3)), matcher.group(4)
                    ));
                }
                if (!parsed.isEmpty()) {
                    return parsed;
                }
            }
        } catch (Exception exception) {
            System.err.println("Could not read versions.json: " + exception.getMessage());
        }

        String[] ids = {
                "1.8.9", "1.12.2", "1.16.5", "1.18.2", "1.19.4", "1.20.1", "1.20.4",
                "1.21", "1.21.1", "1.21.4", "1.21.5", "1.21.8", "1.21.10", "1.21.11"
        };
        List<VersionInfo> fallback = new ArrayList<>();
        for (String id : ids) {
            int java = id.startsWith("1.8") || id.startsWith("1.12") || id.startsWith("1.16")
                    ? 8 : id.startsWith("1.18") || id.startsWith("1.19") || id.startsWith("1.20") ? 17 : 21;
            fallback.add(new VersionInfo(id, "planned", java, "Fabric / evaluation"));
        }
        return fallback;
    }

    private static final class VersionInfo {
        private String id;
        private String status;
        private int java;
        private String loader;

        private VersionInfo() {
        }

        private VersionInfo(String id, String status, int java, String loader) {
            this.id = id;
            this.status = status;
            this.java = java;
            this.loader = loader;
        }

        @Override
        public String toString() {
            return "Minecraft " + id;
        }
    }
}
