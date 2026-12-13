import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Точка входа для запуска JavaFX-версии приложения.
 * Обходит ограничения модульной системы Java при запуске через classpath.
 *
 * @author Ефремова В.Е.
 * @version 2.0
 */
public class FxLauncher {
    private static final Logger logger = LogManager.getLogger(FxLauncher.class);

    /**
     * Главный метод запуска JavaFX приложения.
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        logger.info("Запуск лаунчера JavaFX");
        javafx.application.Application.launch(MatrixAppFx.class, args);
    }
}