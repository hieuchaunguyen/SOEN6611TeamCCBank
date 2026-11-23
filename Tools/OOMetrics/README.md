# Problem 8 — Object-Oriented Metrics for CBank V2.0

## Purpose and scope
Measure Weighted Methods per Class (WMC), Coupling Factor (CF), and Henderson–Sellers Lack of Cohesion in Methods (LCOM*) for the **21 declared project classes**, including nested exception classes, across **16 production Java files** under `Source/cbank/src`. Test code is excluded.

The analyzer is a custom Java source-level static analysis tool using the JDK Compiler Tree API. No external dependencies are required. Results are reproducible from the committed source and the P7 cyclomatic-complexity CSV.

## Files
- `OOMetricsAnalyzer.java` — source of the P8 measurement tool.
- `results/oo_metrics.csv` — class-level WMC, LCOM*, method/field counts, and outgoing non-inheritance coupling counts.
- `results/method_field_access.csv` — method-to-field access evidence used for LCOM*.
- `results/coupling_edges.csv` — directed class dependency pairs used for CF.
- `results/wmc_by_file.csv` — WMC aggregated by Java filename for P10 correlation with file-level Logical SLOC.

## How to reproduce
Run these commands from the repository root (PowerShell):

```powershell
javac Tools/OOMetrics/OOMetricsAnalyzer.java
java -cp Tools/OOMetrics OOMetricsAnalyzer Source/cbank/src Tools/CyclomaticComplexity/results/cyclomatic_results.csv Tools/OOMetrics/results
```

The tool overwrites the first three CSV outputs. `wmc_by_file.csv` is produced separately by grouping `oo_metrics.csv` on `File` and summing `WMC`:

```powershell
Import-Csv Tools/OOMetrics/results/oo_metrics.csv |
Group-Object File |
ForEach-Object {
    [PSCustomObject]@{
        File = $_.Name
        WMC = ($_.Group | Measure-Object -Property WMC -Sum).Sum
    }
} |
Sort-Object File |
Export-Csv Tools/OOMetrics/results/wmc_by_file.csv -NoTypeInformation
```

## 1. Weighted Methods per Class (WMC)

For class C with measured methods/constructors M1...Mm:

**WMC(C) = Σ CC(Mi)**

- Method weights are **not normalized**: each weight is the method's cyclomatic complexity from P7.
- The P7 CSV supplies the measured values; methods and constructors with executable bodies are included.
- Inherited methods and methods without executable bodies are excluded. Classes without a measured method have WMC = 0.
- Each class is counted separately, including nested exception classes.

**Measured results:** total WMC across 21 classes = **106**, equal to the sum of the P7 method-level cyclomatic complexities (**106**). This is a consistency check, not independent validation of the P7 counting rules.

Highest class WMC values:

| Class | WMC |
|---|---:|
| `cbank.gui.CBankGUI` | 29 |
| `cbank.BankSystem` | 24 |
| `cbank.account.AccountType` | 13 |
| `cbank.account.Account` | 12 |

For example, `CBankGUI` has WMC = 29, calculated by summing its 12 method/constructor cyclomatic-complexity weights from the P7 CSV. Consult the P7 CSV for the individual terms of the sum.

## 2. Coupling Factor (CF)

For n classes, with one directed client-to-supplier link per distinct ordered class pair and excluding inheritance:

**CF = number of directed non-inheritance class links / [n × (n − 1)]**

The analyzer detects source-level references to project classes in member declarations, signatures, and method bodies. It excludes direct inheritance links, self-links, and duplicate ordered pairs. Nested exception references are attributed to the nested class rather than automatically adding a separate dependency on the `CustomExceptions` outer class.

**Measured calculation:**

- n = 21 declared classes
- directed non-inheritance class links = 34 (see `results/coupling_edges.csv`)
- possible directed links = 21 × 20 = 420
- **CF = 34 / 420 = 0.080952... ≈ 0.0810 (8.10%)**

CF is a **system-level** measure here; `OutgoingNonInheritanceCouplings` is the supporting count per class, not a separate per-class CF. Lower CF generally means fewer detected dependencies, but no universal numeric threshold establishes that this value is good or bad.

## 3. Henderson–Sellers LCOM*

For a class with m measured methods/constructors and a declared fields, let μ(Ak) be the number of measured methods that directly access field Ak. Then:

**LCOM* = [m − (Σ μ(Ak) / a)] / (m − 1)**

Equivalently, if `FieldAccessPairs = Σ μ(Ak)`:

**LCOM* = [m − (FieldAccessPairs / Fields)] / (m − 1)**

The tool counts each method–field pair once, even if a method accesses the same field multiple times. It considers declared fields and methods/constructors with executable bodies, and counts direct syntactic references. Inherited fields and indirect access through another method are not included. The `Fields` count includes fields declared in the class as recognized by the AST, including static fields.

**Example — `cbank.gui.CBankGUI`:**

- m = 12 measured methods/constructors
- a = 6 declared fields
- Σ μ(Ak) = 19 field-access pairs
- **LCOM* = [12 − (19 / 6)] / 11 = 0.8030**

Selected results:

| Class | LCOM* |
|---|---:|
| `cbank.gui.CBankGUI` | 0.8030 |
| `cbank.account.Account` | 0.7600 |
| `cbank.BankSystem` | 0.7273 |
| `cbank.gui.DashBoardWindow` | 0.7143 |
| `cbank.account.AccountType` | 0.6500 |
| `cbank.gui.LoginWindow` | 0.5000 |
| `cbank.CurrencyConverter` | 0.3333 |
| `cbank.Transaction` | 0.0000 |
| `cbank.AuditLogger` | 0.0000 |

`NA` indicates that the implemented formula is undefined when there are fewer than two measured methods or no declared fields. `NA` is not zero cohesion and must not be included as zero in averages.

## Interpretation and thresholds

- **WMC:** Lower values generally suggest less method-level complexity. `CBankGUI` (29) and `BankSystem` (24) have the highest measured WMC, so they are sensible candidates for review. A higher WMC alone does not prove poor design.
- **CF:** The detected non-inheritance coupling density is 8.10%. This is descriptive, not proof of acceptable coupling. The lecture notes caution against assuming universal thresholds for OO metrics.
- **LCOM*:** Lower values generally indicate stronger sharing of declared attributes by methods under this definition. `CBankGUI` (0.8030) has the highest defined LCOM* in these results; it merits inspection for separated responsibilities. `Transaction` and `AuditLogger` have LCOM* = 0 under this counting convention.

These measurements are **diagnostic indicators**, not definitive judgments of correctness, maintainability, or design quality. Interpret them alongside the class responsibilities and actual code.

## Limitations and validation

1. **Static source-level analysis:** class dependencies are inferred from syntax/name matching rather than fully resolved Java symbols. Overloaded names, ambiguous simple names, method invocations, and unusual nested-class patterns can cause missed or spurious edges.
2. **CF is convention-dependent:** the reported value counts distinct directed project-class references and excludes inheritance; alternative coupling definitions/tools may produce different values.
3. **LCOM* is direct-access based:** the analyzer recognizes matching field names in method bodies, but does not fully resolve local-variable shadowing. Indirect field usage via method calls is not counted. Static fields and constructors are included under this implementation's conventions.
4. **WMC depends on P7:** P7 cyclomatic-complexity counting conventions and any P7 limitations carry through to WMC.
5. **Manual review:** `coupling_edges.csv` and `method_field_access.csv` provide audit trails. Review representative entries against source code before claiming full semantic accuracy.
6. **No universal thresholds:** numerical values alone do not establish whether a class is defective or needs refactoring.

## Reuse for Problem 10

P8 reports **21 class-level WMC** values. The D2 Logical SLOC data contains **16 file-level** values. For P10, aggregate WMC by filename to obtain 16 matching observations in `results/wmc_by_file.csv`, then join to Logical SLOC by exact filename. Do not correlate 21 class values directly with 16 file values.

## References

1. P. Kamthan, *Metrics for Classes in Object-Oriented Design*, SOEN 6611 course material, Concordia University, 2026 (WMC, CF, LCOM*, interpretation and threshold caveats).
2. S. R. Chidamber and C. F. Kemerer, “A Metrics Suite for Object Oriented Design,” *IEEE Transactions on Software Engineering*, 20(6), 1994.
3. B. Henderson-Sellers, *Object-Oriented Metrics: Measures of Complexity*, Prentice Hall, 1996.
4. Team C, `Tools/CyclomaticComplexity/results/cyclomatic_results.csv`, CBank V2.0 P7 measurement artifact, 2026.
