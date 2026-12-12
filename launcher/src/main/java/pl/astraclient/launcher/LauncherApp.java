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
    private static final Color BG = new Color(8, 12, 20);
    private static final Color TOP = new Color(10, 15, 25);
    private static final Color SIDE = new Color(10, 16, 27);
    private static final Color CARD = new Color(15, 23, 37);
    private static final Color CARD_HOVER = new Color(20, 31, 49);
    private static final Color BORDER = new Color(34, 47, 68);
    private static final Color WHITE = new Color(239, 244, 252);
    private static final Color MUTED = new Color(133, 149, 174);
    private static final Color BLUE = new Color(75, 132, 255);
    private static final Color BLUE_LIGHT = new Color(95, 169, 255);
    private static final Color GREEN = new Color(105, 211, 165);
    private static final Font FONT = new Font("Segoe UI", Font.PLAIN, 12);

    private LauncherApp() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception ignored) {
                    // Use the default Swing look and feel.
                }
                new LauncherFrame().setVisible(true);
            }
        });
    }

    private static final class LauncherFrame extends JFrame {
        private final Preferences preferences = Preferences.userNodeForPackage(LauncherApp.class);
        private final List<VersionInfo> versions = loadVersions();
        private final CardLayout pageLayout = new CardLayout();
        private final JPanel pageCards = new JPanel(pageLayout);
        private final JLabel footerStatus = new JLabel("ASTRA CLIENT  /  REDESIGN 2.0");
        private final List<NavButton> navButtons = new ArrayList<NavButton>();
        private HomePage homePage;
        private String selectedVersion;

        private LauncherFrame() {
            super("ASTRA CLIENT — REDESIGN 2.0 — BUILD 17");
            selectedVersion = preferences.get("selectedVersion", "1.21.11");
            if (findVersion(selectedVersion) == null && !versions.isEmpty()) {
                selectedVersion = versions.get(versions.size() - 1).id;
            }

            setUndecorated(true);
            setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            setMinimumSize(new Dimension(1040, 680));
            setSize(1200, 780);
            setLocationRelativeTo(null);
            setContentPane(buildWindow());
        }

        private JPanel buildWindow() {
            JPanel root = new JPanel(new BorderLayout());
            root.setBackground(BG);
            root.setBorder(BorderFactory.createLineBorder(new Color(39, 54, 78)));

            root.add(buildTopBar(), BorderLayout.NORTH);

            JPanel body = new JPanel(new BorderLayout());
            body.setBackground(BG);
            body.add(buildSidebar(), BorderLayout.WEST);
            body.add(buildPages(), BorderLayout.CENTER);
            root.add(body, BorderLayout.CENTER);

            JPanel footer = new JPanel(new BorderLayout());
            footer.setBackground(TOP);
            footer.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER),
                    new EmptyBorder(10, 20, 10, 20)
            ));
            footerStatus.setForeground(new Color(119, 137, 164));
            footerStatus.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            footer.add(footerStatus, BorderLayout.WEST);

            JLabel build = new JLabel("BUILD 17  /  UI REDESIGN");
            build.setForeground(new Color(101, 119, 146));
            build.setFont(new Font("Segoe UI", Font.BOLD, 9));
            footer.add(build, BorderLayout.EAST);
            root.add(footer, BorderLayout.SOUTH);
            return root;
        }

        private JPanel buildTopBar() {
            JPanel bar = new JPanel(new BorderLayout());
            bar.setPreferredSize(new Dimension(100, 58));
            bar.setBackground(TOP);
            bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));

            JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 11, 12));
            brand.setOpaque(false);
            LogoMark logo = new LogoMark(31);
            JLabel name = new JLabel("ASTRA");
            name.setForeground(WHITE);
            name.setFont(new Font("Segoe UI", Font.BOLD, 16));
            JLabel product = new JLabel("REDESIGN 2.0  /  BUILD 17");
            product.setForeground(MUTED);
            product.setFont(new Font("Segoe UI", Font.BOLD, 9));
            brand.add(logo);
            brand.add(name);
            brand.add(product);
            bar.add(brand, BorderLayout.WEST);

            JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 14));
            right.setOpaque(false);

            JPanel connection = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
            connection.setOpaque(false);
            JLabel dot = new JLabel("●");
            dot.setForeground(GREEN);
            dot.setFont(new Font("Segoe UI", Font.PLAIN, 9));
            JLabel state = new JLabel("LAUNCHER READY");
            state.setForeground(MUTED);
            state.setFont(new Font("Segoe UI", Font.BOLD, 9));
            connection.add(dot);
            connection.add(state);
            right.add(connection);

            JButton minimize = titleButton("—");
            minimize.addActionListener(event -> setState(Frame.ICONIFIED));
            JButton close = titleButton("×");
            close.addActionListener(event -> dispose());
            right.add(minimize);
            right.add(close);
            bar.add(right, BorderLayout.EAST);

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

        private JButton titleButton(String text) {
            JButton button = new JButton(text);
            button.setPreferredSize(new Dimension(30, 26));
            button.setFont(new Font("Segoe UI", Font.BOLD, 14));
            button.setForeground(MUTED);
            button.setBackground(CARD);
            button.setBorderPainted(false);
            button.setFocusPainted(false);
            button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            button.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent event) {
                    button.setBackground(text.equals("×") ? new Color(150, 48, 62) : CARD_HOVER);
                    button.setForeground(WHITE);
                }

                @Override
                public void mouseExited(MouseEvent event) {
                    button.setBackground(CARD);
                    button.setForeground(MUTED);
                }
            });
            return button;
        }

        private JPanel buildSidebar() {
            JPanel sidebar = new JPanel();
            sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
            sidebar.setBackground(SIDE);
            sidebar.setPreferredSize(new Dimension(205, 100));
            sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER));

            JLabel section = new JLabel("MENU");
            section.setForeground(new Color(89, 107, 134));
            section.setFont(new Font("Segoe UI", Font.BOLD, 9));
            section.setBorder(new EmptyBorder(27, 21, 12, 0));
            section.setAlignmentX(Component.LEFT_ALIGNMENT);
            sidebar.add(section);

            addNavigation(sidebar, "⌂", "PLAY", "home");
            addNavigation(sidebar, "▤", "VERSIONS", "versions");
            addNavigation(sidebar, "⚙", "SETTINGS", "settings");
            navButtons.get(0).setNavSelected(true);

            sidebar.add(Box.createVerticalGlue());

            JPanel account = new JPanel();
            account.setLayout(new BoxLayout(account, BoxLayout.Y_AXIS));
            account.setOpaque(false);
            account.setBorder(new EmptyBorder(15, 19, 20, 18));
            JLabel accountTitle = new JLabel("ACCOUNT");
            accountTitle.setForeground(new Color(89, 107, 134));
            accountTitle.setFont(new Font("Segoe UI", Font.BOLD, 9));
            JLabel accountName = new JLabel("Not connected");
            accountName.setForeground(WHITE);
            accountName.setFont(new Font("Segoe UI", Font.BOLD, 11));
            JLabel accountHint = new JLabel("Microsoft login coming soon");
            accountHint.setForeground(MUTED);
            accountHint.setFont(new Font("Segoe UI", Font.PLAIN, 9));
            account.add(accountTitle);
            account.add(Box.createVerticalStrut(9));
            account.add(accountName);
            account.add(Box.createVerticalStrut(4));
            account.add(accountHint);
            account.setAlignmentX(Component.LEFT_ALIGNMENT);
            sidebar.add(account);
            return sidebar;
        }

        private void addNavigation(JPanel sidebar, String icon, String label, String page) {
            NavButton button = new NavButton(icon, label);
            button.setAlignmentX(Component.LEFT_ALIGNMENT);
            button.addActionListener(event -> {
                pageLayout.show(pageCards, page);
                for (NavButton item : navButtons) {
                    item.setSelected(item == button);
                }
                footerStatus.setText("ASTRA CLIENT  /  " + label);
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
            footerStatus.setText("SELECTED VERSION  /  " + selectedVersion);
        }

        private VersionInfo findVersion(String id) {
            for (VersionInfo version : versions) {
                if (version.id.equals(id)) {
                    return version;
                }
            }
            return null;
        }

        private JPanel pageHeading(String eyebrowText, String titleText, String subtitleText) {
            JPanel heading = new JPanel();
            heading.setOpaque(false);
            heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));

            JLabel eyebrow = new JLabel(eyebrowText);
            eyebrow.setForeground(BLUE_LIGHT);
            eyebrow.setFont(new Font("Segoe UI", Font.BOLD, 9));

            JLabel title = new JLabel(titleText);
            title.setForeground(WHITE);
            title.setFont(new Font("Segoe UI", Font.BOLD, 25));

            JLabel subtitle = new JLabel(subtitleText);
            subtitle.setForeground(MUTED);
            subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));

            heading.add(eyebrow);
            heading.add(Box.createVerticalStrut(7));
            heading.add(title);
            heading.add(Box.createVerticalStrut(5));
            heading.add(subtitle);
            return heading;
        }

        private final class HomePage extends JPanel {
            private final JComboBox<VersionInfo> versionPicker =
                    new JComboBox<VersionInfo>(versions.toArray(new VersionInfo[versions.size()]));

            private HomePage() {
                setLayout(new BorderLayout(0, 25));
                setBackground(BG);
                setBorder(new EmptyBorder(31, 34, 26, 34));

                add(pageHeading("OVERVIEW", "Welcome back.", "Your Minecraft setup, ready in one place."), BorderLayout.NORTH);

                JPanel content = new JPanel();
                content.setOpaque(false);
                content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

                HomeHero hero = new HomeHero();
                hero.setLayout(new BorderLayout(10, 0));
                hero.setBorder(new EmptyBorder(27, 28, 27, 28));
                hero.setPreferredSize(new Dimension(760, 355));
                hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 355));

                JPanel left = new JPanel();
                left.setOpaque(false);
                left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

                JLabel overline = new JLabel("ASTRA CLIENT  /  REDESIGN 2.0");
                overline.setForeground(new Color(156, 190, 239));
                overline.setFont(new Font("Segoe UI", Font.BOLD, 9));

                JLabel headline = new JLabel("<html><div style='width:340px'>Your next<br>adventure starts here.</div></html>");
                headline.setForeground(WHITE);
                headline.setFont(new Font("Segoe UI", Font.BOLD, 30));

                JLabel description = new JLabel("<html><div style='width:330px'>Choose a Minecraft version and keep your profiles organized with ASTRA.</div></html>");
                description.setForeground(new Color(168, 184, 207));
                description.setFont(new Font("Segoe UI", Font.PLAIN, 12));

                JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 0));
                chips.setOpaque(false);
                chips.add(chip("14 VERSION TARGETS"));
                chips.add(chip("JAVA 8 COMPATIBLE"));

                left.add(Box.createVerticalStrut(5));
                left.add(overline);
                left.add(Box.createVerticalStrut(22));
                left.add(headline);
                left.add(Box.createVerticalStrut(11));
                left.add(description);
                left.add(Box.createVerticalStrut(22));
                left.add(chips);
                hero.add(left, BorderLayout.CENTER);

                JPanel launchCard = new JPanel();
                launchCard.setLayout(new BoxLayout(launchCard, BoxLayout.Y_AXIS));
                launchCard.setBackground(new Color(10, 18, 31));
                launchCard.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(49, 73, 108)),
                        new EmptyBorder(18, 17, 18, 17)
                ));
                launchCard.setPreferredSize(new Dimension(242, 260));
                launchCard.setMinimumSize(new Dimension(225, 260));
                launchCard.setMaximumSize(new Dimension(242, 260));

                JLabel configTitle = new JLabel("GAME CONFIGURATION");
                configTitle.setForeground(MUTED);
                configTitle.setFont(new Font("Segoe UI", Font.BOLD, 9));

                JLabel selectedTitle = new JLabel("Select version");
                selectedTitle.setForeground(WHITE);
                selectedTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));

                JLabel versionLabel = new JLabel("MINECRAFT VERSION");
                versionLabel.setForeground(new Color(144, 161, 188));
                versionLabel.setFont(new Font("Segoe UI", Font.BOLD, 8));

                styleCombo(versionPicker);
                versionPicker.setPreferredSize(new Dimension(205, 39));
                versionPicker.setMaximumSize(new Dimension(Integer.MAX_VALUE, 39));
                versionPicker.setAlignmentX(Component.LEFT_ALIGNMENT);
                versionPicker.addActionListener(event -> {
                    VersionInfo selected = (VersionInfo) versionPicker.getSelectedItem();
                    if (selected != null) {
                        chooseVersion(selected);
                    }
                });

                ActionButton playButton = new ActionButton("PLAY", true);
                playButton.setPreferredSize(new Dimension(205, 46));
                playButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
                playButton.setAlignmentX(Component.LEFT_ALIGNMENT);
                playButton.addActionListener(event -> {
                    footerStatus.setText("GAME INSTALLATION IS NOT AVAILABLE YET");
                    JOptionPane.showMessageDialog(
                            LauncherFrame.this,
                            "ASTRA is currently an interface preview. Microsoft sign-in and Minecraft installation are not connected yet.",
                            "ASTRA CLIENT",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                });

                JLabel installStatus = new JLabel("INSTALLATION NOT SET UP");
                installStatus.setForeground(new Color(222, 177, 108));
                installStatus.setFont(new Font("Segoe UI", Font.BOLD, 8));

                launchCard.add(configTitle);
                launchCard.add(Box.createVerticalStrut(9));
                launchCard.add(selectedTitle);
                launchCard.add(Box.createVerticalStrut(19));
                launchCard.add(versionLabel);
                launchCard.add(Box.createVerticalStrut(7));
                launchCard.add(versionPicker);
                launchCard.add(Box.createVerticalStrut(17));
                launchCard.add(playButton);
                launchCard.add(Box.createVerticalStrut(12));
                launchCard.add(installStatus);
                hero.add(launchCard, BorderLayout.EAST);

                content.add(hero);
                content.add(Box.createVerticalStrut(20));

                JPanel sectionHeader = new JPanel(new BorderLayout());
                sectionHeader.setOpaque(false);
                JLabel sectionTitle = new JLabel("LAUNCHER STATUS");
                sectionTitle.setForeground(WHITE);
                sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 10));
                JLabel sectionNote = new JLabel("CURRENT BUILD");
                sectionNote.setForeground(MUTED);
                sectionNote.setFont(new Font("Segoe UI", Font.BOLD, 8));
                sectionHeader.add(sectionTitle, BorderLayout.WEST);
                sectionHeader.add(sectionNote, BorderLayout.EAST);
                sectionHeader.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));
                content.add(sectionHeader);
                content.add(Box.createVerticalStrut(10));

                JPanel statusCards = new JPanel(new GridLayout(1, 2, 12, 0));
                statusCards.setOpaque(false);
                statusCards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
                statusCards.add(statusCard("CLIENT INTERFACE", "Ready", "The launcher interface is available."));
                statusCards.add(statusCard("GAME SUPPORT", "In development", "Game sign-in and installation are not connected."));
                content.add(statusCards);
                content.add(Box.createVerticalGlue());

                add(content, BorderLayout.CENTER);
                refreshVersion();
            }

            private JLabel chip(String text) {
                JLabel label = new JLabel("  " + text + "  ");
                label.setOpaque(true);
                label.setBackground(new Color(28, 46, 73));
                label.setForeground(new Color(172, 199, 236));
                label.setFont(new Font("Segoe UI", Font.BOLD, 8));
                label.setBorder(new EmptyBorder(7, 2, 7, 2));
                return label;
            }

            private JPanel statusCard(String title, String value, String description) {
                JPanel card = new JPanel();
                card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
                card.setBackground(CARD);
                card.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        new EmptyBorder(13, 16, 12, 16)
                ));
                JLabel heading = new JLabel(title);
                heading.setForeground(MUTED);
                heading.setFont(new Font("Segoe UI", Font.BOLD, 8));
                JLabel main = new JLabel(value);
                main.setForeground(WHITE);
                main.setFont(new Font("Segoe UI", Font.BOLD, 15));
                JLabel detail = new JLabel(description);
                detail.setForeground(MUTED);
                detail.setFont(new Font("Segoe UI", Font.PLAIN, 9));
                card.add(heading);
                card.add(Box.createVerticalStrut(7));
                card.add(main);
                card.add(Box.createVerticalStrut(3));
                card.add(detail);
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
                setLayout(new BorderLayout(0, 20));
                setBackground(BG);
                setBorder(new EmptyBorder(31, 34, 26, 34));
                add(pageHeading("LIBRARY", "Game versions.", "Choose a version target for your ASTRA profile."), BorderLayout.NORTH);

                JPanel list = new JPanel();
                list.setOpaque(false);
                list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));

                for (VersionInfo version : versions) {
                    list.add(versionRow(version));
                    list.add(Box.createVerticalStrut(8));
                }

                JScrollPane scroll = new JScrollPane(list);
                scroll.setBorder(null);
                scroll.setOpaque(false);
                scroll.getViewport().setOpaque(false);
                scroll.getVerticalScrollBar().setUnitIncrement(20);
                scroll.getVerticalScrollBar().setPreferredSize(new Dimension(7, 0));
                add(scroll, BorderLayout.CENTER);
            }

            private JPanel versionRow(final VersionInfo version) {
                JPanel row = new JPanel(new BorderLayout(14, 0));
                row.setBackground(CARD);
                row.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        new EmptyBorder(10, 15, 10, 14)
                ));
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 61));
                row.setPreferredSize(new Dimension(650, 61));

                JPanel versionText = new JPanel();
                versionText.setOpaque(false);
                versionText.setLayout(new BoxLayout(versionText, BoxLayout.Y_AXIS));
                JLabel name = new JLabel("Minecraft  " + version.id);
                name.setForeground(WHITE);
                name.setFont(new Font("Segoe UI", Font.BOLD, 12));
                JLabel detail = new JLabel("JAVA " + version.java + "  /  " + version.loader.toUpperCase());
                detail.setForeground(MUTED);
                detail.setFont(new Font("Segoe UI", Font.PLAIN, 8));
                versionText.add(name);
                versionText.add(Box.createVerticalStrut(4));
                versionText.add(detail);
                row.add(versionText, BorderLayout.CENTER);

                JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 2));
                right.setOpaque(false);
                JLabel status = new JLabel("PLANNED");
                status.setForeground(new Color(222, 177, 108));
                status.setFont(new Font("Segoe UI", Font.BOLD, 8));

                ActionButton select = new ActionButton(
                        version.id.equals(selectedVersion) ? "SELECTED" : "SELECT",
                        version.id.equals(selectedVersion)
                );
                select.setPreferredSize(new Dimension(94, 34));
                select.addActionListener(event -> {
                    chooseVersion(version);
                    pageLayout.show(pageCards, "home");
                    for (NavButton item : navButtons) {
                        item.setSelected(item.getLabelText().equals("PLAY"));
                    }
                });
                right.add(status);
                right.add(select);
                row.add(right, BorderLayout.EAST);
                return row;
            }
        }

        private final class SettingsPage extends JPanel {
            private SettingsPage() {
                setLayout(new BorderLayout(0, 22));
                setBackground(BG);
                setBorder(new EmptyBorder(31, 34, 26, 34));
                add(pageHeading("PREFERENCES", "Settings.", "Adjust your launcher preferences."), BorderLayout.NORTH);

                JPanel grid = new JPanel(new GridLayout(1, 2, 14, 0));
                grid.setOpaque(false);

                JPanel memory = settingCard("MEMORY ALLOCATION", "RAM for Minecraft");
                memory.setLayout(new BoxLayout(memory, BoxLayout.Y_AXIS));
                JLabel currentRam = new JLabel();
                currentRam.setForeground(BLUE_LIGHT);
                currentRam.setFont(new Font("Segoe UI", Font.BOLD, 19));
                final JSlider slider = new JSlider(2, 16, preferences.getInt("ram", 4));
                slider.setOpaque(false);
                slider.setForeground(BLUE);
                slider.setMajorTickSpacing(2);
                slider.setPaintTicks(true);
                slider.addChangeListener(event -> currentRam.setText(slider.getValue() + " GB"));
                currentRam.setText(slider.getValue() + " GB");
                JLabel memoryNote = new JLabel("<html><div style='width:270px'>This preference will be applied when Minecraft launching is added.</div></html>");
                memoryNote.setForeground(MUTED);
                memoryNote.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                memory.add(currentRam);
                memory.add(Box.createVerticalStrut(8));
                memory.add(slider);
                memory.add(Box.createVerticalStrut(10));
                memory.add(memoryNote);

                JPanel graphics = settingCard("GRAPHICS PROFILE", "Preferred game profile");
                graphics.setLayout(new BoxLayout(graphics, BoxLayout.Y_AXIS));
                final JComboBox<String> profile = new JComboBox<String>(
                        new String[]{"Default", "Performance", "Visual quality"}
                );
                styleCombo(profile);
                profile.setMaximumSize(new Dimension(280, 38));
                profile.setSelectedItem(preferences.get("graphicsProfile", "Default"));
                JLabel graphicsNote = new JLabel("<html><div style='width:270px'>Your preference is saved locally and can be used by a future game profile.</div></html>");
                graphicsNote.setForeground(MUTED);
                graphicsNote.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                graphics.add(profile);
                graphics.add(Box.createVerticalStrut(13));
                graphics.add(graphicsNote);

                grid.add(memory);
                grid.add(graphics);

                JPanel content = new JPanel(new BorderLayout(0, 17));
                content.setOpaque(false);
                content.add(grid, BorderLayout.NORTH);

                ActionButton save = new ActionButton("SAVE PREFERENCES", true);
                save.setPreferredSize(new Dimension(170, 42));
                save.setMaximumSize(new Dimension(170, 42));
                save.setAlignmentX(Component.LEFT_ALIGNMENT);
                save.addActionListener(event -> {
                    preferences.putInt("ram", slider.getValue());
                    preferences.put("graphicsProfile", (String) profile.getSelectedItem());
                    footerStatus.setText("PREFERENCES SAVED");
                    JOptionPane.showMessageDialog(
                            LauncherFrame.this, "Your preferences have been saved.",
                            "ASTRA CLIENT", JOptionPane.INFORMATION_MESSAGE
                    );
                });
                JPanel saveWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
                saveWrap.setOpaque(false);
                saveWrap.add(save);
                content.add(saveWrap, BorderLayout.CENTER);
                add(content, BorderLayout.CENTER);
            }

            private JPanel settingCard(String eyebrow, String title) {
                JPanel card = new JPanel();
                card.setBackground(CARD);
                card.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        new EmptyBorder(19, 19, 19, 19)
                ));
                card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
                JLabel top = new JLabel(eyebrow);
                top.setForeground(MUTED);
                top.setFont(new Font("Segoe UI", Font.BOLD, 8));
                JLabel heading = new JLabel(title);
                heading.setForeground(WHITE);
                heading.setFont(new Font("Segoe UI", Font.BOLD, 15));
                card.add(top);
                card.add(Box.createVerticalStrut(9));
                card.add(heading);
                card.add(Box.createVerticalStrut(18));
                return card;
            }
        }
    }

    private static void styleCombo(JComboBox<?> combo) {
        combo.setBackground(new Color(19, 31, 50));
        combo.setForeground(WHITE);
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        combo.setFocusable(false);
        combo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(53, 76, 110)),
                new EmptyBorder(3, 7, 3, 7)
        ));
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(
                        list, value, index, selected, cellHasFocus
                );
                label.setOpaque(true);
                label.setBackground(selected ? new Color(39, 70, 115) : new Color(19, 31, 50));
                label.setForeground(WHITE);
                label.setBorder(new EmptyBorder(7, 9, 7, 9));
                if (value instanceof VersionInfo) {
                    VersionInfo version = (VersionInfo) value;
                    label.setText("Minecraft " + version.id + "   /   planned");
                }
                return label;
            }
        });
    }

    private static final class LogoMark extends JComponent {
        private final int dimension;

        private LogoMark(int dimension) {
            this.dimension = dimension;
            setPreferredSize(new Dimension(dimension, dimension));
            setMinimumSize(new Dimension(dimension, dimension));
            setMaximumSize(new Dimension(dimension, dimension));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setPaint(new GradientPaint(0, 0, BLUE, dimension, dimension, BLUE_LIGHT));
            g.fillRoundRect(0, 0, dimension, dimension, 9, 9);
            Polygon mark = new Polygon();
            mark.addPoint(dimension / 2, 6);
            mark.addPoint(dimension - 7, dimension - 6);
            mark.addPoint(dimension / 2, dimension - 12);
            mark.addPoint(7, dimension - 6);
            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawPolygon(mark);
            g.drawLine(dimension / 2, 12, dimension / 2, dimension - 7);
            g.dispose();
        }
    }

    private static final class NavButton extends JButton {
        private boolean selected;
        private final String label;

        private NavButton(String icon, String label) {
            super(icon + "     " + label);
            this.label = label;
            setFont(new Font("Segoe UI", Font.BOLD, 10));
            setForeground(MUTED);
            setHorizontalAlignment(SwingConstants.LEFT);
            setBorder(new EmptyBorder(13, 20, 13, 10));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            setPreferredSize(new Dimension(205, 46));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        private void setNavSelected(boolean selected) {
            this.selected = selected;
            setForeground(selected ? WHITE : MUTED);
            repaint();
        }

        private String getLabelText() {
            return label;
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (selected) {
                g.setColor(new Color(22, 38, 62));
                g.fillRoundRect(9, 2, getWidth() - 18, getHeight() - 4, 9, 9);
                g.setColor(BLUE_LIGHT);
                g.fillRoundRect(9, 10, 3, getHeight() - 20, 3, 3);
            }
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    private static final class ActionButton extends JButton {
        private final boolean primary;

        private ActionButton(String text, boolean primary) {
            super(text);
            this.primary = primary;
            setFont(new Font("Segoe UI", Font.BOLD, 10));
            setForeground(Color.WHITE);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(10, 16, 10, 16));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color first = primary ? new Color(61, 119, 235) : new Color(33, 50, 75);
            Color second = primary ? new Color(80, 159, 255) : new Color(42, 63, 94);
            if (getModel().isPressed()) {
                first = first.darker();
                second = second.darker();
            } else if (getModel().isRollover()) {
                first = first.brighter();
                second = second.brighter();
            }

            g.setPaint(new GradientPaint(0, 0, first, getWidth(), getHeight(), second));
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 9, 9);
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    private static final class HomeHero extends JPanel {
        private HomeHero() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setPaint(new GradientPaint(0, 0, new Color(13, 24, 42),
                    getWidth(), getHeight(), new Color(16, 34, 59)));
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 19, 19);

            g.setColor(new Color(56, 106, 175, 34));
            g.fillOval(getWidth() - 310, -190, 430, 430);
            g.setColor(new Color(79, 145, 231, 18));
            g.fillOval(getWidth() - 250, -130, 300, 300);

            g.setStroke(new BasicStroke(1.0f));
            g.setColor(new Color(71, 111, 169, 38));
            for (int i = 0; i < 7; i++) {
                int x = getWidth() - 280 + i * 36;
                g.drawLine(x, 0, x - 110, getHeight());
            }

            g.setColor(new Color(52, 80, 120, 115));
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 19, 19);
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
                List<VersionInfo> parsed = new ArrayList<VersionInfo>();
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
        List<VersionInfo> fallback = new ArrayList<VersionInfo>();
        for (String id : ids) {
            int javaVersion = id.startsWith("1.8") || id.startsWith("1.12") || id.startsWith("1.16")
                    ? 8 : id.startsWith("1.18") || id.startsWith("1.19") || id.startsWith("1.20") ? 17 : 21;
            fallback.add(new VersionInfo(id, "planned", javaVersion, "Fabric / evaluation"));
        }
        return fallback;
    }

    private static final class VersionInfo {
        private String id;
        private String status;
        private int java;
        private String loader;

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
