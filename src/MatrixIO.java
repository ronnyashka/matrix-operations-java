import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Locale;

public class MatrixIO {

    private static final int MAX_SIZE = 1000;

    public static Matrix read(File file) throws IOException {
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
            throw new IOException("Размерность матрицы должна быть целыми числами: "
                    + tokens[0] + " " + tokens[1] + ".");
        }
        if (rows <= 0 || cols <= 0) {
            throw new IOException("Количество строк и столбцов должно быть положительным.");
        }
        if (rows > MAX_SIZE || cols > MAX_SIZE) {
            throw new IOException("Размерность матрицы не должна превышать " + MAX_SIZE + ".");
        }
        int expected = rows * cols;
        int found = tokens.length - 2;
        if (found < expected) {
            throw new IOException("Недостаточно данных: ожидалось " + expected
                    + " элементов, найдено " + found + ".");
        }
        if (found > expected) {
            throw new IOException("Лишние данные в файле: ожидалось " + expected
                    + " элементов, найдено " + found + ".");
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
            throw new IOException(ex.getMessage());
        }
        return new Matrix(rows, cols, data);
    }

    private static double parseDouble(String token) {
        double value;
        try {
            value = Double.parseDouble(token.replace(',', '.'));
        } catch (NumberFormatException ex) {
            throw new NumberFormatException("Ошибка чтения числа: " + token);
        }
        if (!Double.isFinite(value)) {
            throw new NumberFormatException("Значение не является конечным числом: " + token);
        }
        return value;
    }

    public static String formatScalar(double value) {
        if (Math.abs(value) < 1e-10) {
            value = 0.0;
        }
        String s = String.format(Locale.US, "%.6f", value);
        if (s.contains(".")) {
            s = s.replaceAll("0+$", "");
            s = s.replaceAll("\\.$", "");
        }
        if (s.equals("-0")) {
            s = "0";
        }
        return s;
    }
}