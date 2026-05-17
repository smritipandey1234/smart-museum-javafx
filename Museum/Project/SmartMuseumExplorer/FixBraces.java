import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FixBraces {
    public static void main(String[] args) throws Exception {
        Path start = Paths.get("frontend/src/main/java/com/museum/frontend/controller");
        try (Stream<Path> stream = Files.walk(start)) {
            stream.filter(Files::isRegularFile)
                  .filter(p -> p.toString().endsWith(".java"))
                  .forEach(FixBraces::processFile);
        }
        System.out.println("Done!");
    }

    private static void processFile(Path path) {
        try {
            String c = new String(Files.readAllBytes(path), "UTF-8");

            // Fix: "private static String X() { return Y.z(); } }" -> "private static String X() { return Y.z(); }"
            c = c.replaceAll(
                "(private static String \\w+\\(\\) \\{ return [^;]+; \\}) \\}",
                "$1"
            );

            Files.write(path, c.getBytes("UTF-8"));
            System.out.println("Fixed: " + path.getFileName());
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
}
