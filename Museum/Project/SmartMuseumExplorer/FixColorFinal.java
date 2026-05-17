import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;
import java.util.regex.Pattern;

public class FixColorFinal {
    private static final String TM = "com.museum.frontend.util.ThemeManager";

    public static void main(String[] args) throws Exception {
        Path start = Paths.get("frontend/src/main/java/com/museum/frontend/controller");
        try (Stream<Path> stream = Files.walk(start)) {
            stream.filter(Files::isRegularFile)
                  .filter(p -> p.toString().endsWith(".java"))
                  .forEach(FixColorFinal::processFile);
        }
        System.out.println("Done!");
    }

    private static void processFile(Path path) {
        try {
            String c = new String(Files.readAllBytes(path), "UTF-8");

            // Step 1: Normalize all variants of color constants to simple method calls.
            // Pattern: "private static [final] String NAME = anything;"
            // Replace with a simple private static method that delegates to ThemeManager.

            c = c.replaceAll(
                "private static (?:final )?String BG_PARCHMENT[^;]*;",
                "private static String BG_PARCHMENT() { return " + TM + ".bgPrimary(); }"
            );
            c = c.replaceAll(
                "private static (?:final )?String BG_CARD = [^;]*;",
                "private static String BG_CARD() { return " + TM + ".bgCard(); }"
            );
            c = c.replaceAll(
                "private static (?:final )?String BG_CARD_HOVER[^;]*;",
                "private static String BG_CARD_HOVER() { return " + TM + ".bgCardHover(); }"
            );
            c = c.replaceAll(
                "private static (?:final )?String GOLD_LIGHT[^;]*;",
                "private static String GOLD_LIGHT() { return " + TM + ".accentLight(); }"
            );
            c = c.replaceAll(
                "private static (?:final )?String GOLD = [^;]*;",
                "private static String GOLD() { return " + TM + ".accent(); }"
            );
            c = c.replaceAll(
                "private static (?:final )?String SEPIA_DARK[^;]*;",
                "private static String SEPIA_DARK() { return " + TM + ".textMuted(); }"
            );
            c = c.replaceAll(
                "private static (?:final )?String TEXT_CREAM[^;]*;",
                "private static String TEXT_CREAM() { return " + TM + ".textPrimary(); }"
            );
            c = c.replaceAll(
                "private static (?:final )?String TEXT_MUTED[^;]*;",
                "private static String TEXT_MUTED() { return " + TM + ".textMuted(); }"
            );
            c = c.replaceAll(
                "private static (?:final )?String BORDER_GOLD[^;]*;",
                "private static String BORDER_GOLD() { return " + TM + ".borderColor(); }"
            );

            // Step 2: Replace field usages with method calls (word-boundary to avoid partial matches)
            // These are used in expressions like: + GOLD + or + TEXT_MUTED + etc.
            // We replace "GOLD" with "GOLD()" etc., but only when they're NOT already followed by (
            c = c.replaceAll("\\bBG_PARCHMENT\\b(?!\\s*\\()", "BG_PARCHMENT()");
            c = c.replaceAll("\\bBG_CARD_HOVER\\b(?!\\s*\\()", "BG_CARD_HOVER()");
            c = c.replaceAll("\\bBG_CARD\\b(?!\\s*\\()", "BG_CARD()");
            c = c.replaceAll("\\bGOLD_LIGHT\\b(?!\\s*\\()", "GOLD_LIGHT()");
            // GOLD must come after GOLD_LIGHT
            c = c.replaceAll("\\bGOLD\\b(?!_LIGHT)(?!\\s*\\()", "GOLD()");
            c = c.replaceAll("\\bSEPIA_DARK\\b(?!\\s*\\()", "SEPIA_DARK()");
            c = c.replaceAll("\\bTEXT_CREAM\\b(?!\\s*\\()", "TEXT_CREAM()");
            c = c.replaceAll("\\bTEXT_MUTED\\b(?!\\s*\\()", "TEXT_MUTED()");
            c = c.replaceAll("\\bBORDER_GOLD\\b(?!\\s*\\()", "BORDER_GOLD()");

            Files.write(path, c.getBytes("UTF-8"));
            System.out.println("Fixed: " + path.getFileName());
        } catch (Exception e) {
            System.err.println("Error in " + path + ": " + e.getMessage());
        }
    }
}
