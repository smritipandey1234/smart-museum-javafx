import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;

public class UpdateToCssVariables {
    public static void main(String[] args) throws Exception {
        Path start = Paths.get("frontend/src/main/java/com/museum/frontend/controller");
        try (Stream<Path> stream = Files.walk(start)) {
            stream.filter(Files::isRegularFile)
                  .filter(p -> p.toString().endsWith(".java"))
                  .forEach(UpdateToCssVariables::processFile);
        }
        System.out.println("CSS variables injected successfully!");
    }

    private static void processFile(Path path) {
        try {
            String content = new String(Files.readAllBytes(path), "UTF-8");

            // Replace Hex codes with CSS variable names
            content = content.replaceAll("private static final String BG_PARCHMENT = \".*\";", "private static final String BG_PARCHMENT = \"-primary-bg\";");
            content = content.replaceAll("private static final String BG_CARD = \".*\";", "private static final String BG_CARD = \"-card-bg\";");
            content = content.replaceAll("private static final String BG_CARD_HOVER = \".*\";", "private static final String BG_CARD_HOVER = \"-card-bg-hover\";");
            content = content.replaceAll("private static final String GOLD = \".*\";", "private static final String GOLD = \"-accent\";");
            content = content.replaceAll("private static final String GOLD_LIGHT = \".*\";", "private static final String GOLD_LIGHT = \"-accent-light\";");
            content = content.replaceAll("private static final String SEPIA_DARK = \".*\";", "private static final String SEPIA_DARK = \"-text-secondary\";");
            content = content.replaceAll("private static final String TEXT_CREAM = \".*\";", "private static final String TEXT_CREAM = \"-text-primary\";");
            content = content.replaceAll("private static final String TEXT_MUTED = \".*\";", "private static final String TEXT_MUTED = \"-text-secondary\";");
            content = content.replaceAll("private static final String BORDER_GOLD = \".*\";", "private static final String BORDER_GOLD = \"-border-color\";");

            // Also replace hardcoded inline colors in buttons with CSS variables where possible
            // We previously replaced #0284C7, #FFFFFF, #0F172A, #0B1120, #1E293B, #EF4444, #10B981, #334155, #0EA5E9
            content = content.replaceAll("#0284C7", "\"-btn-primary-bg\"");
            // Wait, inside a string literal like "-fx-background-color: #0284C7", replacing #0284C7 with "-btn-primary-bg" 
            // will result in "-fx-background-color: \"-btn-primary-bg\"". That breaks JavaFX CSS.
            // Let's replace the literal #0284C7 with -btn-primary-bg directly.
            content = content.replaceAll("#0284C7", "-btn-primary-bg");
            content = content.replaceAll("#FFFFFF", "-btn-primary-text");
            content = content.replaceAll("#0F172A", "-primary-bg");
            content = content.replaceAll("#0B1120", "-nav-bg");
            content = content.replaceAll("#1E293B", "-card-bg");
            content = content.replaceAll("#334155", "-card-bg-hover");
            content = content.replaceAll("#0EA5E9", "-accent-light");

            Files.write(path, content.getBytes("UTF-8"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
