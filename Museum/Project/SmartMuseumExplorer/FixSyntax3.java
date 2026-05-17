import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;

public class FixSyntax3 {
    public static void main(String[] args) throws Exception {
        Path start = Paths.get("frontend/src/main/java/com/museum/frontend/controller");
        try (Stream<Path> stream = Files.walk(start)) {
            stream.filter(Files::isRegularFile)
                  .filter(p -> p.toString().endsWith(".java"))
                  .forEach(FixSyntax3::processFile);
        }
        System.out.println("Syntax errors fixed!");
    }

    private static void processFile(Path path) {
        try {
            String content = new String(Files.readAllBytes(path), "UTF-8");

            content = content.replaceAll("= -primary-bg;", "= \"-primary-bg\";");
            content = content.replaceAll("= -card-bg;", "= \"-card-bg\";");
            content = content.replaceAll("= -card-bg-hover;", "= \"-card-bg-hover\";");
            content = content.replaceAll("= -accent-light;", "= \"-accent-light\";");
            content = content.replaceAll("= -nav-bg;", "= \"-nav-bg\";");

            Files.write(path, content.getBytes("UTF-8"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
