import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;

public class ApplyThemeGlobal {
    public static void main(String[] args) throws Exception {
        Path start = Paths.get("frontend/src/main/java/com/museum/frontend/controller");
        try (Stream<Path> stream = Files.walk(start)) {
            stream.filter(Files::isRegularFile)
                  .filter(p -> p.toString().endsWith(".java"))
                  .forEach(ApplyThemeGlobal::processFile);
        }
        System.out.println("Theme application injected!");
    }

    private static void processFile(Path path) {
        try {
            String content = new String(Files.readAllBytes(path), "UTF-8");

            if (!content.contains("ThemeManager.applyTheme(scene);")) {
                content = content.replace("MainApp.primaryStage.setScene(scene);",
                                          "MainApp.primaryStage.setScene(scene);\n        com.museum.frontend.util.ThemeManager.applyTheme(scene);");
            }

            Files.write(path, content.getBytes("UTF-8"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
