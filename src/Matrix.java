import java.util.Locale;

public class Matrix {

    public final int rows;
    public final int cols;
    public final double[][] data;

    public Matrix(int rows, int cols, double[][] data) {
        this.rows = rows;
        this.cols = cols;
        this.data = data;
    }

    public Matrix add(Matrix other) {
        if (rows != other.rows || cols != other.cols) {
            throw new IllegalArgumentException(
                    "Сложение возможно только для матриц одинакового размера. "
                            + "A: " + rows + "x" + cols
                            + ", B: " + other.rows + "x" + other.cols + ".");
        }
        double[][] result = new double[rows][cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                result[i][j] = data[i][j] + other.data[i][j];
            }
        }
        return new Matrix(rows, cols, result);
    }

    public Matrix subtract(Matrix other) {
        if (rows != other.rows || cols != other.cols) {
            throw new IllegalArgumentException(
                    "Вычитание возможно только для матриц одинакового размера. "
                            + "A: " + rows + "x" + cols
                            + ", B: " + other.rows + "x" + other.cols + ".");
        }
        double[][] result = new double[rows][cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                result[i][j] = data[i][j] - other.data[i][j];
            }
        }
        return new Matrix(rows, cols, result);
    }

    public Matrix multiply(Matrix other) {
        if (cols != other.rows) {
            throw new IllegalArgumentException(
                    "Умножение возможно, если число столбцов матрицы A равно числу строк матрицы B. "
                            + "A: " + rows + "x" + cols
                            + ", B: " + other.rows + "x" + other.cols + ".");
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

    public double determinant() {
        if (rows != cols) {
            throw new IllegalArgumentException(
                    "Определитель можно вычислить только для квадратной матрицы. "
                            + "Размер: " + rows + "x" + cols + ".");
        }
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
                if (factor == 0.0) {
                    continue;
                }
                m[r][i] = 0.0;
                for (int c = i + 1; c < n; c++) {
                    m[r][c] -= factor * m[i][c];
                }
            }
        }
        return (swaps % 2 == 0) ? product : -product;
    }

    public String toDisplay(String title) {
        StringBuilder sb = new StringBuilder();
        sb.append(title).append(" (").append(rows).append("x").append(cols)
                .append(")").append(System.lineSeparator());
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