/**
 * @author Moyling @ Sedona Projects
 */
package org.sedona;

import org.sedona.actions.*;
import org.sedona.clientcryptor.crypt.DatCrypter;
import org.sedona.config.ConfigDebug;
import org.sedona.config.ConfigWindow;
import org.sedona.forms.JPopupTextArea;
import org.sedona.util.Util;
import org.sedona.xml.CryptVersionParser;
import org.sedona.xml.DescriptorParser;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Level;
import java.util.logging.LogManager;
import java.util.logging.Logger;

public class L2ClientDat extends JFrame {
    private static final Logger LOGGER = Logger.getLogger(L2ClientDat.class.getName());

    private static final Color SEDONA_BASE = new Color(14, 16, 15);
    private static final Color SEDONA_PANEL = new Color(27, 29, 26);
    private static final Color SEDONA_PANEL_ALT = new Color(38, 39, 33);
    private static final Color SEDONA_PANEL_EDGE = new Color(84, 73, 52);
    private static final Color SEDONA_EDITOR = new Color(23, 25, 23);
    private static final Color SEDONA_EDITOR_TEXT = new Color(232, 222, 195);
    private static final Color SEDONA_LINE = new Color(35, 37, 34);
    private static final Color SEDONA_ACCENT = new Color(218, 128, 55);
    private static final Color SEDONA_ACCENT_DARK = new Color(136, 72, 38);
    private static final Color SEDONA_ACCENT_SOFT = new Color(101, 62, 35);
    private static final Color SEDONA_LOG = new Color(8, 14, 12);
    private static final Color SEDONA_LOG_TEXT = new Color(154, 238, 177);
    private static final Color SEDONA_TEXT = new Color(245, 231, 198);
    private static final Color SEDONA_MUTED = new Color(174, 163, 137);
    private static final Border SEDONA_SECTION_BORDER = new CompoundBorder(new LineBorder(SEDONA_PANEL_EDGE, 1), new EmptyBorder(10, 12, 10, 12));

    private static final String DAT_STRUCTURE_STR = "Structures";
    public static final String ENABLED_STR = "Enabled";
    public static final String DISABLED_STR = "Disabled";
    private static final String OPEN_BTN_STR = "Open";
    private static final String SAVE_TXT_BTN_STR = "Save (TXT)";
    private static final String SAVE_DAT_BTN_STR = "Save (DAT)";
    private static final String DECRYPT_ALL_BTN_STR = "Unpack all";
    private static final String ENCRYPT_ALL_BTN_STR = "Pack all";
    private static final String PATCH_ALL_BTN_STR = "Patch all";
    private static final String SELECT_BTN_STR = "Select";
    private static final String FILE_SELECT_BTN_STR = "File select";
    private static final String ABORT_BTN_STR = "Abort";
    private static final String SOURCE_ENCRYPT_TYPE_STR = "Source";
    public static final String DETECT_STR = "Detect";
    public static final String NO_TRANSLATE_STR = "No translate";

    public static boolean DEV_MODE = false;

    private static SplashScreen _splashScreen = null;
    private static JTextArea _textPaneLog;
    private final ExecutorService _executorService = Executors.newCachedThreadPool();
    private final JPopupTextArea _textPaneMain;
    private final LineNumberingTextArea _lineNumberingTextArea;
    private final JComboBox<String> _jComboBoxChronicle;
    private final JComboBox<String> _jComboBoxEncrypt;
    private final JComboBox<String> _jComboBoxFormatter;
    private final ArrayList<JPanel> _actionPanels = new ArrayList<>();
    private final JButton _saveTxtButton;
    private final JButton _saveDatButton;
    private final JButton _abortTaskButton;
    private final JProgressBar _progressBar;

    private File _currentFileWindow = null;
    private ActionTask _progressTask = null;

    public static void main(String[] args) {
        // Create log folder.
        final File logFolder = new File(".", "log");
        logFolder.mkdir();

        // Create input stream for log file -- or store file data into memory.
        try (InputStream is = new FileInputStream(new File("./config/log.cfg"))) {
            LogManager.getLogManager().readConfiguration(is);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, null, e);
        }

        _splashScreen = SplashScreen.getSplashScreen();
        DEV_MODE = Util.contains(args, (Object) "-dev");

        ConfigWindow.load();
        ConfigDebug.load();

        CryptVersionParser.getInstance().parse();
        DescriptorParser.getInstance().parse();

        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    applySedonaLookAndFeel();
                    break;
                }
            }
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, null, ex);
        }

        EventQueue.invokeLater(L2ClientDat::new);
    }

    public L2ClientDat() {
        setTitle("L2 Client Editor - SedonaProject");
        setMinimumSize(new Dimension(1000, 600));
        setSize(new Dimension(ConfigWindow.WINDOW_WIDTH, ConfigWindow.WINDOW_HEIGHT));
        getContentPane().setLayout(new BorderLayout(0, 0));
        getContentPane().setBackground(SEDONA_BASE);
        setDefaultCloseOperation(3);
        setLocationRelativeTo(null);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent evt) {
                ConfigWindow.save("WINDOW_HEIGHT", String.valueOf(getHeight()));
                ConfigWindow.save("WINDOW_WIDTH", String.valueOf(getWidth()));
                System.exit(0);
            }
        });

        final JPanel buttonPane = new GradientPanel();
        buttonPane.setLayout(new BorderLayout(0, 14));
        buttonPane.setBorder(new CompoundBorder(new LineBorder(new Color(52, 43, 31), 1), new EmptyBorder(18, 15, 18, 15)));
        buttonPane.setPreferredSize(new Dimension(270, 0));

        final JPanel brandPane = new JPanel(new BorderLayout(0, 4));
        brandPane.setOpaque(false);
        final JLabel brandLabel = new JLabel("SedonaProject");
        brandLabel.setForeground(SEDONA_TEXT);
        brandLabel.setFont(brandLabel.getFont().deriveFont(Font.BOLD, 24.0f));
        final JLabel brandSubLabel = new JLabel("Lineage II DAT Studio");
        brandSubLabel.setForeground(SEDONA_MUTED);
        final JLabel brandAccentLabel = new JLabel("EMBER BUILD");
        brandAccentLabel.setForeground(SEDONA_ACCENT);
        brandAccentLabel.setFont(brandAccentLabel.getFont().deriveFont(Font.BOLD, 11.0f));
        brandPane.add(brandLabel, BorderLayout.NORTH);
        brandPane.add(brandSubLabel, BorderLayout.CENTER);
        brandPane.add(brandAccentLabel, BorderLayout.SOUTH);
        buttonPane.add(brandPane, BorderLayout.NORTH);

        final JPanel controlPane = new JPanel();
        controlPane.setOpaque(false);
        controlPane.setLayout(new BoxLayout(controlPane, BoxLayout.Y_AXIS));

        final JPanel buttonPane2 = createSectionPanel();
        final JLabel structureLabel = new JLabel(DAT_STRUCTURE_STR);
        styleLabel(structureLabel);
        buttonPane2.add(structureLabel);
        _jComboBoxChronicle = new JComboBox<>();
        final String[] chronicles = DescriptorParser.getInstance().getChronicleNames().toArray(new String[0]);
        _jComboBoxChronicle.setModel(new DefaultComboBoxModel<>(chronicles));
        _jComboBoxChronicle.setSelectedItem(Util.contains(chronicles, (Object) ConfigWindow.CURRENT_CHRONICLE) ? ConfigWindow.CURRENT_CHRONICLE : chronicles[chronicles.length - 1]);
        _jComboBoxChronicle.addActionListener(e -> saveComboBox(_jComboBoxChronicle, "CURRENT_CHRONICLE"));
        styleComboBox(_jComboBoxChronicle);
        buttonPane2.add(_jComboBoxChronicle);

        final JLabel encryptLabel = new JLabel("Encrypt:");
        styleLabel(encryptLabel);
        buttonPane2.add(encryptLabel);
        _jComboBoxEncrypt = new JComboBox<>();
        DefaultComboBoxModel<String> comboBoxModel = new DefaultComboBoxModel<>(CryptVersionParser.getInstance().getEncryptKey().keySet().toArray(new String[0]));
        comboBoxModel.insertElementAt(SOURCE_ENCRYPT_TYPE_STR, 0);
        comboBoxModel.setSelectedItem(SOURCE_ENCRYPT_TYPE_STR);
        _jComboBoxEncrypt.setModel(comboBoxModel);
        _jComboBoxEncrypt.setSelectedItem(ConfigWindow.CURRENT_ENCRYPT);
        _jComboBoxEncrypt.addActionListener(e -> saveComboBox(_jComboBoxEncrypt, "CURRENT_ENCRYPT"));
        styleComboBox(_jComboBoxEncrypt);
        buttonPane2.add(_jComboBoxEncrypt);

        controlPane.add(buttonPane2);
        controlPane.add(Box.createVerticalStrut(10));
        _actionPanels.add(buttonPane2);
        final JLabel inputFormatterLabel = new JLabel("Formatter:");
        styleLabel(inputFormatterLabel);
        buttonPane2.add(inputFormatterLabel);
        _jComboBoxFormatter = new JComboBox<>();
        comboBoxModel = new DefaultComboBoxModel<>(new String[]{"Enabled", "Disabled"});
        _jComboBoxFormatter.setModel(comboBoxModel);
        _jComboBoxFormatter.setSelectedItem(ConfigWindow.CURRENT_FORMATTER);
        _jComboBoxFormatter.addActionListener(e -> saveComboBox(_jComboBoxFormatter, "CURRENT_FORMATTER"));
        styleComboBox(_jComboBoxFormatter);
        buttonPane2.add(_jComboBoxFormatter);

        final JPanel buttonPane3 = createSectionPanel();
        final JButton open = new JButton();
        open.setText(OPEN_BTN_STR);
        stylePrimaryButton(open);
        open.addActionListener(this::openSelectFileWindow);
        buttonPane3.add(open);
        (_saveTxtButton = new JButton()).setText(SAVE_TXT_BTN_STR);
        styleButton(_saveTxtButton);
        _saveTxtButton.addActionListener(this::saveTxtActionPerformed);
        _saveTxtButton.setEnabled(false);
        buttonPane3.add(_saveTxtButton);
        (_saveDatButton = new JButton()).setText(SAVE_DAT_BTN_STR);
        styleButton(_saveDatButton);
        _saveDatButton.addActionListener(this::saveDatActionPerformed);
        _saveDatButton.setEnabled(false);
        buttonPane3.add(_saveDatButton);
        final JButton massTxtUnpack = new JButton();
        massTxtUnpack.setText(DECRYPT_ALL_BTN_STR);
        styleButton(massTxtUnpack);
        massTxtUnpack.addActionListener(this::massTxtUnpackActionPerformed);
        buttonPane3.add(massTxtUnpack);
        final JButton massTxtPack = new JButton();
        massTxtPack.setText(ENCRYPT_ALL_BTN_STR);
        styleButton(massTxtPack);
        massTxtPack.addActionListener(this::massTxtPackActionPerformed);
        buttonPane3.add(massTxtPack);
        final JButton massRecrypt = new JButton();
        massRecrypt.setText(PATCH_ALL_BTN_STR);
        styleButton(massRecrypt);
        massRecrypt.addActionListener(this::massRecryptActionPerformed);
        buttonPane3.add(massRecrypt);
        controlPane.add(buttonPane3);
        controlPane.add(Box.createVerticalStrut(10));
        _actionPanels.add(buttonPane3);

        final JPanel progressPane = createSectionPanel();
        final JLabel progressLabel = new JLabel("Task status");
        styleLabel(progressLabel);
        progressPane.add(progressLabel);
        (_progressBar = new JProgressBar(0, 100)).setPreferredSize(new Dimension(210, 24));
        _progressBar.setValue(0);
        _progressBar.setStringPainted(true);
        _progressBar.setForeground(SEDONA_ACCENT);
        _progressBar.setBackground(SEDONA_BASE);
        progressPane.add(_progressBar);

        (_abortTaskButton = new JButton()).setText(ABORT_BTN_STR);
        styleButton(_abortTaskButton);
        _abortTaskButton.addActionListener(this::abortActionPerformed);
        _abortTaskButton.setEnabled(false);
        progressPane.add(_abortTaskButton);
        controlPane.add(progressPane);
        controlPane.add(Box.createVerticalGlue());
        controlPane.add(createFooterPanel());
        buttonPane.add(controlPane, BorderLayout.CENTER);

        final JSplitPane jsp = new JSplitPane(JSplitPane.VERTICAL_SPLIT, false);
        jsp.setResizeWeight(0.7);
        jsp.setOneTouchExpandable(true);
        jsp.setBorder(BorderFactory.createEmptyBorder());
        jsp.setDividerSize(8);
        jsp.setBackground(SEDONA_BASE);
        final Font font = new Font(Font.MONOSPACED, Font.PLAIN, 13);
        (_textPaneMain = new JPopupTextArea()).setBackground(SEDONA_EDITOR);
        _textPaneMain.setForeground(SEDONA_EDITOR_TEXT);
        _textPaneMain.setSelectionColor(SEDONA_ACCENT_SOFT);
        _textPaneMain.setSelectedTextColor(SEDONA_TEXT);
        _textPaneMain.setCaretColor(SEDONA_ACCENT);
        _textPaneMain.setFont(font);
        ((AbstractDocument) _textPaneMain.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
                final String replacedText = text.replace("\r\n", "\n");
                super.replace(fb, offset, length, replacedText, attrs);
            }
        });

        (_lineNumberingTextArea = new LineNumberingTextArea(_textPaneMain)).setBackground(SEDONA_LINE);
        _lineNumberingTextArea.setForeground(SEDONA_MUTED);
        _lineNumberingTextArea.setFont(font.deriveFont(12.0f));
        _lineNumberingTextArea.setEditable(false);
        _textPaneMain.getDocument().addDocumentListener(_lineNumberingTextArea);

        final JScrollPane jScrollPane1 = new JScrollPane(22, 30);
        styleScrollPane(jScrollPane1);
        jScrollPane1.setAutoscrolls(true);
        jScrollPane1.setViewportView(_textPaneMain);
        jScrollPane1.setRowHeaderView(_lineNumberingTextArea);
        jsp.setTopComponent(jScrollPane1);
        (_textPaneLog = new JPopupTextArea()).setBackground(SEDONA_LOG);
        _textPaneLog.setForeground(SEDONA_LOG_TEXT);
        _textPaneLog.setCaretColor(SEDONA_LOG_TEXT);
        _textPaneLog.setSelectionColor(new Color(48, 74, 52));
        _textPaneLog.setSelectedTextColor(Color.WHITE);
        _textPaneLog.setEditable(false);

        final JScrollPane jScrollPane2 = new JScrollPane();
        styleScrollPane(jScrollPane2);
        jScrollPane2.setViewportView(_textPaneLog);
        jScrollPane2.setAutoscrolls(true);
        jsp.setBottomComponent(jScrollPane2);
        getContentPane().add(buttonPane, BorderLayout.WEST);
        getContentPane().add(jsp, BorderLayout.CENTER);

        setIconImage(new ImageIcon("." + File.separator + "images" + File.separator + "favicon-4.png").getImage());

        pack();
        if (_splashScreen != null) {
            _splashScreen.close();
        }
        setVisible(true);
        toFront();
    }

    public JPopupTextArea getTextPaneMain() {
        return _textPaneMain;
    }

    private static void applySedonaLookAndFeel() {
        UIManager.put("control", SEDONA_PANEL);
        UIManager.put("info", SEDONA_PANEL_ALT);
        UIManager.put("nimbusBase", SEDONA_ACCENT_DARK);
        UIManager.put("nimbusBlueGrey", SEDONA_PANEL_ALT);
        UIManager.put("nimbusFocus", SEDONA_ACCENT);
        UIManager.put("nimbusLightBackground", SEDONA_EDITOR);
        UIManager.put("nimbusOrange", SEDONA_ACCENT);
        UIManager.put("text", SEDONA_TEXT);
        UIManager.put("Button.background", SEDONA_PANEL_ALT);
        UIManager.put("Button.foreground", SEDONA_TEXT);
        UIManager.put("ComboBox.background", SEDONA_EDITOR);
        UIManager.put("ComboBox.foreground", SEDONA_EDITOR_TEXT);
        UIManager.put("ProgressBar.foreground", SEDONA_ACCENT);
        UIManager.put("ProgressBar.background", SEDONA_BASE);
        UIManager.put("ScrollBar.thumb", SEDONA_ACCENT_DARK);
    }

    private static JPanel createSectionPanel() {
        final JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(SEDONA_PANEL_ALT);
        panel.setBorder(SEDONA_SECTION_BORDER);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        return panel;
    }

    private static JPanel createFooterPanel() {
        final JPanel footer = new JPanel();
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setOpaque(false);
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);
        footer.setBorder(new EmptyBorder(14, 2, 0, 2));

        final JLabel divider = new JLabel("SEDONA PROJECTS");
        divider.setForeground(SEDONA_ACCENT);
        divider.setFont(divider.getFont().deriveFont(Font.BOLD, 11.0f));
        divider.setAlignmentX(Component.LEFT_ALIGNMENT);

        final JLabel author = new JLabel("Moyling @ Sedona Projects");
        author.setForeground(SEDONA_TEXT);
        author.setFont(author.getFont().deriveFont(Font.BOLD, 12.0f));
        author.setAlignmentX(Component.LEFT_ALIGNMENT);

        final JLabel build = new JLabel("Ember UI / org.sedona");
        build.setForeground(SEDONA_MUTED);
        build.setFont(build.getFont().deriveFont(11.0f));
        build.setAlignmentX(Component.LEFT_ALIGNMENT);

        footer.add(divider);
        footer.add(Box.createVerticalStrut(5));
        footer.add(author);
        footer.add(Box.createVerticalStrut(3));
        footer.add(build);
        return footer;
    }

    private static void styleLabel(JLabel label) {
        label.setForeground(SEDONA_TEXT);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 12.0f));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setBorder(new EmptyBorder(6, 0, 4, 0));
    }

    private static void styleComboBox(JComboBox<String> comboBox) {
        comboBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        comboBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        comboBox.setBackground(SEDONA_EDITOR);
        comboBox.setForeground(SEDONA_EDITOR_TEXT);
        comboBox.setBorder(new LineBorder(SEDONA_PANEL_EDGE, 1));
        comboBox.setFocusable(false);
    }

    private static void styleButton(JButton button) {
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setBackground(SEDONA_PANEL);
        button.setForeground(SEDONA_TEXT);
        button.setFocusPainted(false);
        button.setFont(button.getFont().deriveFont(Font.BOLD, 12.0f));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(new CompoundBorder(new LineBorder(SEDONA_PANEL_EDGE, 1), new EmptyBorder(8, 12, 8, 12)));
    }

    private static void stylePrimaryButton(JButton button) {
        styleButton(button);
        button.setBackground(SEDONA_ACCENT);
        button.setForeground(Color.WHITE);
    }

    private static void styleScrollPane(JScrollPane scrollPane) {
        scrollPane.setBorder(new LineBorder(new Color(56, 47, 35), 1));
        scrollPane.getViewport().setBackground(SEDONA_EDITOR);
        scrollPane.setBackground(SEDONA_BASE);
    }

    private static class GradientPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            final Graphics2D g2 = (Graphics2D) g.create();
            g2.setPaint(new GradientPaint(0, 0, new Color(39, 28, 22), 0, getHeight(), new Color(13, 17, 15)));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(new Color(92, 54, 31, 95));
            g2.fillRect(getWidth() - 5, 0, 5, getHeight());
            g2.dispose();
        }
    }

    public static void addLogConsole(String log, boolean isLog) {
        if (isLog) {
            LOGGER.info(log);
        }

        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> _textPaneLog.append(log + "\n"));
        } else {
            _textPaneLog.append(log + "\n");
        }
    }

    public void setEditorText(String text) {
        _lineNumberingTextArea.cleanUp();
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> _textPaneMain.setText(text));
        } else {
            _textPaneMain.setText(text);
        }
    }

    private void massTxtPackActionPerformed(ActionEvent evt) {
        if (_progressTask != null) {
            return;
        }

        final JFileChooser fileopen = new JFileChooser();
        fileopen.setFileSelectionMode(1);
        fileopen.setAcceptAllFileFilterUsed(false);
        fileopen.setCurrentDirectory(new File(ConfigWindow.FILE_OPEN_CURRENT_DIRECTORY_PACK));
        fileopen.setPreferredSize(new Dimension(600, 600));

        final int ret = fileopen.showDialog(null, SELECT_BTN_STR);
        if (ret == 0) {
            _currentFileWindow = fileopen.getSelectedFile();
            ConfigWindow.save("FILE_OPEN_CURRENT_DIRECTORY_PACK", _currentFileWindow.getPath());
            addLogConsole("---------------------------------------", true);
            addLogConsole("Selected folder: " + _currentFileWindow.getPath(), true);
            _progressTask = new MassTxtPacker(this, String.valueOf(_jComboBoxChronicle.getSelectedItem()), _currentFileWindow.getPath());
            _executorService.execute(_progressTask);
        }
    }

    private void massTxtUnpackActionPerformed(ActionEvent evt) {
        if (_progressTask != null) {
            return;
        }

        final JFileChooser fileopen = new JFileChooser();
        fileopen.setFileSelectionMode(1);
        fileopen.setAcceptAllFileFilterUsed(false);
        fileopen.setCurrentDirectory(new File(ConfigWindow.FILE_OPEN_CURRENT_DIRECTORY_UNPACK));
        fileopen.setPreferredSize(new Dimension(600, 600));

        final int ret = fileopen.showDialog(null, SELECT_BTN_STR);
        if (ret == 0) {
            _currentFileWindow = fileopen.getSelectedFile();
            ConfigWindow.save("FILE_OPEN_CURRENT_DIRECTORY_UNPACK", _currentFileWindow.getPath());
            addLogConsole("---------------------------------------", true);
            addLogConsole("selected folder: " + _currentFileWindow.getPath(), true);
            _progressTask = new MassTxtUnpacker(this, String.valueOf(_jComboBoxChronicle.getSelectedItem()), _currentFileWindow.getPath());
            _executorService.execute(_progressTask);
        }
    }

    private void massRecryptActionPerformed(ActionEvent evt) {
        if (_progressTask != null) {
            return;
        }

        final JFileChooser fileopen = new JFileChooser();
        fileopen.setFileSelectionMode(1);
        fileopen.setAcceptAllFileFilterUsed(false);
        fileopen.setCurrentDirectory(new File(ConfigWindow.FILE_OPEN_CURRENT_DIRECTORY));
        fileopen.setPreferredSize(new Dimension(600, 600));

        final int ret = fileopen.showDialog(null, SELECT_BTN_STR);
        if (ret == 0) {
            _currentFileWindow = fileopen.getSelectedFile();
            ConfigWindow.save("FILE_OPEN_CURRENT_DIRECTORY", _currentFileWindow.getPath());
            addLogConsole("---------------------------------------", true);
            addLogConsole("Selected folder: " + _currentFileWindow.getPath(), true);
            _progressTask = new MassRecryptor(this, _currentFileWindow.getPath());
            _executorService.execute(_progressTask);
        }
    }

    private void openSelectFileWindow(ActionEvent evt) {
        if (_progressTask != null) {
            return;
        }

        final JFileChooser fileopen = new JFileChooser();
        fileopen.setFileSelectionMode(0);
        fileopen.setMultiSelectionEnabled(false);
        fileopen.setAcceptAllFileFilterUsed(false);
        fileopen.setFileFilter(new FileNameExtensionFilter(".dat", "dat"));
        fileopen.setFileFilter(new FileNameExtensionFilter(".ini", "ini"));
        fileopen.setFileFilter(new FileNameExtensionFilter(".txt", "txt"));
        fileopen.setFileFilter(new FileNameExtensionFilter(".htm", "htm"));
        fileopen.setFileFilter(new FileNameExtensionFilter(".dat, .ini, .txt, .htm", "dat",
                "ini",
                "txt",
                "htm"));
        fileopen.setSelectedFile(new File(ConfigWindow.LAST_FILE_SELECTED));
        fileopen.setPreferredSize(new Dimension(600, 600));

        final int ret = fileopen.showDialog(null, FILE_SELECT_BTN_STR);
        if (ret == 0) {
            _currentFileWindow = fileopen.getSelectedFile();
            ConfigWindow.save("LAST_FILE_SELECTED", _currentFileWindow.getAbsolutePath());
            addLogConsole("---------------------------------------", true);
            addLogConsole("Open file: " + _currentFileWindow.getName(), true);
            _progressTask = new OpenDat(this, String.valueOf(_jComboBoxChronicle.getSelectedItem()), _currentFileWindow);
            _executorService.execute(_progressTask);
        }
    }

    private void saveTxtActionPerformed(ActionEvent evt) {
        if (_progressTask != null) {
            return;
        }

        final JFileChooser fileSave = new JFileChooser();
        fileSave.setCurrentDirectory(new File(ConfigWindow.FILE_SAVE_CURRENT_DIRECTORY));
        if (_currentFileWindow != null) {
            fileSave.setSelectedFile(new File(_currentFileWindow.getName().split("\\.")[0] + ".txt"));
            fileSave.setFileFilter(new FileNameExtensionFilter(".txt", "txt"));
            fileSave.setAcceptAllFileFilterUsed(false);
            fileSave.setPreferredSize(new Dimension(600, 600));
            final int ret = fileSave.showSaveDialog(null);
            if (ret == 0) {
                _progressTask = new SaveTxt(this, fileSave.getSelectedFile());
                _executorService.execute(_progressTask);
            }
        } else {
            addLogConsole("No open file!", true);
        }
    }

    private void saveDatActionPerformed(ActionEvent evt) {
        if (_progressTask != null) {
            return;
        }

        if (_currentFileWindow != null) {
            _progressTask = new SaveDat(this, _currentFileWindow, String.valueOf(_jComboBoxChronicle.getSelectedItem()));
            _executorService.execute(_progressTask);
        } else {
            addLogConsole("Error saving dat. No file name.", true);
        }
    }

    private void abortActionPerformed(ActionEvent evt) {
        if (_progressTask == null) {
            return;
        }

        _progressTask.abort();
        addLogConsole("---------------------------------------", true);
        addLogConsole("Progress aborted.", true);
    }

    public DatCrypter getEncryptor(File file) {
        DatCrypter crypter = null;
        final String encryptorName = ConfigWindow.CURRENT_ENCRYPT;
        if (encryptorName.equalsIgnoreCase(".") || encryptorName.equalsIgnoreCase(SOURCE_ENCRYPT_TYPE_STR) || encryptorName.trim().isEmpty()) {
            final DatCrypter lastDatDecryptor = OpenDat.getLastDatCrypter(file);
            if (lastDatDecryptor != null) {
                crypter = CryptVersionParser.getInstance().getEncryptKey(lastDatDecryptor.getName());
                if (crypter == null) {
                    addLogConsole("Not found " + lastDatDecryptor.getName() + " encryptor of the file: " + _currentFileWindow.getName(), true);
                }
            }
        } else {
            crypter = CryptVersionParser.getInstance().getEncryptKey(encryptorName);
            if (crypter == null) {
                addLogConsole("Not found " + encryptorName + " encryptor of the file: " + _currentFileWindow.getName(), true);
            }
        }
        return crypter;
    }

    private void saveComboBox(JComboBox<String> jComboBox, String param) {
        ConfigWindow.save(param, String.valueOf(jComboBox.getSelectedItem()));
    }

    public void onStartTask() {
        setCursor(Cursor.getPredefinedCursor(3));
        _progressBar.setValue(0);
        checkButtons();
    }

    public void onProgressTask(int val) {
        _progressBar.setValue(val);
    }

    public void onStopTask() {
        _progressTask = null;
        _progressBar.setValue(100);
        checkButtons();
        Toolkit.getDefaultToolkit().beep();
        setCursor(null);
    }

    public void onAbortTask() {
        if (_progressTask == null) {
            return;
        }

        _progressTask = null;
        setCursor(null);
        checkButtons();
    }

    private void checkButtons() {
        if (_progressTask != null) {
            _actionPanels.forEach(p ->
            {
                final Component[] array = p.getComponents();
                int i = 0;
                for (int length = array.length; i < length; ++i) {
                    final Component c = array[i];
                    c.setEnabled(false);
                }
            });

            _abortTaskButton.setEnabled(true);
        } else {
            _actionPanels.forEach(p ->
            {
                final Component[] array2 = p.getComponents();
                int j = 0;
                for (int length2 = array2.length; j < length2; ++j) {
                    final Component c2 = array2[j];
                    if (c2 == _saveTxtButton) {
                        c2.setEnabled(_currentFileWindow != null);
                    } else if (c2 == _saveDatButton) {
                        c2.setEnabled(_currentFileWindow != null);
                    } else {
                        c2.setEnabled(true);
                    }
                }
            });

            _abortTaskButton.setEnabled(false);
        }
    }

    private static class LineNumberingTextArea extends JTextArea implements DocumentListener {
        private final JTextArea textArea;
        private int lastLines;

        public LineNumberingTextArea(JTextArea area) {
            lastLines = 0;
            textArea = area;
        }

        public void cleanUp() {
            setText("");
            removeAll();
            lastLines = 0;
        }

        private void updateText() {
            final int length = textArea.getLineCount();
            if (length == lastLines) {
                return;
            }

            lastLines = length;
            final StringBuilder lineNumbersTextBuilder = new StringBuilder();
            lineNumbersTextBuilder.append("1").append(System.lineSeparator());
            for (int line = 2; line <= length; ++line) {
                lineNumbersTextBuilder.append(line).append(System.lineSeparator());
            }
            setText(lineNumbersTextBuilder.toString());
        }

        @Override
        public void insertUpdate(DocumentEvent documentEvent) {
            updateText();
        }

        @Override
        public void removeUpdate(DocumentEvent documentEvent) {
            updateText();
        }

        @Override
        public void changedUpdate(DocumentEvent documentEvent) {
            updateText();
        }
    }
}
