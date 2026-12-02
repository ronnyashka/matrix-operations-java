import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Locale;

public class MatrixApp extends JFrame {

    private final JTextField txtFileA = new JTextField(30);
    private final JTextField txtFileB = new JTextField(30);
    private final JTextArea output = new JTextArea();

    private Matrix matrixA;
    private Matrix matrixB;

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

        gbc.gridy = 0;
        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.WEST;
        top.add(new JLabel("Файл матрицы A:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        top.add(txtFileA, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        JButton btnBrowseA = new JButton("Обзор...");
        btnBrowseA.addActionListener(e -> chooseFile(txtFileA, true));
        top.add(btnBrowseA, gbc);

        gbc.gridy = 1;
        gbc.gridx = 0;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        top.add(new JLabel("Файл матрицы B:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        top.add(txtFileB, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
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

        buttons.add(btnAdd);
        buttons.add(btnSubtract);
        buttons.add(btnMultiply);
        buttons.add(btnDetA);
        buttons.add(btnDetB);
        buttons.add(btnClear);
        buttons.add(btnExit);

        add(buttons, BorderLayout.SOUTH);

        setSize(950, 650);
        setLocationRelativeTo(null);
    }

    private void chooseFile(JTextField target, boolean isA) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Выберите файл матрицы " + (isA ? "A" : "B"));
        chooser.setFileFilter(new FileNameExtensionFilter("Текстовые файлы матриц (*.txt)", "txt"));

        int result = chooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            target.setText(file.getAbsolutePath());

            try {
                Matrix matrix = MatrixIO.read(file);

                if (isA) {
                    matrixA = matrix;
                } else {
                    matrixB = matrix;
                }

                appendLine("Файл матрицы " + (isA ? "A" : "B") + " успешно загружен: " + file.getAbsolutePath());
                append(matrix.toDisplay(isA ? "Матрица A" : "Матрица B"));
            } catch (Exception ex) {
                showError(ex);
            }
        }
    }

    private Matrix loadMatrix(JTextField target, boolean isA) throws IOException {
        String path = target.getText().trim();

        if (path.isEmpty()) {
            throw new IllegalArgumentException("Не указан файл матрицы " + (isA ? "A" : "B") + ".");
        }

        File file = new File(path);

        if (!file.isFile()) {
            throw new FileNotFoundException("Файл матрицы " + (isA ? "A" : "B") + " не найден: " + path);
        }

        Matrix matrix = MatrixIO.read(file);

        if (isA) {
            matrixA = matrix;
        } else {
            matrixB = matrix;
        }

        return matrix;
    }

    private void doAdd() {
        try {
            Matrix a = loadMatrix(txtFileA, true);
            Matrix b = loadMatrix(txtFileB, false);
            Matrix c = a.add(b);

            appendLine("=== Операция: сложение ===");
            append(a.toDisplay("Матрица A"));
            appendLine("+");
            append(b.toDisplay("Матрица B"));
            appendLine("=");
            append(c.toDisplay("Результат C"));
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void doSubtract() {
        try {
            Matrix a = loadMatrix(txtFileA, true);
            Matrix b = loadMatrix(txtFileB, false);
            Matrix c = a.subtract(b);

            appendLine("=== Операция: вычитание ===");
            append(a.toDisplay("Матрица A"));
            appendLine("-");
            append(b.toDisplay("Матрица B"));
            appendLine("=");
            append(c.toDisplay("Результат C"));
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void doMultiply() {
        try {
            Matrix a = loadMatrix(txtFileA, true);
            Matrix b = loadMatrix(txtFileB, false);
            Matrix c = a.multiply(b);

            appendLine("=== Операция: умножение ===");
            append(a.toDisplay("Матрица A"));
            appendLine("×");
            append(b.toDisplay("Матрица B"));
            appendLine("=");
            append(c.toDisplay("Результат C"));
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void doDeterminant(boolean isA) {
        try {
            Matrix matrix = loadMatrix(isA ? txtFileA : txtFileB, isA);
            double determinant = matrix.determinant();

            appendLine("=== Операция: определитель матрицы " + (isA ? "A" : "B") + " ===");
            append(matrix.toDisplay(isA ? "Матрица A" : "Матрица B"));
            appendLine("det = " + formatScalar(determinant));
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void append(String text) {
        output.append(text);
        output.setCaretPosition(output.getDocument().getLength());
    }

    private void appendLine(String line) {
        append(line + System.lineSeparator());
    }

    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
    }

    private static String formatScalar(double value) {
        if (Math.abs(value) < 1e-10) {
            value = 0.0;
        }

        String s = String.format(Locale.US, "%.6f", value);

        if (s.contains(".")) {
            s = s.replaceAll("0+$", "");
            s = s.replaceAll("\\.$", "");
        }

        return s;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }

            new MatrixApp().setVisible(true);
        });
    }

    private static class Matrix {

        final int rows;
        final int cols;
        final double[][] data;

        Matrix(int rows, int cols, double[][] data) {
            this.rows = rows;
            this.cols = cols;
            this.data = data;
        }

        Matrix add(Matrix other) {
            if (rows != other.rows || cols != other.cols) {
                throw new IllegalArgumentException(
                        "Сложение возможно только для матриц одинакового размера. "
                                + "A: " + rows + "x" + cols
                                + ", B: " + other.rows + "x" + other.cols + "."
                );
            }

            double[][] result = new double[rows][cols];

            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    result[i][j] = data[i][j] + other.data[i][j];
                }
            }

            return new Matrix(rows, cols, result);
        }

        Matrix subtract(Matrix other) {
            if (rows != other.rows || cols != other.cols) {
                throw new IllegalArgumentException(
                        "Вычитание возможно только для матриц одинакового размера. "
                                + "A: " + rows + "x" + cols
                                + ", B: " + other.rows + "x" + other.cols + "."
                );
            }

            double[][] result = new double[rows][cols];

            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    result[i][j] = data[i][j] - other.data[i][j];
                }
            }

            return new Matrix(rows, cols, result);
        }

        Matrix multiply(Matrix other) {
            if (cols != other.rows) {
                throw new IllegalArgumentException(
                        "Умножение возможно, если число столбцов матрицы A равно числу строк матрицы B. "
                                + "A: " + rows + "x" + cols
                                + ", B: " + other.rows + "x" + other.cols + "."
                );
            }

            double[][] result = new double[rows][other.cols];

            for (int i = 0; i < rows; i++) {
                for (int k = 0; k < cols; k++) {
                    double left = data[i][k];

                    if (left != 0.0) {
                        for (int j = 0; j < other.cols; j++) {
                            result[i][j] += left * other.data[k][j];
                        }
                    }
                }
            }

            return new Matrix(rows, other.cols, result);
        }

        double determinant() {
            if (rows != cols) {
                throw new IllegalArgumentException(
                        "Определитель можно вычислить только для квадратной матрицы. "
                                + "Размер: " + rows + "x" + cols + "."
                );
            }

            int n = rows;
            double[][] m = new double[n][n];

            for (int i = 0; i < n; i++) {
                System.arraycopy(data[i], 0, m[i], 0, n);
            }

            double determinant = 1.0;

            for (int i = 0; i < n; i++) {
                int pivot = i;

                for (int r = i + 1; r < n; r++) {
                    if (Math.abs(m[r][i]) > Math.abs(m[pivot][i])) {
                        pivot = r;
                    }
                }

                if (Math.abs(m[pivot][i]) < 1e-12) {
                    return 0.0;
                }

                if (pivot != i) {
                    double[] temp = m[i];
                    m[i] = m[pivot];
                    m[pivot] = temp;
                    determinant = -determinant;
                }

                double pivotValue = m[i][i];
                determinant *= pivotValue;

                for (int r = i + 1; r < n; r++) {
                    if (Math.abs(m[r][i]) < 1e-15) {
                        m[r][i] = 0.0;
                        continue;
                    }

                    double factor = m[r][i] / pivotValue;
                    m[r][i] = 0.0;

                    for (int c = i + 1; c < n; c++) {
                        m[r][c] -= factor * m[i][c];
                    }
                }
            }

            return determinant;
        }

        String toDisplay(String title) {
            StringBuilder sb = new StringBuilder();

            sb.append(title)
                    .append(" (")
                    .append(rows)
                    .append("x")
                    .append(cols)
                    .append(")")
                    .append(System.lineSeparator());

            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    double value = Math.abs(data[i][j]) < 1e-9 ? 0.0 : data[i][j];
                    sb.append(String.format(Locale.US, "%10.3f", value));
                }
                sb.append(System.lineSeparator());
            }

            return sb.toString();
        }
    }

    private static class MatrixIO {

        static Matrix read(File file) throws IOException {
            byte[] bytes = Files.readAllBytes(file.toPath());
            String text = new String(bytes, StandardCharsets.UTF_8);

            if (!text.isEmpty() && text.charAt(0) == '\uFEFF') {
                text = text.substring(1);
            }

            text = text.replace(';', ' ');
            String trimmed = text.trim();

            if (trimmed.isEmpty()) {
                throw new IOException("Файл пуст.");
            }

            String[] tokens = trimmed.split("\\s+");

            if (tokens.length < 2) {
                throw new IOException("В файле должны быть указаны количество строк и количество столбцов.");
            }

            int rows;
            int cols;

            try {
                rows = Integer.parseInt(tokens[0]);
                cols = Integer.parseInt(tokens[1]);
            } catch (NumberFormatException ex) {
                throw new IOException(
                        "Размерность матрицы должна быть целыми числами: "
                                + tokens[0] + " " + tokens[1] + ".",
                        ex
                );
            }

            if (rows <= 0 || cols <= 0) {
                throw new IOException("Количество строк и столбцов должно быть положительным.");
            }

            long expectedTokens = 2L + (long) rows * cols;

            if (tokens.length < expectedTokens) {
                throw new IOException(
                        "Недостаточно данных: ожидалось " + ((long) rows * cols)
                                + " элементов, найдено " + (tokens.length - 2) + "."
                );
            }

            double[][] data = new double[rows][cols];
            int index = 2;

            try {
                for (int i = 0; i < rows; i++) {
                    for (int j = 0; j < cols; j++) {
                        data[i][j] = parseDouble(tokens[index++]);
                    }
                }
            } catch (NumberFormatException ex) {
                throw new IOException("Ошибка чтения числа: " + ex.getMessage(), ex);
            }

            return new Matrix(rows, cols, data);
        }

        private static double parseDouble(String token) {
            return Double.parseDouble(token.replace(',', '.'));
        }
    }
}