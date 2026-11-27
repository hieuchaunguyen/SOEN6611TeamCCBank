
# D2 and D3 Measurement and Testing Outputs

This directory contains measurement tools, reports, and
testing evidence for SOEN 6611 Deliverables 2 and 3.

## Directory Overview

| Directory | Purpose |
|---|---|
| [SLOC](SLOC/) | Physical and Logical SLOC measurement (Problem 5) |
| [Readability](Readability/) | Source-code readability measurement (Problem 6) |
| [TestResults](TestResults/) | Automated and manual testing evidence (Problem 4(b)) |
| [CyclomaticComplexity](CyclomaticComplexity/) | Cyclomatic complexity measurement (Problem 7) |
| [OOMetrics](OOMetrics/) | WMC, CF and LCOM* measurement (Problem 8); file-level WMC for Problem 10 |

## Problem 5 — Source Lines of Code

The Java-based SLOC analyzer measures all 16 production
Java files recursively under `Source/cbank/src/`.

Current measurements:

- Physical SLOC: **562**
- Logical SLOC: **310**
- Production Java files: **16**

The measurement methodology and results are documented
in [SLOC/counting_scheme.md](SLOC/counting_scheme.md)
and [SLOC/sloc_results.md](SLOC/sloc_results.md).

## Problem 6 — Source Code Readability

Readability is measured using the Comprehensive Model
for Code Readability by Scalabrino et al. (2018).

All 16 production Java files are included.

Current measurements:

- Unweighted average readability: **0.6973**
- Highest score: **CommercialAccount.java — 0.9864**
- Lowest score: **CBankGUI.java — 0.4371**

See [Readability/readability_analysis.md](Readability/readability_analysis.md)
for the complete results, Mermaid charts, and interpretation.


## Problem 4(b) — Automated Testing

CBank V2.0 was tested using JUnit 5 and Maven.

| Test Suite | Passed |
|---|---:|
| AccountTest.java | 19 |
| BankSystemTest.java | 16 |
| **Total** | **35** |

Final execution results:

- Tests executed: 35
- Failures: 0
- Errors: 0
- Skipped: 0
- Pass rate: 100%
- Maven build: BUILD SUCCESS

The test execution reports are stored in
`Tools/TestResults/`.

See [Testing Documentation](TestResults/README.md)
for the execution procedure, results, and limitations.

## Problem 7 — Cyclomatic Complexity

The custom Java analyzer uses the JDK Compiler Tree API to count
source-level control-flow decisions in production methods and constructors.
The implemented convention is CC = 1 + counted decisions.

| Measurement | Value |
|---|---:|
| Production Java files | 16 |
| Measured methods and constructors | 65 |
| Total cyclomatic complexity | 106 |
| Mean cyclomatic complexity | 1.63 |
| Maximum individual complexity | 5 |

| Cyclomatic complexity | Frequency |
|---:|---:|
| 1 | 45 |
| 2 | 9 |
| 3 | 5 |
| 4 | 2 |
| 5 | 4 |
| **Total** | **65** |

All measured executable bodies fall within the course-defined low-risk
range of 1–10. These thresholds apply to individual executable bodies,
not the aggregate value of 106.

- [Analyzer source](CyclomaticComplexity/CyclomaticAnalyzer.java)
- [Measurement documentation](CyclomaticComplexity/README.md)
- [Detailed method-level results](CyclomaticComplexity/results/cyclomatic_results.csv)

## Problem 8 — Object-Oriented Metrics

The custom Java OO metrics analyzer measures 21 declared project classes,
including nested exception classes, across the same 16 production Java files.

| Metric | Measured result |
|---|---|
| WMC (sum of non-normalized CC weights) | 106 across all classes |
| Highest class WMC | CBankGUI — 29 |
| Coupling Factor (CF) | 34 / 420 = 0.0810 (8.10%) |
| Highest outgoing coupling count | BankSystem — 10 |
| Highest defined LCOM* | CBankGUI — 0.8030 |
| Defined / undefined LCOM* values | 9 / 12 |

WMC uses the method-level cyclomatic complexity values from Problem 7.
The matching totals of 106 provide a consistency check, not independent
validation of the P7 counting rules.

CF measures distinct directed non-inheritance class relationships at
system level. Per-class outgoing coupling counts support its calculation.

Henderson–Sellers LCOM* measures lack of cohesion based on direct
method-field access. Undefined values are reported as NA, not zero.

CBankGUI and BankSystem together contribute 50% of total WMC and are
candidates for further design review. These measurements are diagnostic
indicators, not proof of design defects.

- [Analyzer source](OOMetrics/OOMetricsAnalyzer.java)
- [Measurement documentation](OOMetrics/README.md)
- [Complete class-level results](OOMetrics/results/oo_metrics.csv)
- [Directed coupling evidence](OOMetrics/results/coupling_edges.csv)
- [Method-field access evidence](OOMetrics/results/method_field_access.csv)
- [File-level WMC results](OOMetrics/results/wmc_by_file.csv)

## Problem 10 — Measurement Data Reuse

The P5 Logical SLOC results and P8 file-level WMC results provide the
inputs for the correlation analysis in Problem 10.

Aggregate WMC by Java filename and join it with Logical SLOC by filename
to obtain 16 matched production-file observations. Do not directly
correlate 21 class-level WMC values with 16 file-level SLOC values.
Exclude any aggregate total row from the correlation.

See [SLOC results](SLOC/sloc_results.md) and
[WMC by file](OOMetrics/results/wmc_by_file.csv).

## D3 — Reproducing Problems 7 and 8

Run the following commands from the repository root using a compatible JDK.
Execute P7 first because P8 uses its generated CSV.

```powershell
javac Tools/CyclomaticComplexity/CyclomaticAnalyzer.java
java -cp Tools/CyclomaticComplexity CyclomaticAnalyzer Source/cbank/src Tools/CyclomaticComplexity/results/cyclomatic_results.csv

javac Tools/OOMetrics/OOMetricsAnalyzer.java
java -cp Tools/OOMetrics OOMetricsAnalyzer Source/cbank/src Tools/CyclomaticComplexity/results/cyclomatic_results.csv Tools/OOMetrics/results
```

The file-level WMC aggregation is generated separately; follow the
[OO metrics README](OOMetrics/README.md) for its reproduction procedure.

Use the same committed source-code version and documented counting
conventions when reproducing the measurements. The individual tool
documentation provides detailed formulas, worked examples, validation,
interpretation, references and limitations.

The P5, P7 and P8 analyzers are custom tools developed for this project.
The readability measurement uses the published Scalabrino et al. model,
and automated testing uses JUnit 5 and Maven.
