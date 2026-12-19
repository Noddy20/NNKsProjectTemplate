"""Writes a Markdown summary of JUnit XML results (unit or instrumented tests).

Usage: python3 test_summary.py "<title>" <results-glob>
Prints to stdout; the workflow appends it to $GITHUB_STEP_SUMMARY.
"""
import glob
import sys
import xml.etree.ElementTree as ET

title, pattern = sys.argv[1], sys.argv[2]
rows, failures = [], []
for path in sorted(glob.glob(pattern, recursive=True)):
    root = ET.parse(path).getroot()
    for suite in root.iter("testsuite"):
        tests = int(suite.get("tests", 0))
        failed = int(suite.get("failures", 0)) + int(suite.get("errors", 0))
        skipped = int(suite.get("skipped", 0))
        module = path.split("/build/")[0].lstrip("./") or "."
        rows.append((module, suite.get("name", "?"), tests, failed, skipped))
        for case in suite.iter("testcase"):
            problem = case.find("failure")
            if problem is None:
                problem = case.find("error")
            if problem is not None:
                message = (problem.get("message") or "").splitlines()[0:1]
                failures.append((f'{case.get("classname")}.{case.get("name")}', message[0] if message else ""))

total = sum(r[2] for r in rows)
failed = sum(r[3] for r in rows)
skipped = sum(r[4] for r in rows)
status = "✅" if failed == 0 else "❌"
print(f"## {status} {title}: {total - failed - skipped} passed, {failed} failed, {skipped} skipped\n")
if not rows:
    print("No test results found.")
    sys.exit(0)
print("| Module | Suite | Tests | Failed | Skipped |")
print("|---|---|---|---|---|")
for module, suite, tests, f, s in rows:
    print(f"| `{module}` | `{suite}` | {tests} | {f} | {s} |")
if failures:
    print("\n### Failures\n")
    for name, message in failures:
        print(f"- `{name}`: {message}")
