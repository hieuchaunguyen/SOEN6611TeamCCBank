# Cyclomatic Complexity Analyzer — CBank V2.0

## 1. Overview

This tool measures the cyclomatic complexity of the CBank V2.0 Java application for Problem 7 of SOEN 6611 Deliverable 3.

It is a custom Java-based static analysis tool that uses the Java Compiler API to parse Java source files into Abstract Syntax Trees (ASTs). The analyzer identifies control-flow decisions within each method and constructor, calculates their cyclomatic complexity, and exports the measurements to a CSV file.

Only production Java source files are analyzed. Unit tests and measurement tools are excluded.
### Rationale for the Selected Measurement Approach

Two possible approaches were considered for measuring cyclomatic complexity:

| Approach | Advantage | Limitation |
|---|---|---|
| Control-flow graph analysis | Direct representation of control-flow paths | Manual graph construction is time-consuming |
| AST-based decision counting | Automated, consistent and reproducible | Depends on source-level counting conventions |

The AST-based approach was selected because it:

- Supports automated measurement across all production Java files.
- Applies consistent counting rules to all methods and constructors.
- Provides transparent and reproducible measurement results.
- Generates method-level data that can be reused for WMC calculation in Problem 8.

Manual calculations remain useful for verifying representative methods.

The comparison is conceptual rather than an empirical comparison of measurement tools.

## 2. Measurement Formula

Cyclomatic complexity is a software metric introduced by Thomas J. McCabe (1976). It measures the number of linearly independent paths through a program's control-flow graph.

The generalized graph-based formula is:

**V(G) = E − N + 2P**

Where:

- **E** = Number of edges in the control-flow graph.
- **N** = Number of nodes in the control-flow graph.
- **P** = Number of connected components.

For a single connected method-level control-flow graph, P = 1. Therefore:

**V(G) = E − N + 2**

For a connected control-flow graph with binary decisions, cyclomatic complexity can also be calculated as:

**V(G) = D + 1**

Where:
- **D** = Number of binary decisions.
- **1** = Base complexity representing the initial execution path.

The analyzer uses a source-level decision-counting approximation, with additional documented counting conventions for multiway branches and exception handlers.

The analyzer uses the decision-counting approach:

**Method Cyclomatic Complexity = 1 + Number of Counted Decisions**

The overall application complexity is calculated by summing the cyclomatic complexity values of all measured methods and constructors:

**Total Complexity = Σ V(Gᵢ)**

## 3. Counting Rules

The analyzer applies the following rules:

| Java Construct | Contribution |
|---|---|
| Method or constructor with an executable body | +1 base complexity |
| `if` | +1 |
| `else if` | +1 |
| `else` | +0 |
| `for` | +1 |
| Enhanced `for` | +1 |
| `while` | +1 |
| `do-while` | +1 |
| Ternary operator (`?:`) | +1 |
| Logical AND (`&&`) | +1 |
| Logical OR (`\|\|`) | +1 |
| Each `catch` clause | +1 |
| `switch` statement | Number of case entries − 1, minimum 0 |
| `switch` expression | Number of case entries − 1, minimum 0 |
| `try` and `finally` | +0 |
| `break`, `continue`, and `return` | +0 |

The counting rules define the source-level decision-counting convention used by this analyzer.

### Example Calculation

Consider the following condition:

```java
if (account != null && account.validatePin(pin)) {
    // Successful login
}
```

The calculation is:

- Base complexity = 1
- `if` statement = 1
- `&&` operator = 1

**Cyclomatic Complexity = 1 + 1 + 1 = 3**

If the method also contains a ternary expression, another decision is added.

For example, `BankSystem.login(String,String)` contains three counted decisions:

- `if` = 1
- `&&` = 1
- Ternary expression = 1

Therefore:

**V(G) = 1 + 3 = 4**

## 4. Implementation Procedure

The analyzer performs the following steps:

1. Accepts a source directory and an output CSV path as command-line arguments.
2. Recursively identifies all `.java` files within the specified source directory.
3. Uses `JavaCompiler` and `JavacTask` to parse Java source files into ASTs.
4. Traverses the ASTs using `TreePathScanner` to identify classes, methods, and constructors.
5. Uses `TreeScanner` to count control-flow decisions inside each method or constructor.
6. Calculates cyclomatic complexity using `V(G) = D + 1`.
7. Records the filename, fully qualified class name, method signature, decision count, and complexity value.
8. Exports the results to a CSV file.
9. Displays the total number of analyzed source files, measured methods/constructors, and aggregate complexity.

Methods without executable bodies are excluded.

The analyzer performs static analysis only. It does not execute the CBank application.

## 5. Directory Structure

```text
Tools/
└── CyclomaticComplexity/
    ├── CyclomaticAnalyzer.java
    ├── README.md
    └── results/
        └── cyclomatic_results.csv
```

## 6. Requirements

- Java Development Kit (JDK) supporting the Java Compiler API and the analyzed source syntax.
- Terminal or command prompt.
- CBank V2.0 source code.

No third-party libraries are required.

## 7. How to Run

Open a terminal in the repository root directory, where `pom.xml` is located.

### Step 1: Compile

```powershell
javac Tools/CyclomaticComplexity/CyclomaticAnalyzer.java
```

### Step 2: Execute

```powershell
java -cp Tools/CyclomaticComplexity CyclomaticAnalyzer Source/cbank/src Tools/CyclomaticComplexity/results/cyclomatic_results.csv
```

### Step 3: Verify the Output

For the analyzed CBank V2.0 implementation:

```text
Source files: 16
Methods/constructors with bodies: 65
Total cyclomatic complexity: 106
```

The output CSV is saved to:

`Tools/CyclomaticComplexity/results/cyclomatic_results.csv`

The analyzer creates the output directory automatically if it does not exist.

## 8. CSV Output Format

The generated CSV contains the following columns:

| Column | Description |
|---|---|
| `File` | Java source filename |
| `Class` | Fully qualified class name |
| `Method` | Method or constructor signature |
| `Decisions` | Number of counted control-flow decisions |
| `CyclomaticComplexity` | Calculated complexity (`Decisions + 1`) |

Each row represents one method or constructor with an executable body.

The results can be grouped by class or source file for further analysis.

## 9. Measurement Results

The analyzer produced the following results for CBank V2.0:

| Measurement | Value |
|---|---:|
| Production Java files | 16 |
| Methods/constructors with executable bodies | 65 |
| Minimum method complexity | 1 |
| Maximum method complexity | 5 |
| Methods with maximum complexity | 4 |
| Average method complexity | 1.63 |
| Total application complexity | 106 |

The average complexity is calculated as:

**Average Complexity = 106 / 65 = 1.63**

### Cyclomatic Complexity Distribution

| Cyclomatic Complexity | Number of Methods/Constructors | Percentage | Complexity Contribution |
|---:|---:|---:|---:|
| 1 | 45 | 69.23% | 45 |
| 2 | 9 | 13.85% | 18 |
| 3 | 5 | 7.69% | 15 |
| 4 | 2 | 3.08% | 8 |
| 5 | 4 | 6.15% | 20 |
| **Total** | **65** | **100%** | **106** |

### Quantitative Verification

Total measured methods and constructors:

45 + 9 + 5 + 2 + 4 = **65**

Total cyclomatic complexity:

(45 × 1) + (9 × 2) + (5 × 3) + (2 × 4) + (4 × 5) = **106**

Average cyclomatic complexity:

106 / 65 = **1.6308 ≈ 1.63**

The distribution shows that approximately 69% of the measured executable bodies contain no additional counted control-flow decisions.

### Highest-Complexity Methods

| Class | Method | Decisions | Cyclomatic Complexity |
|---|---|---:|---:|
| `cbank.gui.CBankGUI` | `handleWithdrawal()` | 4 | 5 |
| `cbank.account.AccountType` | `checkDeposit(double)` | 4 | 5 |
| `cbank.account.AccountType` | `checkWithdraw(double)` | 4 | 5 |
| `cbank.gui.CBankGUI` | `handleForeignDeposit()` | 4 | 5 |
| `cbank.gui.CBankGUI` | `handleDeposit()` | 3 | 4 |
| `cbank.BankSystem` | `login(String,String)` | 3 | 4 |

These values were obtained from the generated `cyclomatic_results.csv` file.

### Class-Level Complexity Distribution

| Class | Measured Methods/Constructors | Aggregate CC | Mean CC |
|---|---:|---:|---:|
| CBankGUI | 12 | 29 | 2.42 |
| BankSystem | 12 | 24 | 2.00 |
| AccountType | 5 | 13 | 2.60 |
| Account | 11 | 12 | 1.09 |
| CurrencyConverter | 4 | 5 | 1.25 |
| Other declared classes | 21 | 23 | 1.10 |
| **Total** | **65** | **106** | **1.63** |

### Reflection

- CBankGUI has the highest aggregate cyclomatic complexity, reflecting the accumulated control-flow complexity of its user-interface operations.
- BankSystem has the second-highest aggregate complexity because it coordinates core banking operations.
- AccountType has a higher mean method complexity than CBankGUI, indicating that complexity is concentrated within fewer methods.
- Account has 11 measured executable bodies but an aggregate complexity of only 12, indicating relatively simple individual control flow.
- CBankGUI and BankSystem together contribute 53/106 = 50% of the total measured complexity.

Aggregate class complexity is influenced by both the number of methods and their individual complexity values.

Since Problem 8 uses cyclomatic complexity as the WMC weight, aggregate class-level CC is numerically equivalent to WMC under the selected counting conventions.

## 10. Interpretation

Cyclomatic complexity indicates the relative complexity of a method's control-flow structure.

The following risk ranges are used for interpretation:

| Cyclomatic Complexity | Risk Level |
|---|---|
| 1–10 | Low |
| 11–20 | Moderate |
| 21–50 | High |
| Greater than 50 | Very high |

All 65 measured methods and constructors have cyclomatic complexity values between **1 and 5**, placing them within the low-risk range.

The maximum measured complexity is 5, observed in four methods. These methods have comparatively more control-flow decisions and may require greater testing attention than methods with lower complexity.

The average method complexity is approximately 1.63, indicating that most measured methods contain relatively few control-flow decisions.

The aggregate complexity of 106 represents the sum of individual method and constructor complexities. It should not be classified using thresholds intended for individual methods.

Cyclomatic complexity does not independently establish software correctness, defect density, or overall maintainability.
### Design and Testing Implications

The four methods with the highest measured cyclomatic complexity are:

- CBankGUI.handleWithdrawal()
- CBankGUI.handleForeignDeposit()
- AccountType.checkDeposit(double)
- AccountType.checkWithdraw(double)

These methods contain four counted decisions each, resulting in a cyclomatic complexity of 5.

Their responsibilities involve transaction handling or transaction validation, which can require additional conditional logic.

Although these methods remain within the low-risk range, they deserve comparatively greater attention during basis-path testing.

No measured method exceeds the course-defined low-risk range. Therefore, immediate refactoring is not indicated by cyclomatic complexity alone.

Further design evaluation should consider complementary metrics such as WMC, CF and LCOM*, as performed in Problem 8.

## 11. Limitations

- The analyzer counts source-level decisions using AST constructs rather than constructing complete control-flow graphs.
- The results depend on the documented counting convention, particularly for compound Boolean expressions, exception handlers, and `switch` constructs.
- `switch` complexity is approximated using the number of case entries minus one.
- Decisions inside lambda expressions are included in the complexity of their enclosing method or constructor. Lambda expressions are not reported separately.
- Nested class declarations are not counted as decisions inside enclosing methods.
- Methods without executable bodies are excluded.
- The analyzer does not evaluate runtime behavior, execution frequency, or path feasibility.
- Cyclomatic complexity does not measure algorithmic complexity or data-flow complexity.
- Manual verification of representative methods is recommended to confirm the counting procedure.

## 12. Validation and Reproducibility

The following checks support the validity and consistency of the measurement results:

1. **Formula verification:** The selected measurement formula and counting conventions were reviewed against the course material and McCabe's cyclomatic complexity definition.

2. **Manual calculation:** BankSystem.login(String,String) was used as a representative worked example, producing a cyclomatic complexity of 4 under the implemented counting rules.

3. **Distribution verification:** The frequency distribution confirms 65 measured executable bodies and an aggregate cyclomatic complexity of 106.

4. **Threshold verification:** All measured complexity values fall between 1 and 5, within the course-defined low-risk range of 1–10.

5. **Cross-metric consistency:** The total cyclomatic complexity of 106 matches the total WMC calculated in Problem 8 because cyclomatic complexity is used as the method weight. This is a consistency check rather than independent validation.

6. **Reproducibility:** The analyzer source code, counting conventions, execution commands and generated CSV results are retained in the project repository.

The measurements can be reproduced by executing the analyzer against the same CBank V2.0 source-code version using the documented commands.

The measurements can be reproduced by executing the analyzer against the same CBank V2.0 source-code version using the commands provided above.

The analyzer source code, documented counting rules, and CSV results are retained in the repository to support verification and future measurements.

## 13. References

1. T. J. McCabe, “A Complexity Measure,” *IEEE Transactions on Software Engineering*, SE-2(4), pp. 308–320, 1976.

2. P. Kamthan, *Metrics for Source Code Control Flow Structure*, SOEN 6611 course material, Concordia University, 2026. Section 11: Applications of the Cyclomatic Number, including risk assessment and threshold interpretation.
