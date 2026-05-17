import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;

public class FixHover2 {
    public static void main(String[] args) throws Exception {
        Path start = Paths.get("frontend/src/main/java/com/museum/frontend/controller");
        try (Stream<Path> stream = Files.walk(start)) {
            stream.filter(Files::isRegularFile)
                  .filter(p -> p.toString().endsWith(".java"))
                  .forEach(FixHover2::processFile);
        }
        System.out.println("Done!");
    }

    private static void processFile(Path path) {
        try {
            String c = new String(Files.readAllBytes(path), "UTF-8");

            // Fix: "-fx-border-color: " + BG_CARD() + "-hover;" 
            // This happened because BG_CARD_HOVER was split by the regex into BG_CARD + "-hover"
            // Replace all occurrences of  BG_CARD() + "-hover  with  BG_CARD_HOVER()
            c = c.replace("BG_CARD() + \"-hover", "BG_CARD_HOVER() + \"");

            // Also fix any hardcoded colour + "-hover" patterns
            c = c.replaceAll("#[0-9A-Fa-f]{6}-hover", "\" + com.museum.frontend.util.ThemeManager.bgCardHover() + \"");

            Files.write(path, c.getBytes("UTF-8"));
            System.out.println("Fixed: " + path.getFileName());
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
}
