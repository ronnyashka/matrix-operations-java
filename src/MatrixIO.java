import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Locale;

/**
 * Утилитарный класс для чтения матриц из текстовых файлов и форматирования чисел.
 * Осуществляет строгую валидацию формата входных данных.
 *
 * @author Ефремова В.Е.
 * @version 2.0
 */
public class MatrixIO {
    private static final Logger logger = LogManager.getLogger(MatrixIO.class);
    private static final int MAX_SIZE = 1000;

    /**
     * Читает матрицу из текстового файла.
     * @param file файл в кодировке UTF-8
     * @return объект матрицы
     * @throws IOException если формат файла нарушен
     */
    public static Matrix read(File file) throws IOException {
        logger.info("Чтение файла: {}", file.getAbsolutePath());
        byte[] bytes = Files.readAllBytes(file.toPath());
        String text = new String(bytes, StandardCharsets.UTF_8);
        if (!text.isEmpty() && text.charAt(0) == '\uFEFF') text = text.substring(1);
        text = text.replace(';', ' ');
        String trimmed = text.trim();
        if (trimmed.isEmpty()) throw new IOException("Файл пуст.");

        String[] tokens = trimmed.split("\\s+");
        if (tokens.length < 2) throw new IOException("Не указана размерность матрицы.");

        int rows, cols;
        try {
            rows = Integer.parseInt(tokens[0]);
            cols = Integer.parseInt(tokens[1]);
        } catch (NumberFormatException ex) {
            throw new IOException("Размерность должна быть целыми числами.");
        }
        if (rows <= 0 || cols <= 0) throw new IOException("Размерность должна быть положительной.");
        if (rows > MAX_SIZE || cols > MAX_SIZE) throw new IOException("Превышен максимальный размер матрицы.");

        int expected = rows * cols;
        int found = tokens.length - 2;
        if (found != expected) throw new IOException("Количество элементов не соответствует размерности.");

        double[][] data = new double[rows][cols];
        int index = 2;
        try {
            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    data[i][j] = parseDouble(tokens[index++]);
                }
            }
        } catch (NumberFormatException ex) {
            throw new IOException("Ошибка чтения числа: " + ex.getMessage());
        }
        logger.info("Файл успешно прочитан. Размер матрицы: {}x{}", rows, cols);
        return new Matrix(rows, cols, data);
    }

    private static double parseDouble(String token) {
        double value = Double.parseDouble(token.replace(',', '.'));
        if (!Double.isFinite(value)) throw new NumberFormatException("Значение не является конечным числом.");
        return value;
    }

    /**
     * Форматирует число для вывода (убирает лишние нули).
     * @param value число
     * @return строковое представление
     */
    public static String formatScalar(double value) {
        if (Math.abs(value) < 1e-10) value = 0.0;
        String s = String.format(Locale.US, "%.6f", value);
        if (s.contains(".")) {
            s = s.replaceAll("0+$", "").replaceAll("\\.$", "");
        }
        return s.equals("-0") ? "0" : s;
    }
}