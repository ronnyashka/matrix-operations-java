import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;

/**
 * Главное окно приложения на базе Swing.
 * Предоставляет интерфейс для загрузки матриц и выполнения операций.
 *
 * @author Ефремова В.Е.
 * @version 2.0
 */
public class MatrixApp extends JFrame {
    private static final Logger logger = LogManager.getLogger(MatrixApp.class);
    private final JTextField txtFileA = new JTextField(30);
    private final JTextField txtFileB = new JTextField(30);
    private final JTextArea output = new JTextArea();

    public MatrixApp() {
        super("Программа для работы с двумя матрицами");
        initComponents();
    }

    private void initComponents() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));
        JPanel top = new JPanel(new GridBagLayout());
        top.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 3, 3, 3);

        gbc.gridy = 0; gbc.gridx = 0; gbc.anchor = GridBagConstraints.WEST;
        top.add(new JLabel("Файл матрицы A:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.fill = GridBagConstraints.HORIZONTAL;
        top.add(txtFileA, gbc);
        gbc.gridx = 2; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        JButton btnBrowseA = new JButton("Обзор...");
        btnBrowseA.addActionListener(e -> chooseFile(txtFileA, true));
        top.add(btnBrowseA, gbc);

        gbc.gridy = 1; gbc.gridx = 0;
        top.add(new JLabel("Файл матрицы B:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.fill = GridBagConstraints.HORIZONTAL;
        top.add(txtFileB, gbc);
        gbc.gridx = 2; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        JButton btnBrowseB = new JButton("Обзор...");
        btnBrowseB.addActionListener(e -> chooseFile(txtFileB, false));
        top.add(btnBrowseB, gbc);

        add(top, BorderLayout.NORTH);
        output.setEditable(false);
        output.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JScrollPane scroll = new JScrollPane(output);
        scroll.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        add(scroll, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        JButton btnAdd = new JButton("Сложение");
        JButton btnSubtract = new JButton("Вычитание");
        JButton btnMultiply = new JButton("Умножение");
        JButton btnDetA = new JButton("Определитель A");
        JButton btnDetB = new JButton("Определитель B");
        JButton btnClear = new JButton("Очистить");
        JButton btnExit = new JButton("Выход");

        btnAdd.addActionListener(e -> doAdd());
        btnSubtract.addActionListener(e -> doSubtract());
        btnMultiply.addActionListener(e -> doMultiply());
        btnDetA.addActionListener(e -> doDeterminant(true));
        btnDetB.addActionListener(e -> doDeterminant(false));
        btnClear.addActionListener(e -> output.setText(""));
        btnExit.addActionListener(e -> dispose());

        buttons.add(btnAdd); buttons.add(btnSubtract); buttons.add(btnMultiply);
        buttons.add(btnDetA); buttons.add(btnDetB); buttons.add(btnClear); buttons.add(btnExit);
        add(buttons, BorderLayout.SOUTH);
        setSize(950, 650);
        setLocationRelativeTo(null);
    }

    private void chooseFile(JTextField target, boolean isA) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Выберите файл матрицы " + (isA ? "A" : "B"));
        chooser.setFileFilter(new FileNameExtensionFilter("Текстовые файлы (*.txt)", "txt"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            target.setText(file.getAbsolutePath());
            try {
                Matrix matrix = MatrixIO.read(file);
                appendLine("Файл матрицы " + (isA ? "A" : "B") + " загружен: " + file.getAbsolutePath());
                append(matrix.toDisplay(isA ? "Матрица A" : "Матрица B"));
            } catch (Exception ex) {
                logger.error("Ошибка загрузки файла", ex);
                showError(ex);
            }
        }
    }

    private Matrix loadMatrix(JTextField target, boolean isA) throws IOException {
        String path = target.getText().trim();
        if (path.isEmpty()) throw new IllegalArgumentException("Не указан файл матрицы " + (isA ? "A" : "B") + ".");
        File file = new File(path);
        if (!file.isFile()) throw new FileNotFoundException("Файл матрицы " + (isA ? "A" : "B") + " не найден: " + path);
        return MatrixIO.read(file);
    }

    private void doAdd() {
        try {
            Matrix a = loadMatrix(txtFileA, true);
            Matrix b = loadMatrix(txtFileB, false);
            appendLine("=== Сложение ===\n" + a.toDisplay("A") + "+\n" + b.toDisplay("B") + "=\n" + a.add(b).toDisplay("Результат"));
        } catch (Exception ex) { logger.error("Ошибка сложения", ex); showError(ex); }
    }

    private void doSubtract() {
        try {
            Matrix a = loadMatrix(txtFileA, true);
            Matrix b = loadMatrix(txtFileB, false);
            appendLine("=== Вычитание ===\n" + a.toDisplay("A") + "-\n" + b.toDisplay("B") + "=\n" + a.subtract(b).toDisplay("Результат"));
        } catch (Exception ex) { logger.error("Ошибка вычитания", ex); showError(ex); }
    }

    private void doMultiply() {
        try {
            Matrix a = loadMatrix(txtFileA, true);
            Matrix b = loadMatrix(txtFileB, false);
            appendLine("=== Умножение ===\n" + a.toDisplay("A") + "×\n" + b.toDisplay("B") + "=\n" + a.multiply(b).toDisplay("Результат"));
        } catch (Exception ex) { logger.error("Ошибка умножения", ex); showError(ex); }
    }

    private void doDeterminant(boolean isA) {
        try {
            Matrix matrix = loadMatrix(isA ? txtFileA : txtFileB, isA);
            double det = matrix.determinant();
            appendLine("=== Определитель матрицы " + (isA ? "A" : "B") + " ===\n" + matrix.toDisplay(isA ? "A" : "B") + "det = " + MatrixIO.formatScalar(det));
        } catch (Exception ex) { logger.error("Ошибка вычисления определителя", ex); showError(ex); }
    }

    private void append(String text) { output.append(text); output.setCaretPosition(output.getDocument().getLength()); }
    private void appendLine(String line) { append(line + System.lineSeparator()); }
    private void showError(Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE); }

    public static void main(String[] args) {
        logger.info("Запуск приложения Swing");
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
            new MatrixApp().setVisible(true);
        });
    }
}