import javax.tools.*;
import java.io.*;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;
import java.util.jar.*;

/**
 * Bootstrap builder — run with: java Build.java
 * Compiles the project and creates an executable JAR using only the JRE.
 */
public class Build {

    static final String SRC_DIR    = "src/main/java";
    static final String RES_DIR    = "src/main/resources";
    static final String OUT_CLASSES= "out/classes";
    static final String OUT_JAR    = "out/jar/resume-generator.jar";
    static final String MAIN_CLASS = "com.resumegen.Main";

    public static void main(String[] args) throws Exception {
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║     Resume Generator Build Tool          ║");
        System.out.println("╚══════════════════════════════════════════╝");

        // 1. Collect source files
        List<File> sources = new ArrayList<>();
        Files.walkFileTree(Paths.get(SRC_DIR), new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                if (file.toString().endsWith(".java")) sources.add(file.toFile());
                return FileVisitResult.CONTINUE;
            }
        });
        System.out.println("→ Found " + sources.size() + " source files");

        // 2. Prepare output dir
        Files.createDirectories(Paths.get(OUT_CLASSES));
        Files.createDirectories(Paths.get("out/jar"));

        // 3. Compile
        System.out.println("→ Compiling...");
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) throw new RuntimeException("No Java compiler available!");

        DiagnosticCollector<JavaFileObject> diags = new DiagnosticCollector<>();
        try (StandardJavaFileManager fm = compiler.getStandardFileManager(diags, null, null)) {
            Iterable<? extends JavaFileObject> units = fm.getJavaFileObjectsFromFiles(sources);
            List<String> opts = Arrays.asList("-d", OUT_CLASSES, "-source", "11", "-target", "11");
            JavaCompiler.CompilationTask task = compiler.getTask(null, fm, diags, opts, null, units);
            boolean success = task.call();

            if (!success) {
                System.err.println("✗ Compilation failed:");
                for (Diagnostic<? extends JavaFileObject> d : diags.getDiagnostics()) {
                    if (d.getKind() == Diagnostic.Kind.ERROR)
                        System.err.println("  " + d.getSource().getName() + ":" + d.getLineNumber() + " " + d.getMessage(null));
                }
                System.exit(1);
            }
        }
        System.out.println("  ✓ Compilation successful");

        // 4. Copy resources
        System.out.println("→ Copying resources...");
        Path resPath = Paths.get(RES_DIR);
        if (Files.exists(resPath)) {
            Files.walkFileTree(resPath, new SimpleFileVisitor<>() {
                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                    Path rel = resPath.relativize(file);
                    Path dest = Paths.get(OUT_CLASSES).resolve(rel);
                    Files.createDirectories(dest.getParent());
                    Files.copy(file, dest, StandardCopyOption.REPLACE_EXISTING);
                    return FileVisitResult.CONTINUE;
                }
            });
        }
        System.out.println("  ✓ Resources copied");

        // 5. Package JAR
        System.out.println("→ Packaging JAR...");
        Manifest manifest = new Manifest();
        manifest.getMainAttributes().put(Attributes.Name.MANIFEST_VERSION, "1.0");
        manifest.getMainAttributes().put(Attributes.Name.MAIN_CLASS, MAIN_CLASS);

        try (JarOutputStream jos = new JarOutputStream(new FileOutputStream(OUT_JAR), manifest)) {
            Path classesPath = Paths.get(OUT_CLASSES);
            Files.walkFileTree(classesPath, new SimpleFileVisitor<>() {
                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                    String entryName = classesPath.relativize(file).toString().replace(File.separatorChar, '/');
                    jos.putNextEntry(new JarEntry(entryName));
                    jos.write(Files.readAllBytes(file));
                    jos.closeEntry();
                    return FileVisitResult.CONTINUE;
                }
            });
        }
        System.out.println("  ✓ JAR created: " + OUT_JAR);

        System.out.println();
        System.out.println("╔══════════════════════════════════════════════════╗");
        System.out.println("║  Build complete!                                 ║");
        System.out.println("║  Run:  java -jar out/jar/resume-generator.jar   ║");
        System.out.println("║  Open: http://localhost:8080                     ║");
        System.out.println("╚══════════════════════════════════════════════════╝");
    }
}
