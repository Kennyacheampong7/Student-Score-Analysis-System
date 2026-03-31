import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Arc2D;
import java.awt.image.BufferedImage;
import java.awt.print.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.util.prefs.Preferences;
import java.net.URI;
import javax.imageio.ImageIO;
import java.io.File;

public class StudentScoreAnalysisSystemUsingJava {

    // --- SYSTEM SETTINGS & GLOBAL VARIABLES ---
    static ArrayList<String> names = new ArrayList<>();
    static ArrayList<Integer> scores = new ArrayList<>();
    static ArrayList<String> genders = new ArrayList<>();
    static String CURRENT_STAFF = "";
    static String ACCESS_KEY = "197330";
    static String SYSTEM_NAME = "CERTIFIED ACADEMIC EXCELLENCE";
    static String MOTTO = "SCIENTIA ET EXCELLENTIA";
    static String LOCATION = "Takoradi - Essikado";
    static int PASS_MARK = 50;

    static JLabel avgLabel = new JLabel("CLASS AVG: 0.00");
    static JLabel highLabel = new JLabel("HIGHEST: 0");
    static JLabel lowLabel = new JLabel("LOWEST: 0");
    static JLabel tierLabel = new JLabel("TIERS: 1st: 0 | 2nd U: 0 | 2nd L: 0");

    static DefaultListModel<String> model = new DefaultListModel<>();
    static JList<String> studentList;
    static JTextField searchIn;
    static JComboBox<String> viewFilterBox;
    static boolean darkMode = true;
    static boolean autoSaveEnabled = false;
    static Preferences prefs = Preferences.userNodeForPackage(StudentScoreAnalysisSystemUsingJava.class);

    static Color SEA_BLUE = new Color(7, 20, 40);
    static Color SLATE_BLUE = new Color(25, 45, 75);
    static Color GOLD_ACCENT = new Color(212, 175, 55);
    static Color WOOD_BROWN = new Color(60, 30, 10);
    static Color WOOD_LIGHT = new Color(248, 245, 235);

    // --- MAIN EXECUTION START ---
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
        }
        darkMode = prefs.getBoolean("THEME_PREF", true);
        autoSaveEnabled = prefs.getBoolean("AUTO_SAVE_PREF", false);
        loadDataFromStorage();
        SwingUtilities.invokeLater(() -> loginScreen());
    }

    // --- LOGIN SCREEN INTERFACE ---
    public static void loginScreen() {
        JFrame frame = new JFrame(SYSTEM_NAME + " | PORTAL");
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.setSize(750, 950);

        frame.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                if (JOptionPane.showConfirmDialog(frame, "Close System?", "EXIT", 0) == 0) System.exit(0);
            }
        });

        JPanel mainContainer = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0, SLATE_BLUE, 0, getHeight(), Color.BLACK);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                drawLogo(g, getWidth(), getHeight(), SYSTEM_NAME, true);
            }
        };

        JPanel loginBox = new JPanel(new GridBagLayout());
        loginBox.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 15, 8, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        loginBox.add(Box.createVerticalStrut(320), gbc);

        JLabel title = new JLabel("STAFF LOGIN", JLabel.CENTER);
        title.setForeground(GOLD_ACCENT);
        title.setFont(new Font("Serif", Font.BOLD + Font.ITALIC, 42));

        JTextField staffField = new JTextField(20);
        JPasswordField keyField = new JPasswordField(20);
        keyField.setEchoChar('●');

        JButton toggleBtn = new JButton("👁");
        toggleBtn.setFocusPainted(false);
        toggleBtn.setBorderPainted(false);
        toggleBtn.setContentAreaFilled(false);
        toggleBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        toggleBtn.setForeground(GOLD_ACCENT);

        toggleBtn.addActionListener(e -> {
            if (keyField.getEchoChar() == (char) 0) {
                keyField.setEchoChar('●');
                toggleBtn.setText("👁");
            } else {
                keyField.setEchoChar((char) 0);
                toggleBtn.setText("✘");
            }
        });

        JPanel passWrapper = new JPanel(new BorderLayout());
        passWrapper.setOpaque(false);
        passWrapper.setBorder(BorderFactory.createCompoundBorder(new LineBorder(GOLD_ACCENT, 1), new EmptyBorder(2, 2, 2, 2)));
        keyField.setBorder(new EmptyBorder(8, 10, 8, 10));
        passWrapper.add(keyField, BorderLayout.CENTER);
        passWrapper.add(toggleBtn, BorderLayout.EAST);

        staffField.setBorder(BorderFactory.createCompoundBorder(new LineBorder(GOLD_ACCENT, 1), new EmptyBorder(8, 10, 8, 10)));

        JButton enterBtn = new JButton("ENTER PORTAL");
        JButton resetDbBtn = new JButton("NEW TERM: RESET DATABASE");
        JButton forgotBtn = new JButton("Forgot Password?");
        JButton helpBtn = new JButton("Help / FAQ");

        styleLinkBtn(forgotBtn);
        styleLinkBtn(helpBtn);
        forgotBtn.setForeground(new Color(180, 210, 255));
        helpBtn.setForeground(new Color(180, 210, 255));

        String[] themes = {"Premium Dark Mode", "Classic Light Mode"};
        JComboBox<String> themeBox = new JComboBox<>(themes);
        themeBox.setSelectedIndex(darkMode ? 0 : 1);

        styleBtn(enterBtn, new Color(15, 35, 65));
        styleBtn(resetDbBtn, new Color(100, 30, 30));

        gbc.gridy = 1;
        gbc.gridwidth = 2;
        loginBox.add(title, gbc);

        gbc.gridy = 2;
        gbc.gridwidth = 1;
        loginBox.add(label("STAFF NAME:", Color.WHITE), gbc);
        gbc.gridx = 1;
        loginBox.add(staffField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        loginBox.add(label("SECURITY KEY:", Color.WHITE), gbc);
        gbc.gridx = 1;
        loginBox.add(passWrapper, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        loginBox.add(themeBox, gbc);

        gbc.gridy = 5;
        loginBox.add(enterBtn, gbc);

        JPanel actionPanel = new JPanel(new BorderLayout(20, 0));
        actionPanel.setOpaque(false);
        actionPanel.add(forgotBtn, BorderLayout.WEST);
        actionPanel.add(resetDbBtn, BorderLayout.CENTER);
        actionPanel.add(helpBtn, BorderLayout.EAST);

        gbc.gridy = 6;
        gbc.insets = new Insets(15, 0, 0, 0);
        loginBox.add(actionPanel, gbc);

        staffField.addActionListener(e -> keyField.requestFocus());
        keyField.addActionListener(e -> enterBtn.doClick());

        resetDbBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(frame, "WIPE ALL SAVED RECORDS FOR NEW TERM?", "DATABASE RESET", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                prefs.remove("SAVED_NAMES");
                prefs.remove("SAVED_SCORES");
                prefs.remove("SAVED_GENDERS");
                names.clear();
                scores.clear();
                genders.clear();
                model.clear();
                update();
                JOptionPane.showMessageDialog(frame, "Database Cleared. Please Login.");
            }
        });

        forgotBtn.addActionListener(e -> {
            String answer = JOptionPane.showInputDialog(frame, "What are my favorite numbers", "Security Question", JOptionPane.QUESTION_MESSAGE);
            if (answer != null && answer.equals("05951")) {
                String[] options = {"View Key", "Reset Key"};
                int choice = JOptionPane.showOptionDialog(frame, "Identity Verified.", "Staff Options",
                        JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);
                if (choice == 0) JOptionPane.showMessageDialog(frame, "Current Key: " + ACCESS_KEY);
                else if (choice == 1) {
                    String nk = JOptionPane.showInputDialog(frame, "New Key:");
                    if (nk != null && !nk.isEmpty()) {
                        ACCESS_KEY = nk;
                        JOptionPane.showMessageDialog(frame, "Updated!");
                    }
                }
            }
        });

        helpBtn.addActionListener(e -> {
            JPanel panel = new JPanel(new BorderLayout(10, 10));
            String helpMsg = "<html><body style='width: 350px; padding: 10px;'>" +
                    "<h2 style='color: #D4AF37;'>" + SYSTEM_NAME + " Support</h2>" +
                    "<b>Staff:</b> Acheampong Kenny Omari.<br><br>" +
                    "<b>Location:</b> " + LOCATION + "<br><br>" +
                    "<b>Contact School:</b><br>" +
                    "📞 Phone: +233 54 363 8719<br>" +
                    "✉ Email: CertifiedAcademicExcellence@gmail.com<br><br>" +
                    "<b>System:</b> Reports are professionally verified." +
                    "</body></html>";

            JLabel content = new JLabel(helpMsg);
            JButton sendEmailBtn = new JButton("Open Email Draft");
            styleBtn(sendEmailBtn, new Color(40, 80, 150));

            sendEmailBtn.addActionListener(ev -> {
                try {
                    Desktop.getDesktop().mail(new URI("mailto:CertifiedAcademicExcellence@gmail.com?subject=System%20Support%20Request"));
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(frame, "Could not open email client automatically.");
                }
            });

            panel.add(content, BorderLayout.CENTER);
            panel.add(sendEmailBtn, BorderLayout.SOUTH);
            JOptionPane.showMessageDialog(frame, panel, "SYSTEM SUPPORT", JOptionPane.INFORMATION_MESSAGE);
        });

        enterBtn.addActionListener(e -> {
            darkMode = themeBox.getSelectedItem().equals("Premium Dark Mode");
            prefs.putBoolean("THEME_PREF", darkMode);
            if (staffField.getText().equals("Acheampong Kenny Omari") && new String(keyField.getPassword()).equals(ACCESS_KEY)) {
                CURRENT_STAFF = staffField.getText();
                frame.dispose();
                showTermsAndConditions();
            } else {
                JOptionPane.showMessageDialog(frame, "INVALID CREDENTIALS", "ACCESS DENIED", 0);
            }
        });

        mainContainer.add(loginBox, BorderLayout.CENTER);
        frame.add(mainContainer);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    // --- TERMS AND CONDITIONS GATEWAY ---
    private static void showTermsAndConditions() {
        String tcMsg = "<html><body style='width: 400px; padding: 10px; font-family: Serif;'>" +
                "<h1 style='color: #D4AF37; text-align: center;'>UNIVERSITY ACADEMIC PORTAL</h1>" +
                "<h3 style='text-align: center;'>Terms & Conditions of Use</h3>" +
                "<hr><br>" +
                "<b>1. Academic Integrity:</b> Grade manipulation is strictly prohibited.<br><br>" +
                "<b>2. Data Privacy:</b> Student records are confidential.<br><br>" +
                "<b>3. Authorized Access:</b> Exclusive use for authorized faculty.<br><br>" +
                "<b>4. Verification:</b> Reports are subject to registrar verification.<br><br>" +
                "<p style='text-align: center; color: #888;'>By clicking 'I AGREE', you acknowledge and accept these terms.</p>" +
                "</body></html>";

        JDialog dialog = new JDialog((JFrame) null, "University Policy Acknowledgement", true);
        dialog.setLayout(new BorderLayout());
        JLabel content = new JLabel(tcMsg);
        content.setBorder(new EmptyBorder(15, 15, 15, 15));
        JButton agreeBtn = new JButton("I AGREE & ENTER DASHBOARD");
        styleBtn(agreeBtn, new Color(20, 80, 20));
        agreeBtn.addActionListener(e -> {
            dialog.dispose();
            createDashboard();
        });
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnPanel.setOpaque(false);
        btnPanel.add(agreeBtn);
        dialog.add(content, BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(null);
        dialog.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                System.exit(0);
            }
        });
        dialog.setVisible(true);
    }

    // --- MAIN DASHBOARD INTERFACE ---
    public static void createDashboard() {
        JFrame frame = new JFrame(SYSTEM_NAME + " - STAFF: " + CURRENT_STAFF);
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.setSize(1400, 950);

        frame.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                if (JOptionPane.showConfirmDialog(frame, "Exit System?", "CONFIRM", 0) == 0) System.exit(0);
            }
        });

        Color dynamicBG = darkMode ? SEA_BLUE : WOOD_LIGHT;
        Color dynamicText = darkMode ? Color.WHITE : WOOD_BROWN;

        JPanel bgPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(dynamicBG);
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };

        JPanel navBar = new JPanel(new BorderLayout());
        navBar.setBackground(darkMode ? new Color(5, 10, 20) : WOOD_BROWN);
        navBar.setPreferredSize(new Dimension(100, 80));
        JLabel brand = new JLabel("  📊 " + SYSTEM_NAME, JLabel.LEFT);
        brand.setForeground(GOLD_ACCENT);
        brand.setFont(new Font("Serif", Font.BOLD, 26));

        JButton backBtn = new JButton("⬅ LOGOUT ");
        styleBtn(backBtn, new Color(160, 40, 40));
        backBtn.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(frame, "Logout?", "CONFIRM", 0) == 0) {
                frame.dispose();
                loginScreen();
            }
        });
        navBar.add(brand, BorderLayout.WEST);
        navBar.add(backBtn, BorderLayout.EAST);

        JPanel topSection = new JPanel(new GridLayout(2, 1));
        topSection.setOpaque(false);

        JPanel inputArea = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 25));
        inputArea.setOpaque(false);
        JTextField nameIn = new JTextField(15);
        JTextField scoreIn = new JTextField(8);
        JButton addBtn = new JButton("ADD STUDENT");

        JButton autoSaveBtn = new JButton("Auto-Save: " + (autoSaveEnabled ? "ON" : "OFF"));
        styleBtn(autoSaveBtn, autoSaveEnabled ? new Color(0, 120, 0) : new Color(120, 120, 120));

        String[] loads = {"[SELECT CLASS SIZE]", "Load 50 Records", "Load 100 Records", "Load 150 Records", "Load 200 Records"};
        JComboBox<String> loadBox = new JComboBox<>(loads);
        styleBtn(addBtn, darkMode ? new Color(20, 60, 100) : WOOD_BROWN);

        inputArea.add(label("NAME:", dynamicText));
        inputArea.add(nameIn);
        inputArea.add(label("SCORE:", dynamicText));
        inputArea.add(scoreIn);
        inputArea.add(addBtn);
        inputArea.add(autoSaveBtn);
        inputArea.add(loadBox);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        filterPanel.setOpaque(false);
        searchIn = new JTextField(35);
        searchIn.setBackground(darkMode ? new Color(15, 30, 50) : Color.WHITE);
        searchIn.setForeground(darkMode ? Color.WHITE : Color.BLACK);
        searchIn.setFont(new Font("Arial", Font.BOLD, 20));
        searchIn.setHorizontalAlignment(JTextField.CENTER);
        searchIn.setBorder(BorderFactory.createTitledBorder(new LineBorder(GOLD_ACCENT, 2), "🔍 SEARCH NAME", 0, 0, new Font("Arial", Font.BOLD, 11), dynamicText));

        String[] viewOptions = {"VIEW: ALL GENDERS", "VIEW: MALE ONLY", "VIEW: FEMALE ONLY"};
        viewFilterBox = new JComboBox<>(viewOptions);
        viewFilterBox.setPreferredSize(new Dimension(250, 50));
        viewFilterBox.setFont(new Font("Arial", Font.BOLD, 14));

        filterPanel.add(searchIn);
        filterPanel.add(viewFilterBox);
        topSection.add(inputArea);
        topSection.add(filterPanel);

        studentList = new JList<>(model);
        studentList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        studentList.setOpaque(true);
        studentList.setBackground(darkMode ? new Color(10, 20, 40) : new Color(250, 248, 240));
        studentList.setForeground(dynamicText);
        studentList.setFont(new Font("Monospaced", Font.BOLD, 22));
        studentList.setCellRenderer(new ShadowCellRenderer(dynamicText));

        JScrollPane scroll = new JScrollPane(studentList);
        scroll.setBorder(new EmptyBorder(10, 60, 10, 60));

        JPanel footer = new JPanel(new GridLayout(2, 2));
        footer.setPreferredSize(new Dimension(100, 130));
        footer.setBackground(darkMode ? new Color(5, 5, 10) : WOOD_BROWN);
        setupStat(avgLabel, GOLD_ACCENT);
        setupStat(highLabel, Color.GREEN);
        setupStat(lowLabel, Color.ORANGE);
        setupStat(tierLabel, Color.CYAN);
        footer.add(avgLabel);
        footer.add(highLabel);
        footer.add(lowLabel);
        footer.add(tierLabel);

        JPanel rightMenu = new JPanel(new GridLayout(7, 1, 10, 15));
        rightMenu.setOpaque(false);
        rightMenu.setBorder(new EmptyBorder(20, 10, 20, 25));

        JButton saveBtn = new JButton("💾 SAVE RECORDS");
        JButton bBtn = new JButton("BAR PLOT");
        JButton pBtn = new JButton("DUAL PIE ANALYSIS");
        JButton prtBtn = new JButton("PRINT REPORT");
        JButton exBtn = new JButton("EXPORT DATA (PDF)");
        JButton impBtn = new JButton("📥 IMPORT DATA");
        JButton rstBtn = new JButton("RESET CURRENT LIST");

        styleBtn(saveBtn, new Color(30, 100, 60));
        styleBtn(bBtn, darkMode ? new Color(40, 70, 110) : WOOD_BROWN);
        styleBtn(pBtn, darkMode ? new Color(40, 70, 110) : WOOD_BROWN);
        styleBtn(prtBtn, new Color(70, 70, 70));
        styleBtn(exBtn, new Color(180, 140, 40));
        styleBtn(impBtn, new Color(40, 120, 120));
        styleBtn(rstBtn, new Color(140, 0, 0));

        rightMenu.add(saveBtn);
        rightMenu.add(bBtn);
        rightMenu.add(pBtn);
        rightMenu.add(prtBtn);
        rightMenu.add(exBtn);
        rightMenu.add(impBtn);
        rightMenu.add(rstBtn);

        bgPanel.add(navBar, BorderLayout.NORTH);
        bgPanel.add(topSection, BorderLayout.CENTER);
        bgPanel.add(scroll, BorderLayout.SOUTH);

        refresh();
        update();

        addBtn.addActionListener(e -> {
            if (!nameIn.getText().isEmpty()) {
                names.add(nameIn.getText().toUpperCase() + " | ID: " + (1000 + new Random().nextInt(9000)));
                scores.add(Integer.parseInt(scoreIn.getText()));
                genders.add("MALE");
                applyFilters();
                update();
                if (autoSaveEnabled) silentSave();
                nameIn.setText("");
                scoreIn.setText("");
                nameIn.requestFocus();
            }
        });

        saveBtn.addActionListener(e -> saveDataToStorage());

        rstBtn.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(frame, "Clear this list?", "RESET", 0) == 0) {
                names.clear();
                scores.clear();
                genders.clear();
                model.clear();
                update();
            }
        });

        prtBtn.addActionListener(e -> printProfessionalReport(false));
        exBtn.addActionListener(e -> printProfessionalReport(true));
        impBtn.addActionListener(e -> importData(frame));

        loadBox.addActionListener(e -> {
            String val = (String) loadBox.getSelectedItem();
            if (val != null && val.contains("Load")) {
                int size = Integer.parseInt(val.replaceAll("\\D", ""));
                generateData(size);
                applyFilters();
                update();
                loadBox.setSelectedIndex(0);
                if (autoSaveEnabled) silentSave();
                studentList.requestFocus();
                if (!model.isEmpty()) studentList.setSelectedIndex(0);
            }
        });

        searchIn.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                applyFilters();
                update();
            }

            public void removeUpdate(DocumentEvent e) {
                applyFilters();
                update();
            }

            public void changedUpdate(DocumentEvent e) {
                applyFilters();
                update();
            }
        });

        viewFilterBox.addActionListener(e -> {
            applyFilters();
            update();
        });

        bBtn.addActionListener(e -> showBar());
        pBtn.addActionListener(e -> showPie());

        frame.add(bgPanel);
        frame.add(footer, BorderLayout.SOUTH);
        frame.add(rightMenu, BorderLayout.EAST);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    // --- DATA IMPORT FROM EXTERNAL FILES ---
    private static void importData(JFrame parent) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select Student Records File");
        fileChooser.setFileFilter(new FileNameExtensionFilter("Data Files (CSV, TXT, XLSX, PDF, DOCX)", "csv", "txt", "xlsx", "pdf", "docx"));

        int userSelection = fileChooser.showOpenDialog(parent);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToImport = fileChooser.getSelectedFile();
            String fileName = fileToImport.getName().toLowerCase();

            try {
                int importedCount = 0;
                if (fileName.endsWith(".csv") || fileName.endsWith(".txt")) {
                    Scanner scanner = new Scanner(fileToImport);
                    while (scanner.hasNextLine()) {
                        String line = scanner.nextLine();
                        String[] parts = line.split(",");
                        if (parts.length >= 2) {
                            names.add(parts[0].trim().toUpperCase() + " | ID: " + (1000 + new Random().nextInt(9000)));
                            scores.add(Integer.parseInt(parts[1].trim()));
                            genders.add(parts.length > 2 ? parts[2].trim().toUpperCase() : "MALE");
                            importedCount++;
                        }
                    }
                    scanner.close();
                } else {
                    JOptionPane.showMessageDialog(parent, "Advanced parsing for " + fileName.substring(fileName.lastIndexOf(".")) + " requires external libraries (Apache POI/PDFBox).\nPlease use .csv or .txt for now.", "Library Required", JOptionPane.INFORMATION_MESSAGE);
                }

                if (importedCount > 0) {
                    applyFilters();
                    update();
                    if (autoSaveEnabled) silentSave();
                    JOptionPane.showMessageDialog(parent, "Successfully imported " + importedCount + " students!");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(parent, "Error reading file: " + ex.getMessage(), "Import Error", 0);
            }
        }
    }

    // --- GRADING REMARK LOGIC ---
    private static String getRemark(int s) {
        if (s >= 85) return "OUTSTANDING";
        if (s >= 75) return "EXCELLENT";
        if (s >= 65) return "VERY GOOD";
        if (s >= 55) return "SATISFACTORY";
        if (s >= PASS_MARK) return "PASS";
        return "FAIL";
    }

    // --- REPORT GENERATION AND PRINTING ---
    private static void printProfessionalReport(boolean isExport) {
        if (names.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No dataset to process!");
            return;
        }

        String[] options = {"Selected Student(s)", "All Students", "Males Only", "Females Only", "Cancel"};
        int choice = JOptionPane.showOptionDialog(null,
                "What would you like to " + (isExport ? "Export" : "Print") + "?",
                "PRINT SELECTION",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null, options, options[1]);

        if (choice == 4 || choice == -1) return;

        class StudentData {
            String name, gender;
            int score, position;
        }
        List<StudentData> allStudents = new ArrayList<>();
        for (int i = 0; i < names.size(); i++) {
            StudentData sd = new StudentData();
            sd.name = names.get(i);
            sd.score = scores.get(i);
            sd.gender = genders.get(i);
            allStudents.add(sd);
        }

        allStudents.sort((a, b) -> Integer.compare(b.score, a.score));
        for (int i = 0; i < allStudents.size(); i++) {
            if (i > 0 && allStudents.get(i).score == allStudents.get(i - 1).score) {
                allStudents.get(i).position = allStudents.get(i - 1).position;
            } else {
                allStudents.get(i).position = i + 1;
            }
        }

        final List<StudentData> printList = new ArrayList<>();

        if (choice == 0) {
            List<String> selectedValues = studentList.getSelectedValuesList();
            if (selectedValues.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Please select student(s) from the list!");
                return;
            }
            for (String val : selectedValues) {
                String targetName = val.split(" ► ")[1].split(" \\(")[0];
                for (StudentData s : allStudents) {
                    if (s.name.contains(targetName)) {
                        printList.add(s);
                        break;
                    }
                }
            }
        } else if (choice == 1) {
            printList.addAll(allStudents);
        } else if (choice == 2) {
            for (StudentData s : allStudents) if (s.gender.equals("MALE")) printList.add(s);
        } else if (choice == 3) {
            for (StudentData s : allStudents) if (s.gender.equals("FEMALE")) printList.add(s);
        }

        PrinterJob job = PrinterJob.getPrinterJob();
        job.setPrintable((pg, pf, pageNum) -> {
            Graphics2D g2 = (Graphics2D) pg;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.translate(pf.getImageableX(), pf.getImageableY());

            int itemsPerPage = 32;
            int totalPages = (int) Math.ceil((double) printList.size() / itemsPerPage);
            if (pageNum >= totalPages) return Printable.NO_SUCH_PAGE;

            Graphics2D gWatermark = (Graphics2D) g2.create();
            gWatermark.setColor(new Color(200, 200, 200, 45));
            gWatermark.setFont(new Font("Arial", Font.BOLD, 100));
            AffineTransform at = new AffineTransform();
            at.translate(pf.getWidth() / 2.8, pf.getHeight() / 1.8);
            at.rotate(Math.toRadians(-45));
            gWatermark.setTransform(at);
            gWatermark.drawString("CERTIFIED", 0, 0);
            gWatermark.dispose();

            g2.setFont(new Font("Monospaced", Font.PLAIN, 7));
            g2.setColor(Color.LIGHT_GRAY);
            String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
            g2.drawString("PRINTED: " + timestamp, 420, 25);

            g2.setColor(Color.BLACK);
            g2.setFont(new Font("Serif", Font.BOLD, 22));
            g2.drawString(SYSTEM_NAME, 50, 45);

            g2.setFont(new Font("Serif", Font.PLAIN, 10));
            g2.drawString("Official Academic Report | Location: " + LOCATION, 50, 60);
            g2.drawString("Report Type: " + options[choice], 50, 72);
            g2.drawLine(50, 80, 520, 80);

            int y = 120;
            g2.setFont(new Font("Arial", Font.BOLD, 10));
            g2.drawString("STUDENT NAME", 55, y - 10);
            g2.drawString("SEX", 250, y - 10);
            g2.drawString("SCORE", 300, y - 10);
            g2.drawString("POS", 360, y - 10);
            g2.drawString("REMARK", 420, y - 10);
            g2.drawLine(50, y - 5, 520, y - 5);

            g2.setFont(new Font("Monospaced", Font.PLAIN, 9));
            int start = pageNum * itemsPerPage;
            int end = Math.min(start + itemsPerPage, printList.size());
            for (int i = start; i < end; i++) {
                StudentData s = printList.get(i);
                String shortName = s.name.split(" \\|")[0];
                g2.drawString(shortName.length() > 30 ? shortName.substring(0, 27) + "..." : shortName, 55, y + 10);
                g2.drawString(s.gender.substring(0, 1), 255, y + 10);
                g2.drawString(String.valueOf(s.score), 305, y + 10);
                g2.drawString(s.position + getOrdinal(s.position), 365, y + 10);
                g2.drawString(getRemark(s.score), 425, y + 10);
                y += 18;
            }

            if (pageNum == totalPages - 1) {
                int sigY = 740;
                g2.setStroke(new BasicStroke(1.2f));
                g2.setColor(new Color(10, 40, 120));
                g2.setFont(new Font("Serif", Font.ITALIC, 32));
                g2.drawString("C", 70, sigY - 25);
                g2.draw(new java.awt.geom.QuadCurve2D.Float(75, sigY - 30, 140, sigY - 60, 190, sigY - 20));
                g2.draw(new java.awt.geom.QuadCurve2D.Float(80, sigY - 20, 130, sigY - 10, 200, sigY - 35));
                g2.setColor(Color.BLACK);
                g2.setFont(new Font("Arial", Font.BOLD, 10));
                g2.drawLine(50, sigY, 210, sigY);
                g2.drawString("CLIFFORD ASANTE", 80, sigY + 15);
                g2.setFont(new Font("Arial", Font.PLAIN, 8));
                g2.drawString("HEAD OF ACADEMICS", 85, sigY + 28);
                g2.setColor(new Color(20, 20, 100));
                g2.setFont(new Font("Serif", Font.ITALIC, 32));
                g2.drawString("K", 370, sigY - 25);
                g2.draw(new java.awt.geom.QuadCurve2D.Float(370, sigY - 15, 450, sigY - 70, 520, sigY - 25));
                g2.setColor(Color.BLACK);
                g2.setFont(new Font("Arial", Font.BOLD, 10));
                g2.drawLine(350, sigY, 520, sigY);
                g2.drawString(CURRENT_STAFF.toUpperCase(), 370, sigY + 15);
                g2.setFont(new Font("Arial", Font.PLAIN, 8));
                g2.drawString("FACULTY ADVISOR", 395, sigY + 28);
            }
            return Printable.PAGE_EXISTS;
        });

        if (job.printDialog()) {
            try {
                job.print();
                if (isExport) JOptionPane.showMessageDialog(null, "Export Complete!");
            } catch (PrinterException e) {
                e.printStackTrace();
            }
        }
    }

    // --- HELPER: ORDINAL NUMBER GENERATOR ---
    private static String getOrdinal(int i) {
        String[] suffixes = new String[]{"th", "st", "nd", "rd", "th", "th", "th", "th", "th", "th"};
        switch (i % 100) {
            case 11:
            case 12:
            case 13:
                return "th";
            default:
                return suffixes[i % 10];
        }
    }

    // --- DATA SAVING & LOADING (PREFERENCES) ---
    private static void silentSave() {
        StringBuilder sbNames = new StringBuilder();
        StringBuilder sbScores = new StringBuilder();
        StringBuilder sbGens = new StringBuilder();
        for (int i = 0; i < names.size(); i++) {
            sbNames.append(names.get(i)).append(";;;");
            sbScores.append(scores.get(i)).append(";;;");
            sbGens.append(genders.get(i)).append(";;;");
        }
        prefs.put("SAVED_NAMES", sbNames.toString());
        prefs.put("SAVED_SCORES", sbScores.toString());
        prefs.put("SAVED_GENDERS", sbGens.toString());
    }

    private static void saveDataToStorage() {
        silentSave();
        JOptionPane.showMessageDialog(null, "RECORDS SAVED", "SUCCESS", 1);
    }

    private static void loadDataFromStorage() {
        String sn = prefs.get("SAVED_NAMES", "");
        String ss = prefs.get("SAVED_SCORES", "");
        String sg = prefs.get("SAVED_GENDERS", "");
        if (!sn.isEmpty()) {
            names.clear();
            scores.clear();
            genders.clear();
            String[] nArr = sn.split(";;;");
            String[] sArr = ss.split(";;;");
            String[] gArr = sg.split(";;;");
            for (int i = 0; i < nArr.length; i++) {
                if (!nArr[i].isEmpty()) {
                    names.add(nArr[i]);
                    scores.add(Integer.parseInt(sArr[i]));
                    genders.add(i < gArr.length ? gArr[i] : "MALE");
                }
            }
        }
    }

    // --- CUSTOM UI: LIST CELL RENDERER ---
    static class ShadowCellRenderer extends DefaultListCellRenderer {
        Color txtColor;

        ShadowCellRenderer(Color c) {
            this.txtColor = c;
        }

        @Override
        public Component getListCellRendererComponent(JList<?> list, Object val, int idx, boolean isSel, boolean focus) {
            return new JLabel(val.toString()) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setFont(list.getFont());
                    String text = val.toString();
                    if (isSel) {
                        g2.setColor(new Color(212, 175, 55, 60));
                        g2.fillRect(0, 0, getWidth(), getHeight());
                    }
                    g2.setColor(new Color(0, 0, 0, 100));
                    g2.drawString(text, 2, 22);
                    if (text.contains("GRADE: ")) {
                        String sStr = text.split("GRADE: ")[1].split(" ")[0];
                        int sc = Integer.parseInt(sStr);
                        if (sc >= 40 && sc < PASS_MARK) g2.setColor(Color.ORANGE);
                        else if (sc < 40) g2.setColor(Color.RED);
                        else if (text.contains("🏆")) g2.setColor(GOLD_ACCENT);
                        else if (isSel) g2.setColor(Color.YELLOW);
                        else g2.setColor(txtColor);
                    } else {
                        g2.setColor(txtColor);
                    }
                    g2.drawString(text, 0, 20);
                }

                @Override
                public Dimension getPreferredSize() {
                    return new Dimension(list.getWidth(), 38);
                }
            };
        }
    }

    // --- VISUALIZATION: BAR CHART ---
    public static void showBar() {
        JFrame f = new JFrame("FULL BAR ANALYSIS");
        f.setSize(1200, 800);
        JPanel barPanel = new JPanel() {
            @Override
            public Dimension getPreferredSize() {
                int minWidth = names.size() * 55;
                return new Dimension(Math.max(1150, minWidth), 650);
            }

            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                this.setBackground(darkMode ? SEA_BLUE : WOOD_LIGHT);
                if (scores.isEmpty()) return;
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int numStudents = names.size(), padding = 60;
                int chartHeight = getHeight() - 280;
                int bw = 40, gap = 15;
                for (int i = 0; i < numStudents; i++) {
                    int barH = (int) ((scores.get(i) / 100.0) * chartHeight);
                    int x = padding + (i * (bw + gap));
                    int y = getHeight() - 220 - barH;
                    g2.setColor(scores.get(i) >= PASS_MARK ? GOLD_ACCENT : Color.RED);
                    g2.fillRect(x, y, bw, barH);
                    g2.setColor(darkMode ? Color.WHITE : Color.BLACK);
                    g2.setFont(new Font("Arial", Font.BOLD, 12));
                    Graphics2D gRot = (Graphics2D) g2.create();
                    gRot.translate(x + (bw / 2), getHeight() - 200);
                    gRot.rotate(Math.toRadians(90));
                    gRot.drawString(names.get(i).split(" \\|")[0], 0, 5);
                    gRot.dispose();
                    g2.drawString(String.valueOf(scores.get(i)), x + (bw / 4), y - 5);
                }
            }
        };
        JScrollPane scroll = new JScrollPane(barPanel);
        scroll.getHorizontalScrollBar().setUnitIncrement(16);
        f.add(scroll);
        f.setLocationRelativeTo(null);
        f.setVisible(true);
    }

    // --- VISUALIZATION: PIE AND DONUT CHARTS ---
    public static void showPie() {
        JFrame f = new JFrame("ADVANCED ACADEMIC DISTRIBUTION");
        f.setSize(1700, 950);
        f.setLayout(new BorderLayout());
        JPanel mainChartPanel = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                this.setBackground(darkMode ? SEA_BLUE : WOOD_LIGHT);
                if (scores.isEmpty()) return;
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int r = 160, midY = getHeight() / 2;
                Color[] colors = {GOLD_ACCENT, Color.CYAN, new Color(50, 205, 50), Color.MAGENTA, Color.PINK, Color.ORANGE, Color.YELLOW, Color.WHITE, new Color(100, 149, 237), new Color(120, 80, 200), new Color(0, 200, 150), Color.LIGHT_GRAY};
                int cx1 = getWidth() / 4;
                double totalScore = 0;
                for (int s : scores) totalScore += s;
                double start = 0;
                g2.setFont(new Font("Serif", Font.BOLD, 26));
                g2.setColor(GOLD_ACCENT);
                g2.drawString("STUDENT SCORE DISTRIBUTION (DONUT)", cx1 - 250, 80);
                for (int i = 0; i < names.size(); i++) {
                    double angle = (scores.get(i) / totalScore) * 360;
                    Arc2D.Double slice = new Arc2D.Double(cx1 - r, midY - r, 2 * r, 2 * r, start, angle, Arc2D.PIE);
                    g2.setColor(colors[i % colors.length]);
                    g2.fill(slice);
                    String fullName = names.get(i).split(" \\|")[0];
                    double labelAngle = Math.toRadians(start + angle / 2);
                    int edgeX = (int) (cx1 + r * Math.cos(-labelAngle));
                    int edgeY = (int) (midY + r * Math.sin(-labelAngle));
                    int anchorX = (int) (cx1 + (r + 60) * Math.cos(-labelAngle));
                    int anchorY = (int) (midY + (r + 60) * Math.sin(-labelAngle));
                    g2.setColor(new Color(150, 150, 150, 150));
                    g2.setStroke(new BasicStroke(1));
                    g2.drawLine(edgeX, edgeY, anchorX, anchorY);
                    g2.setFont(new Font("Arial", Font.BOLD, 11));
                    g2.setColor(darkMode ? Color.WHITE : Color.BLACK);
                    if (anchorX < cx1) {
                        FontMetrics fm = g2.getFontMetrics();
                        g2.drawString(fullName, anchorX - fm.stringWidth(fullName) - 5, anchorY);
                    } else {
                        g2.drawString(fullName, anchorX + 5, anchorY);
                    }
                    start += angle;
                }
                g2.setColor(darkMode ? SEA_BLUE : WOOD_LIGHT);
                g2.fillOval(cx1 - (r / 2), midY - (r / 2), r, r);
                g2.setColor(GOLD_ACCENT);
                g2.setStroke(new BasicStroke(2));
                g2.drawOval(cx1 - (r / 2), midY - (r / 2), r, r);
                int cx2 = (int) (getWidth() * 0.70);
                int passCount = 0;
                for (int s : scores) if (s >= PASS_MARK) passCount++;
                int failCount = scores.size() - passCount;
                double classTotal = scores.size();
                double passAngle = (passCount / classTotal) * 360;
                double passPct = (passCount / classTotal) * 100;
                double failPct = (failCount / classTotal) * 100;
                g2.setFont(new Font("Serif", Font.BOLD, 26));
                g2.setColor(GOLD_ACCENT);
                g2.drawString("PERFORMANCE RATIO", cx2 - 120, 80);
                g2.setColor(new Color(34, 139, 34));
                g2.fillArc(cx2 - r, midY - r, 2 * r, 2 * r, 0, (int) passAngle);
                g2.setColor(new Color(178, 34, 34));
                g2.fillArc(cx2 - r, midY - r, 2 * r, 2 * r, (int) passAngle, (int) (360 - passAngle));
                g2.setColor(darkMode ? SEA_BLUE : WOOD_LIGHT);
                g2.fillOval(cx2 - (r / 2), midY - (r / 2), r, r);
                g2.setFont(new Font("Arial", Font.BOLD, 32));
                int statsY = midY + r + 30;
                if (passCount > 0) {
                    String pText = "PASS: " + passCount + " (" + String.format("%.1f", passPct) + "%)";
                    g2.setColor(new Color(0, 50, 0, 180));
                    g2.fillRoundRect(cx2 - 170, statsY, 340, 60, 15, 15);
                    g2.setColor(new Color(0, 255, 0));
                    g2.drawRoundRect(cx2 - 170, statsY, 340, 60, 15, 15);
                    g2.drawString(pText, cx2 - 150, statsY + 42);
                }
                if (failCount > 0) {
                    String fText = "FAIL: " + failCount + " (" + String.format("%.1f", failPct) + "%)";
                    g2.setColor(new Color(50, 0, 0, 180));
                    g2.fillRoundRect(cx2 - 170, statsY + 70, 340, 60, 15, 15);
                    g2.setColor(new Color(255, 50, 50));
                    g2.drawRoundRect(cx2 - 170, statsY + 70, 340, 60, 15, 15);
                    g2.drawString(fText, cx2 - 150, statsY + 112);
                }
            }
        };

        DefaultListModel<String> distModel = new DefaultListModel<>();
        for (int i = 0; i < names.size(); i++) distModel.addElement(" ■ " + names.get(i).split(" \\|")[0]);
        JList<String> distList = new JList<>(distModel);
        distList.setBackground(darkMode ? new Color(15, 25, 45) : Color.WHITE);
        distList.setCellRenderer(new DefaultListCellRenderer() {
            Color[] colors = {GOLD_ACCENT, Color.CYAN, new Color(50, 205, 50), Color.MAGENTA, Color.PINK, Color.ORANGE, Color.YELLOW, Color.WHITE, Color.BLUE, new Color(120, 80, 200), new Color(0, 200, 150), Color.LIGHT_GRAY};

            public Component getListCellRendererComponent(JList<?> list, Object val, int idx, boolean isSel, boolean focus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, val, idx, isSel, focus);
                l.setForeground(colors[idx % colors.length]);
                return l;
            }
        });

        DefaultListModel<String> perfModel = new DefaultListModel<>();
        for (int i = 0; i < names.size(); i++) {
            String status = scores.get(i) >= PASS_MARK ? "PASS" : "FAIL";
            perfModel.addElement(String.format(" %s: %d [%s]", names.get(i).split(" \\|")[0], scores.get(i), status));
        }
        JList<String> perfList = new JList<>(perfModel);
        perfList.setBackground(darkMode ? new Color(15, 25, 45) : Color.WHITE);
        perfList.setCellRenderer(new DefaultListCellRenderer() {
            public Component getListCellRendererComponent(JList<?> list, Object val, int idx, boolean isSel, boolean focus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, val, idx, isSel, focus);
                if (val.toString().contains("FAIL")) l.setForeground(new Color(255, 80, 80));
                else l.setForeground(new Color(50, 255, 50));
                return l;
            }
        });

        JPanel legendContainer = new JPanel(new GridLayout(2, 1, 0, 10));
        legendContainer.setPreferredSize(new Dimension(300, 0));
        legendContainer.setOpaque(false);
        JScrollPane s1 = new JScrollPane(distList);
        s1.setBorder(BorderFactory.createTitledBorder(new LineBorder(GOLD_ACCENT), "DISTRIBUTION KEY", 0, 0, null, GOLD_ACCENT));
        JScrollPane s2 = new JScrollPane(perfList);
        s2.setBorder(BorderFactory.createTitledBorder(new LineBorder(Color.RED), "PERFORMANCE KEY", 0, 0, null, Color.RED));
        legendContainer.add(s1);
        legendContainer.add(s2);

        JButton saveImgBtn = new JButton("💾 EXPORT ANALYSIS AS PNG");
        styleBtn(saveImgBtn, new Color(40, 80, 150));
        saveImgBtn.addActionListener(e -> {
            try {
                BufferedImage image = new BufferedImage(mainChartPanel.getWidth(), mainChartPanel.getHeight(), BufferedImage.TYPE_INT_RGB);
                mainChartPanel.paint(image.getGraphics());
                ImageIO.write(image, "PNG", new File("Academic_Analysis_" + System.currentTimeMillis() + ".png"));
                JOptionPane.showMessageDialog(f, "High-Resolution Image Saved!");
            } catch (Exception ex) {
            }
        });

        JPanel footer = new JPanel();
        footer.setBackground(darkMode ? Color.BLACK : Color.WHITE);
        footer.add(saveImgBtn);
        f.add(mainChartPanel, BorderLayout.CENTER);
        f.add(legendContainer, BorderLayout.EAST);
        f.add(footer, BorderLayout.SOUTH);
        f.setLocationRelativeTo(null);
        f.setVisible(true);
    }

    // --- HELPER: SAMPLE DATA GENERATOR ---
    private static void generateData(int n) {
        names.clear();
        scores.clear();
        genders.clear();
        Random r = new Random(n);
        int scoreCeiling = 88 + r.nextInt(10);
        String[] maleF = {"Kofi", "Yaw", "Kwame", "Tetteh", "Mensah", "Kojo", "Ekow", "Kweku", "Dela", "Kafui"};
        String[] femaleF = {"Abena", "Ama", "Esi", "Aku", "Adjoa", "Yaa", "Baaba", "Dzifa", "Selasi"};
        String[] lNames = {"Mensah", "Osei", "Annan", "Appiah", "Owusu", "Danquah", "Kuffour", "Asante", "Agyemang", "Sarpong", "Bonsu", "Opoku", "Boateng", "Acheampong", "Edusei", "Amoah"};
        for (int i = 0; i < n; i++) {
            String g = (r.nextBoolean()) ? "MALE" : "FEMALE";
            String fName = (g.equals("MALE")) ? maleF[r.nextInt(maleF.length)] : femaleF[r.nextInt(femaleF.length)];
            String randomName = fName + " " + lNames[r.nextInt(lNames.length)];
            names.add(randomName + " | ID: " + (1000 + r.nextInt(9000)) + "-" + i);
            int score = 30 + r.nextInt(scoreCeiling - 30 + 1);
            scores.add(score);
            genders.add(g);
        }
    }

    // --- GRAPHICS: LOGO DRAWING LOGIC ---
    private static void drawLogo(Graphics g, int w, int h, String msg, boolean dark) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int centerX = w / 2, centerY = 160;
        int[] shieldX = {centerX, centerX + 100, centerX + 100, centerX, centerX - 100, centerX - 100};
        int[] shieldY = {centerY - 130, centerY - 90, centerY + 40, centerY + 100, centerY + 40, centerY - 90};
        GradientPaint shieldFill = new GradientPaint(centerX, centerY - 100, SLATE_BLUE, centerX, centerY + 100, Color.BLACK);
        g2.setPaint(shieldFill);
        g2.fillPolygon(shieldX, shieldY, 6);
        g2.setColor(GOLD_ACCENT);
        g2.setStroke(new BasicStroke(6));
        g2.drawPolygon(shieldX, shieldY, 6);
        g2.setFont(new Font("Serif", Font.BOLD, 60));
        FontMetrics fmLogo = g2.getFontMetrics();
        g2.drawString("CAE", centerX - (fmLogo.stringWidth("CAE") / 2), centerY - 10);
        int nbW = 80, nbH = 50, nbX = centerX - (nbW / 2), nbY = centerY + 10;
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(nbX, nbY, nbW, nbH, 5, 5);
        g2.setColor(GOLD_ACCENT);
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(nbX, nbY, nbW, nbH, 5, 5);
        for (int i = 1; i <= 3; i++) g2.drawLine(nbX + 10, nbY + (i * 12), nbX + nbW - 10, nbY + (i * 12));
        g2.setColor(new Color(150, 0, 0));
        g2.fillRect(nbX - 5, nbY + 5, 8, nbH - 10);
        g2.setColor(GOLD_ACCENT);
        g2.setFont(new Font("Georgia", Font.BOLD, 28));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(msg, centerX - (fm.stringWidth(msg) / 2), centerY + 150);
        g2.setFont(new Font("Serif", Font.ITALIC + Font.BOLD, 18));
        g2.setColor(Color.WHITE);
        FontMetrics fmMotto = g2.getFontMetrics();
        g2.drawString(MOTTO, centerX - (fmMotto.stringWidth(MOTTO) / 2), centerY + 175);
    }

    // --- LOGIC: SEARCH AND FILTERING ---
    private static void applyFilters() {
        model.clear();
        String filterValue = (String) viewFilterBox.getSelectedItem();
        String searchFilter = searchIn.getText().toLowerCase();
        int maxScore = -1;
        if (!scores.isEmpty()) maxScore = Collections.max(scores);
        for (int i = 0; i < names.size(); i++) {
            String g = (i < genders.size()) ? genders.get(i) : "MALE";
            boolean matchesGender = filterValue.equals("VIEW: ALL GENDERS") || (filterValue.equals("VIEW: MALE ONLY") && g.equals("MALE")) || (filterValue.equals("VIEW: FEMALE ONLY") && g.equals("FEMALE"));
            boolean matchesSearch = names.get(i).toLowerCase().contains(searchFilter);
            if (matchesGender && matchesSearch) {
                String status = (scores.get(i) >= PASS_MARK) ? "[PASS]" : "[FAIL]";
                String trophy = (scores.get(i) == maxScore && maxScore > 0) ? " [🏆 HIGHEST]" : "";
                model.addElement(" ► " + names.get(i) + " (" + g.substring(0, 1) + ") | GRADE: " + scores.get(i) + " " + status + trophy);
            }
        }
    }

    private static void refresh() {
        applyFilters();
    }

    // --- UI HELPERS: STYLING AND LABELS ---
    private static void styleBtn(JButton b, Color bg) {
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorderPainted(false);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(8, 20, 8, 20));
    }

    private static void styleLinkBtn(JButton b) {
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFont(new Font("Arial", Font.ITALIC, 14));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private static JLabel label(String t, Color c) {
        JLabel l = new JLabel(t);
        l.setForeground(c);
        l.setFont(new Font("Segoe UI", Font.BOLD, 14));
        return l;
    }

    private static void setupStat(JLabel l, Color c) {
        l.setHorizontalAlignment(JLabel.CENTER);
        l.setForeground(c);
        l.setFont(new Font("Verdana", Font.BOLD, 20));
    }

    // --- LOGIC: UPDATE STATISTICS ---
    private static void update() {
        if (scores.isEmpty()) {
            avgLabel.setText("CLASS AVG: 0.00");
            highLabel.setText("HIGHEST: 0");
            lowLabel.setText("LOWEST: 0");
            tierLabel.setText("TIERS: 1st: 0 | 2nd U: 0 | 2nd L: 0");
            return;
        }
        double t = 0;
        int hi = 0, lo = 100;
        int first = 0, secU = 0, secL = 0;
        for (int s : scores) {
            t += s;
            hi = Math.max(hi, s);
            lo = Math.min(lo, s);
            if (s >= 70) first++;
            else if (s >= 60) secU++;
            else if (s >= 50) secL++;
        }
        avgLabel.setText("CLASS AVG: " + String.format("%.2f", t / scores.size()));
        highLabel.setText("HIGHEST: " + hi);
        lowLabel.setText("LOWEST: " + lo);
        tierLabel.setText("TIERS: 1st: " + first + " | 2nd U: " + secU + " | 2nd L: " + secL);
    }
}
