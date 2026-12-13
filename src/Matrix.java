import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.util.Locale;

/**
 * Класс матрицы вещественных чисел с базовыми алгебраическими операциями.
 * Поддерживает сложение, вычитание, умножение и вычисление определителя.
 *
 * @author Ефремова В.Е.
 * @version 2.0
 */
public class Matrix {
    private static final Logger logger = LogManager.getLogger(Matrix.class);

    public final int rows;
    public final int cols;
    public final double[][] data;

    /**
     * Конструктор матрицы.
     * @param rows количество строк
     * @param cols количество столбцов
     * @param data двумерный массив элементов
     */
    public Matrix(int rows, int cols, double[][] data) {
        this.rows = rows;
        this.cols = cols;
        this.data = data;
    }

    /**
     * Сложение с другой матрицей того же размера.
     * @param other второе слагаемое
     * @return матрица-сумма
     * @throws IllegalArgumentException если размеры не совпадают
     */
    public Matrix add(Matrix other) {
        if (rows != other.rows || cols != other.cols) {
            throw new IllegalArgumentException("Размеры матриц не совпадают для сложения.");
        }
        logger.info("Выполняется сложение матриц размера {}x{}", rows, cols);
        double[][] result = new double[rows][cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                result[i][j] = data[i][j] + other.data[i][j];
            }
        }
        return new Matrix(rows, cols, result);
    }

    /**
     * Вычитание другой матрицы того же размера.
     * @param other вычитаемое
     * @return матрица-разность
     * @throws IllegalArgumentException если размеры не совпадают
     */
    public Matrix subtract(Matrix other) {
        if (rows != other.rows || cols != other.cols) {
            throw new IllegalArgumentException("Размеры матриц не совпадают для вычитания.");
        }
        logger.info("Выполняется вычитание матриц размера {}x{}", rows, cols);
        double[][] result = new double[rows][cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                result[i][j] = data[i][j] - other.data[i][j];
            }
        }
        return new Matrix(rows, cols, result);
    }

    /**
     * Умножение на другую матрицу.
     * @param other второй множитель
     * @return матрица-произведение
     * @throws IllegalArgumentException если столбцы A не равны строкам B
     */
    public Matrix multiply(Matrix other) {
        if (cols != other.rows) {
            throw new IllegalArgumentException("Несовместимые размеры для умножения.");
        }
        logger.info("Выполняется умножение матриц {}x{} на {}x{}", rows, cols, other.rows, other.cols);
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

    /**
     * Вычисление определителя методом Гаусса с частичным выбором ведущего элемента.
     * @return значение определителя
     * @throws IllegalArgumentException если матрица не квадратная
     */
    public double determinant() {
        if (rows != cols) {
            throw new IllegalArgumentException("Определитель вычисляется только для квадратной матрицы.");
        }
        logger.info("Начало вычисления определителя для матрицы {}x{}", rows, cols);
        int n = rows;
        double[][] m = new double[n][n];
        double norm = 0.0;
        for (int i = 0; i < n; i++) {
            System.arraycopy(data[i], 0, m[i], 0, n);
            for (int j = 0; j < n; j++) {
                norm = Math.max(norm, Math.abs(data[i][j]));
            }
        }
        double eps = 1e-12 * Math.max(1.0, norm);
        int swaps = 0;
        double product = 1.0;
        for (int i = 0; i < n; i++) {
            int pivot = i;
            for (int r = i + 1; r < n; r++) {
                if (Math.abs(m[r][i]) > Math.abs(m[pivot][i])) {
                    pivot = r;
                }
            }
            if (Math.abs(m[pivot][i]) < eps) {
                logger.info("Определитель равен нулю (матрица вырождена)");
                return 0.0;
            }
            if (pivot != i) {
                double[] temp = m[i];
                m[i] = m[pivot];
                m[pivot] = temp;
                swaps++;
            }
            double pivotValue = m[i][i];
            product *= pivotValue;
            for (int r = i + 1; r < n; r++) {
                double factor = m[r][i] / pivotValue;
                if (factor == 0.0) continue;
                m[r][i] = 0.0;
                for (int c = i + 1; c < n; c++) {
                    m[r][c] -= factor * m[i][c];
                }
            }
        }
        double result = (swaps % 2 == 0) ? product : -product;
        logger.info("Определитель вычислен: {}", result);
        return result;
    }

    /**
     * Формирование текстового представления матрицы.
     * @param title заголовок
     * @return многострочная строка
     */
    public String toDisplay(String title) {
        StringBuilder sb = new StringBuilder();
        sb.append(title).append(" (").append(rows).append("x").append(cols).append(")").append(System.lineSeparator());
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