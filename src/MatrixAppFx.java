import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileNotFoundException;

public class MatrixAppFx extends Application {

    private final TextField txtFileA = new TextField();
    private final TextField txtFileB = new TextField();
    private final TextArea output = new TextArea();

    @FunctionalInterface
    private interface Action {
        void run() throws Exception;
    }

    @Override
    public void start(Stage stage) {
        GridPane top = new GridPane();
        top.setPadding(new Insets(8));
        top.setHgap(6);
        top.setVgap(6);
        top.add(new Label("Файл матрицы A:"), 0, 0);
        top.add(txtFileA, 1, 0);
        top.add(makeButton("Обзор...", () -> choose(stage, true)), 2, 0);
        top.add(new Label("Файл матрицы B:"), 0, 1);
        top.add(txtFileB, 1, 1);
        top.add(makeButton("Обзор...", () -> choose(stage, false)), 2, 1);

        output.setEditable(false);
        output.setStyle("-fx-font-family: monospace;");

        FlowPane buttons = new FlowPane(8, 8);
        buttons.setPadding(new Insets(8));
        buttons.getChildren().addAll(
                makeButton("Сложение", () -> show(addOrSubtract(true))),
                makeButton("Вычитание", () -> show(addOrSubtract(false))),
                makeButton("Умножение", () -> show(multiply())),
                makeButton("Определитель A", () -> show(determinant(true))),
                makeButton("Определитель B", () -> show(determinant(false))),
                makeButton("Очистить", () -> output.clear()),
                makeButton("Выход", () -> stage.close())
        );

        BorderPane root = new BorderPane();
        root.setTop(top);
        root.setCenter(output);
        root.setBottom(buttons);
        stage.setTitle("Программа для работы с двумя матрицами (JavaFX)");
        stage.setScene(new Scene(root, 900, 600));
        stage.show();
    }

    private Button makeButton(String text, Action action) {
        Button button = new Button(text);
        button.setOnAction(event -> {
            try {
                action.run();
            } catch (Exception ex) {
                showError(ex);
            }
        });
        return button;
    }

    private void choose(Stage stage, boolean isA) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Выберите файл матрицы " + (isA ? "A" : "B"));
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Текстовые файлы матриц (*.txt)", "*.txt"));
        File file = chooser.showOpenDialog(stage);
        if (file != null) {
            (isA ? txtFileA : txtFileB).setText(file.getAbsolutePath());
            try {
                show(MatrixIO.read(file).toDisplay(isA ? "Матрица A" : "Матрица B"));
            } catch (Exception ex) {
                showError(ex);
            }
        }
    }

    private Matrix load(boolean isA) throws Exception {
        String path = (isA ? txtFileA : txtFileB).getText().trim();
        if (path.isEmpty()) {
            throw new IllegalArgumentException(
                    "Не указан файл матрицы " + (isA ? "A" : "B") + ".");
        }
        File file = new File(path);
        if (!file.isFile()) {
            throw new FileNotFoundException(
                    "Файл матрицы " + (isA ? "A" : "B") + " не найден: " + path);
        }
        return MatrixIO.read(file);
    }

    private String addOrSubtract(boolean add) throws Exception {
        Matrix a = load(true);
        Matrix b = load(false);
        Matrix c = add ? a.add(b) : a.subtract(b);
        return a.toDisplay("Матрица A") + b.toDisplay("Матрица B")
                + c.toDisplay(add ? "Сумма" : "Разность");
    }

    private String multiply() throws Exception {
        Matrix a = load(true);
        Matrix b = load(false);
        return a.toDisplay("Матрица A") + b.toDisplay("Матрица B")
                + a.multiply(b).toDisplay("Произведение");
    }

    private String determinant(boolean isA) throws Exception {
        Matrix m = load(isA);
        return m.toDisplay(isA ? "Матрица A" : "Матрица B")
                + "det = " + MatrixIO.formatScalar(m.determinant());
    }

    private void show(String text) {
        output.appendText(text + System.lineSeparator());
    }

    private void showError(Exception ex) {
        Alert alert = new Alert(Alert.AlertType.ERROR, ex.getMessage());
        alert.setHeaderText("Ошибка");
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}