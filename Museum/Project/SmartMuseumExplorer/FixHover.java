import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;

public class FixHover {
    public static void main(String[] args) throws Exception {
        Path start = Paths.get("frontend/src/main/java/com/museum/frontend/controller");
        try (Stream<Path> stream = Files.walk(start)) {
            stream.filter(Files::isRegularFile)
                  .filter(p -> p.toString().endsWith(".java"))
                  .forEach(FixHover::processFile);
        }
        System.out.println("Done!");
    }

    private static void processFile(Path path) {
        try {
            String c = new String(Files.readAllBytes(path), "UTF-8");

            // BG_CARD_HOVER() call that has been broken into BG_CARD()-hover or BG_CARD()()-hover
            // e.g: "-fx-border-color: " + BG_CARD() + "-hover;"  -> replace with BG_CARD_HOVER()
            // or hardcoded: "#1E293B-hover" -> BG_CARD_HOVER()
            c = c.replace("\" + BG_CARD() + \"-hover", "\" + BG_CARD_HOVER() + \"");
            c = c.replace("-card-bg-hover", "\" + com.museum.frontend.util.ThemeManager.bgCardHover() + \"");
            c = c.replace("#1E293B-hover", "\" + com.museum.frontend.util.ThemeManager.bgCardHover() + \"");

            Files.write(path, c.getBytes("UTF-8"));
            System.out.println("Fixed: " + path.getFileName());
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
}
