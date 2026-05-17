import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;

public class FixSyntax2 {
    public static void main(String[] args) throws Exception {
        Path start = Paths.get("frontend/src/main/java/com/museum/frontend/controller");
        try (Stream<Path> stream = Files.walk(start)) {
            stream.filter(Files::isRegularFile)
                  .filter(p -> p.toString().endsWith(".java"))
                  .forEach(FixSyntax2::processFile);
        }
        System.out.println("Syntax errors fixed!");
    }

    private static void processFile(Path path) {
        try {
            String content = new String(Files.readAllBytes(path), "UTF-8");

            // Fix missing quotes around CSS variables inside ternary operators
            content = content.replaceAll("\\? -btn-primary-bg :", "? \"-btn-primary-bg\" :");
            content = content.replaceAll("\\? -btn-primary-text :", "? \"-btn-primary-text\" :");

            Files.write(path, content.getBytes("UTF-8"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
