
# SOEN 6611 — Software Measurement

**Team C**

- Hieu Chau Nguyen
- Nadia Tasnim Mim

## Project Overview

CBank is a Java-based banking application with a
Swing graphical user interface.

This repository contains the application source code,
testing artifacts, measurement tools, and reports
prepared for SOEN 6611 Deliverables 2 and 3.

The measurements documented below apply to the
current CBank V2.0 implementation.

## Repository Structure

```text
Source/
└── cbank/
    ├── src/
    │   ├── cbank/
    │   │   ├── account/
    │   │   ├── gui/
    │   │   ├── AuditLogger.java
    │   │   ├── BankSystem.java
    │   │   ├── CurrencyConverter.java
    │   │   ├── CustomExceptions.java
    │   │   └── Transaction.java
    │   └── init/
    └── test/
        └── cbank/

Tools/
├── SLOC/
│   ├── SLOCAnalyzer.java
│   ├── counting_scheme.md
│   ├── sloc_results.csv
│   └── sloc_results.md
├── Readability/
│   ├── rsm.jar
│   ├── readability.classifier
│   ├── readability_results.txt
│   ├── readability_results_clean.txt
│   ├── readability_analysis.md
│   └── README.md
├── TestResults/
│   └── README.md
├── CyclomaticComplexity/
│   ├── CyclomaticAnalyzer.java
│   ├── README.md
│   └── results/
│       └── cyclomatic_results.csv
├── OOMetrics/
│   ├── OOMetricsAnalyzer.java
│   ├── README.md
│   └── results/
│       ├── oo_metrics.csv
│       ├── coupling_edges.csv
│       ├── method_field_access.csv
│       └── wmc_by_file.csv
└── README.md
```

## Problem 4(b) — CBank Automated Testing

### Testing Framework

CBank V2.0 uses JUnit 5 and Maven for automated unit testing.

Test source files are located under:

`Source/cbank/test/cbank/`

### Test Suites

| Test Suite | Tests Passed |
|---|---:|
| AccountTest.java | 19 |
| BankSystemTest.java | 16 |
| **Total** | **35** |

### How to Run

From the repository root containing `pom.xml`:

```powershell
mvn test
```

### Final Testing Results

| Metric | Result |
|---|---:|
| Tests executed | 35 |
| Tests passed | 35 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Pass rate | 100% |
| Maven status | BUILD SUCCESS |

Pass Rate = (35 / 35) × 100 = 100%

All 35 automated tests passed in the recorded execution.
This does not imply 100% code coverage.

### Supporting Documentation

- [Testing Results](Tools/TestResults/README.md)

## Problem 5 — Physical and Logical SLOC

### Measurement Method

A custom Java analyzer, `SLOCAnalyzer.java`, measures
Physical and Logical Source Lines of Code.

The analyzer recursively discovers production Java
files under:

`Source/cbank/src/`

The measurement covers 16 Java files across the
`cbank`, `cbank.account`, `cbank.gui`, and `init`
packages.

Test sources and measurement utilities are excluded.

### Requirements

JDK 17 or newer.

### How to Run

From the repository root:

```powershell
javac -d Tools/SLOC Tools/SLOC/SLOCAnalyzer.java
java -cp Tools/SLOC SLOCAnalyzer
```

The analyzer regenerates:

- `Tools/SLOC/sloc_results.csv`
- `Tools/SLOC/sloc_results.md`

### Measurement Results

| Metric | Result |
|---|---:|
| Production Java files | 16 |
| Physical SLOC | 562 |
| Logical SLOC | 310 |

### Supporting Documentation

- [Counting Scheme](Tools/SLOC/counting_scheme.md)
- [SLOC Measurement Results](Tools/SLOC/sloc_results.md)

The counting scheme documents the project-specific
rules used to calculate Physical and Logical SLOC.

## Problem 6 — Source Code Readability

### Selected Model

The selected metric is the **Comprehensive Model for
Code Readability** by Scalabrino et al. (2018).

The original Java-based research implementation
(`rsm.jar`) is used to estimate source-code
readability.

The model produces scores between 0 and 1, where
higher scores indicate greater predicted readability.

### Measurement Scope

All 16 production Java files under
`Source/cbank/src/` are measured recursively.

Test files and measurement utilities are excluded.

### Requirements

- Java runtime
- `rsm.jar`
- `readability.classifier`
- PowerShell for the documented commands

### How to Run

From the repository root:

```powershell
cd Tools/Readability

$files = @(Get-ChildItem "../../Source/cbank/src" -Recurse -File -Filter "*.java" | Sort-Object FullName | ForEach-Object { $_.FullName })

java -jar rsm.jar $files 2>&1 | Tee-Object -FilePath "readability_results.txt"
```

### Measurement Results

| Metric | Result |
|---|---:|
| Production Java files | 16 |
| Unweighted average readability | 0.6973 |
| Highest score | CommercialAccount.java — 0.9864 |
| Lowest score | CBankGUI.java — 0.4371 |
| Files at or above 0.50 | 15 |
| Files below 0.50 | 1 |

The project average is calculated as the arithmetic
mean of the 16 file-level readability scores.

The 0.50 midpoint is a project-defined descriptive
reference, not a validated classification cutoff.

### Supporting Documentation

- [Readability Tool Instructions](Tools/Readability/README.md)
- [Readability Analysis and Charts](Tools/Readability/readability_analysis.md)
- [Raw Readability Results](Tools/Readability/readability_results.txt)
- [Clean Readability Results](Tools/Readability/readability_results_clean.txt)

The detailed analysis includes two Mermaid bar charts
and interpretation of the measured scores.

**Research tool:**
https://dibt-research.unimol.it/report/readability/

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

- [Analyzer source](Tools/CyclomaticComplexity/CyclomaticAnalyzer.java)
- [Measurement documentation](Tools/CyclomaticComplexity/README.md)
- [Detailed method-level results](Tools/CyclomaticComplexity/results/cyclomatic_results.csv)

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

- [Analyzer source](Tools/OOMetrics/OOMetricsAnalyzer.java)
- [Measurement documentation](Tools/OOMetrics/README.md)
- [Complete class-level results](Tools/OOMetrics/results/oo_metrics.csv)
- [Directed coupling evidence](Tools/OOMetrics/results/coupling_edges.csv)
- [Method-field access evidence](Tools/OOMetrics/results/method_field_access.csv)
- [File-level WMC results](Tools/OOMetrics/results/wmc_by_file.csv)

## Problem 10 — Measurement Data Reuse

The P5 Logical SLOC results and P8 file-level WMC results provide the
inputs for the correlation analysis in Problem 10.

Aggregate WMC by Java filename and join it with Logical SLOC by filename
to obtain 16 matched production-file observations. Do not directly
correlate 21 class-level WMC values with 16 file-level SLOC values.
Exclude any aggregate total row from the correlation.

See [SLOC results](Tools/SLOC/sloc_results.md) and
[WMC by file](Tools/OOMetrics/results/wmc_by_file.csv).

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
[OO metrics README](Tools/OOMetrics/README.md) for its reproduction procedure.

Use the same committed source-code version and documented counting
conventions when reproducing the measurements. The individual tool
documentation provides detailed formulas, worked examples, validation,
interpretation, references and limitations.

The P5, P7 and P8 analyzers are custom tools developed for this project.
The readability measurement uses the published Scalabrino et al. model,
and automated testing uses JUnit 5 and Maven.


## Notes

- All reported measurements apply to the current
  CBank implementation used during analysis.
- Measurements must be regenerated if production
  source files change.
- Physical and Logical SLOC follow the documented
  project counting conventions.
- Readability scores are model predictions rather
  than direct measurements of correctness,
  usability, or maintainability.
- Compiled `.class` files and local IDE configuration
  files should not be committed.
- P7 uses AST-based decision counting rather than complete control-flow graphs.
- P8 uses syntactic dependency and direct field-access detection rather than full semantic resolution.
- CF is system-level; undefined LCOM* values are not treated as zero.
- Regenerate P7 before P8 and regenerate file-level WMC before P10 whenever source code changes.
- See [Tools overview](Tools/README.md) for the measurement artifact index.