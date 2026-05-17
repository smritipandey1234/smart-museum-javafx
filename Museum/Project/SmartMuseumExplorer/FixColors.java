import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;

public class FixColors {
    public static void main(String[] args) throws Exception {
        Path start = Paths.get("frontend/src/main/java/com/museum/frontend/controller");
        try (Stream<Path> stream = Files.walk(start)) {
            stream.filter(Files::isRegularFile)
                  .filter(p -> p.toString().endsWith(".java"))
                  .forEach(FixColors::processFile);
        }
        System.out.println("Color constants fixed in all controllers!");
    }

    private static void processFile(Path path) {
        try {
            String content = new String(Files.readAllBytes(path), "UTF-8");

            // Replace the broken CSS variable string assignments with ThemeManager calls
            content = content.replace(
                "private static final String BG_PARCHMENT = \"-primary-bg\";",
                "private static String BG_PARCHMENT() { return com.museum.frontend.util.ThemeManager.bgPrimary(); }"
            );

            // Actually, that approach would break all the usages as fields vs methods.
            // Better approach: replace the string literals with actual hex defaults (dark theme).
            // The ThemeManager CSS will handle dynamic switching for themed nodes.
            content = content.replace("private static final String BG_PARCHMENT = \"-primary-bg\";",
                                      "private static final String BG_PARCHMENT = com.museum.frontend.util.ThemeManager.bgPrimary();");
            content = content.replace("private static final String BG_CARD = \"-card-bg\";",
                                      "private static final String BG_CARD = com.museum.frontend.util.ThemeManager.bgCard();");
            content = content.replace("private static final String BG_CARD_HOVER = \"-card-bg-hover\";",
                                      "private static final String BG_CARD_HOVER = com.museum.frontend.util.ThemeManager.bgCardHover();");
            content = content.replace("private static final String GOLD = \"-accent\";",
                                      "private static final String GOLD = com.museum.frontend.util.ThemeManager.accent();");
            content = content.replace("private static final String GOLD_LIGHT = \"-accent-light\";",
                                      "private static final String GOLD_LIGHT = com.museum.frontend.util.ThemeManager.accentLight();");
            content = content.replace("private static final String SEPIA_DARK = \"-text-secondary\";",
                                      "private static final String SEPIA_DARK = com.museum.frontend.util.ThemeManager.textMuted();");
            content = content.replace("private static final String TEXT_CREAM = \"-text-primary\";",
                                      "private static final String TEXT_CREAM = com.museum.frontend.util.ThemeManager.textPrimary();");
            content = content.replace("private static final String TEXT_MUTED = \"-text-secondary\";",
                                      "private static final String TEXT_MUTED = com.museum.frontend.util.ThemeManager.textMuted();");
            content = content.replace("private static final String BORDER_GOLD = \"-border-color\";",
                                      "private static final String BORDER_GOLD = com.museum.frontend.util.ThemeManager.borderColor();");

            // Fix remaining inline CSS variable references that are clearly wrong
            content = content.replace("\"-primary-bg\"", "com.museum.frontend.util.ThemeManager.bgPrimary()");
            content = content.replace("\"-card-bg\"", "com.museum.frontend.util.ThemeManager.bgCard()");
            content = content.replace("\"-card-bg-hover\"", "com.museum.frontend.util.ThemeManager.bgCardHover()");
            content = content.replace("\"-nav-bg\"", "com.museum.frontend.util.ThemeManager.bgNav()");
            content = content.replace("\"-accent\"", "com.museum.frontend.util.ThemeManager.accent()");
            content = content.replace("\"-accent-light\"", "com.museum.frontend.util.ThemeManager.accentLight()");
            content = content.replace("\"-text-primary\"", "com.museum.frontend.util.ThemeManager.textPrimary()");
            content = content.replace("\"-text-secondary\"", "com.museum.frontend.util.ThemeManager.textMuted()");
            content = content.replace("\"-border-color\"", "com.museum.frontend.util.ThemeManager.borderColor()");
            content = content.replace("\"-btn-primary-bg\"", "com.museum.frontend.util.ThemeManager.btnBg()");
            content = content.replace("\"-btn-primary-text\"", "com.museum.frontend.util.ThemeManager.btnText()");
            content = content.replace("-btn-primary-bg", "\" + com.museum.frontend.util.ThemeManager.btnBg() + \"");
            content = content.replace("-btn-primary-text", "\" + com.museum.frontend.util.ThemeManager.btnText() + \"");
            content = content.replace("-accent-light", "\" + com.museum.frontend.util.ThemeManager.accentLight() + \"");
            content = content.replace("-card-bg", "\" + com.museum.frontend.util.ThemeManager.bgCard() + \"");
            content = content.replace("-nav-bg", "\" + com.museum.frontend.util.ThemeManager.bgNav() + \"");
            content = content.replace("-primary-bg", "\" + com.museum.frontend.util.ThemeManager.bgPrimary() + \"");

            Files.write(path, content.getBytes("UTF-8"));
        } catch (Exception e) {
            System.err.println("Error in " + path + ": " + e.getMessage());
        }
    }
}
