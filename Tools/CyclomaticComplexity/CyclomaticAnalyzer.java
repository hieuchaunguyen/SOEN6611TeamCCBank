
import com.sun.source.tree.*;
import com.sun.source.util.JavacTask;
import com.sun.source.util.TreePathScanner;
import com.sun.source.util.TreeScanner;

import javax.tools.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;

/**
 * SOEN 6611 - Problem 7
 * Cyclomatic Complexity Analyzer for CBank V2.0
 *
 * Uses McCabe's formula:
 *     V(G) = D + 1
 *
 * D is the number of binary decisions.
 *
 * The analyzer reads Java source code using the Java Compiler API
 * and exports method-level results to a CSV file.
 */
public class CyclomaticAnalyzer {

    /**
     * Counts decisions inside one method or constructor.
     */
    static class DecisionCounter extends TreeScanner<Void, Void> {

        int decisions = 0;

        // Each if statement introduces a decision.
        @Override
        public Void visitIf(IfTree tree, Void unused) {
            decisions++;
            return super.visitIf(tree, unused);
        }

        // Traditional for loop.
        @Override
        public Void visitForLoop(ForLoopTree tree, Void unused) {
            decisions++;
            return super.visitForLoop(tree, unused);
        }

        // Enhanced for-each loop.
        @Override
        public Void visitEnhancedForLoop(EnhancedForLoopTree tree, Void unused) {
            decisions++;
            return super.visitEnhancedForLoop(tree, unused);
        }

        // While loop.
        @Override
        public Void visitWhileLoop(WhileLoopTree tree, Void unused) {
            decisions++;
            return super.visitWhileLoop(tree, unused);
        }

        // Do-while loop.
        @Override
        public Void visitDoWhileLoop(DoWhileLoopTree tree, Void unused) {
            decisions++;
            return super.visitDoWhileLoop(tree, unused);
        }

        // Ternary conditional expression: condition ? value1 : value2
        @Override
        public Void visitConditionalExpression(
                ConditionalExpressionTree tree, Void unused) {

            decisions++;
            return super.visitConditionalExpression(tree, unused);
        }

        // Each catch handler contributes one decision by our convention.
        @Override
        public Void visitCatch(CatchTree tree, Void unused) {
            decisions++;
            return super.visitCatch(tree, unused);
        }

        // Short-circuit Boolean operators introduce additional decisions.
        @Override
        public Void visitBinary(BinaryTree tree, Void unused) {

            if (tree.getKind() == Tree.Kind.CONDITIONAL_AND ||
                    tree.getKind() == Tree.Kind.CONDITIONAL_OR) {
                decisions++;
            }

            return super.visitBinary(tree, unused);
        }

        // Professor's lecture: an n-way switch contributes n - 1 decisions.
        @Override
        public Void visitSwitch(SwitchTree tree, Void unused) {

            decisions += Math.max(0, tree.getCases().size() - 1);

            return super.visitSwitch(tree, unused);
        }

        // Same convention for modern Java switch expressions.
        @Override
        public Void visitSwitchExpression(
                SwitchExpressionTree tree, Void unused) {

            decisions += Math.max(0, tree.getCases().size() - 1);

            return super.visitSwitchExpression(tree, unused);
        }

        // Prevent nested-class methods from being counted in outer methods.
        @Override
        public Void visitClass(ClassTree tree, Void unused) {
            return null;
        }
    }

    // Escapes text safely for CSV output.
    static String csv(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    public static void main(String[] args) throws Exception {

        if (args.length != 2) {
            System.err.println(
                    "Usage: java CyclomaticAnalyzer <source-directory> <output-csv>"
            );
            return;
        }

        Path sourceRoot = Paths.get(args[0]);
        Path outputFile = Paths.get(args[1]);

        // Find all production Java files recursively.
        List<Path> javaFiles;

        try (Stream<Path> stream = Files.walk(sourceRoot)) {
            javaFiles = stream
                    .filter(path -> path.toString().endsWith(".java"))
                    .sorted()
                    .collect(Collectors.toList());
        }

        if (javaFiles.isEmpty()) {
            throw new IllegalArgumentException("No Java files found.");
        }

        // Use the JDK's built-in Java parser.
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();

        if (compiler == null) {
            throw new IllegalStateException("A JDK is required.");
        }

        List<String> rows = new ArrayList<>();

        rows.add("File,Class,Method,Decisions,CyclomaticComplexity");

        int[] totals = {0, 0};

        try (StandardJavaFileManager fileManager =
                     compiler.getStandardFileManager(
                             null, null, StandardCharsets.UTF_8)) {

            Iterable<? extends JavaFileObject> sourceFiles =
                    fileManager.getJavaFileObjectsFromPaths(javaFiles);

            // Parsing only; no application compilation required.
            JavacTask task = (JavacTask) compiler.getTask(
                    null,
                    fileManager,
                    null,
                    List.of("-proc:none"),
                    null,
                    sourceFiles
            );

            for (CompilationUnitTree unit : task.parse()) {

                String filename = Paths.get(
                        unit.getSourceFile().toUri()
                ).getFileName().toString();

                String packageName = unit.getPackageName() == null
                        ? ""
                        : unit.getPackageName().toString();

                // Traverse classes and methods in this source file.
                new TreePathScanner<Void, Void>() {

                    Deque<String> classNames = new ArrayDeque<>();

                    @Override
                    public Void visitClass(ClassTree tree, Void unused) {

                        classNames.addLast(
                                tree.getSimpleName().toString()
                        );

                        super.visitClass(tree, unused);

                        classNames.removeLast();

                        return null;
                    }

                    @Override
                    public Void visitMethod(MethodTree tree, Void unused) {

                        // Skip methods without executable bodies.
                        if (tree.getBody() == null) {
                            return null;
                        }

                        DecisionCounter counter = new DecisionCounter();

                        // Count decisions in this method.
                        counter.scan(tree.getBody(), null);

                        int complexity = counter.decisions + 1;

                        String className =
                                (packageName.isEmpty() ? "" : packageName + ".")
                                        + String.join(".", classNames);

                        // Include parameter types to distinguish overloads.
                        String methodName = tree.getName().toString()
                                + "("
                                + tree.getParameters().stream()
                                .map(parameter ->
                                        parameter.getType().toString())
                                .collect(Collectors.joining(","))
                                + ")";

                        // Store the calculation and result.
                        rows.add(
                                csv(filename) + ","
                                        + csv(className) + ","
                                        + csv(methodName) + ","
                                        + counter.decisions + ","
                                        + complexity
                        );

                        totals[0]++;
                        totals[1] += complexity;

                        // Do not traverse the method body a second time.
                        return null;
                    }

                }.scan(unit, null);
            }
        }

        // Create the results directory if it does not exist.
        Files.createDirectories(
                outputFile.toAbsolutePath().getParent()
        );

        // Export results for analysis and presentation.
        Files.write(outputFile, rows, StandardCharsets.UTF_8);

        System.out.println("Source files: " + javaFiles.size());

        System.out.println(
                "Methods/constructors with bodies: " + totals[0]
        );

        System.out.println(
                "Total cyclomatic complexity: " + totals[1]
        );

        System.out.println(
                "CSV saved to: " + outputFile.toAbsolutePath()
        );
    }
}
