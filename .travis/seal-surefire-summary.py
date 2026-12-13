"""Print a surefire result summary: every skipped test with its reason, then totals."""
import glob
import os
import sys
import xml.etree.ElementTree as ET

report_dir = sys.argv[1] if len(sys.argv) > 1 else "target/surefire-reports"
totals = {"tests": 0, "failures": 0, "errors": 0, "skipped": 0}
skips = []
suites = 0
for path in sorted(glob.glob(os.path.join(report_dir, "TEST-*.xml"))):
    root = ET.parse(path).getroot()
    suites += 1
    for key in totals:
        totals[key] += int(root.get(key, "0") or 0)
    for case in root.iter("testcase"):
        skipped = case.find("skipped")
        if skipped is not None:
            reason = (skipped.get("message") or (skipped.text or "")).strip() or "no message"
            skips.append("%s.%s -- reason: %s" % (case.get("classname"), case.get("name"), reason))

print("=== Seal surefire summary (%d test classes) ===" % suites)
for line in skips:
    print("SKIPPED " + line)
passed = totals["tests"] - totals["failures"] - totals["errors"] - totals["skipped"]
print(
    "TOTAL: Tests run: %d, Passed: %d, Failures: %d, Errors: %d, Skipped: %d"
    % (totals["tests"], passed, totals["failures"], totals["errors"], totals["skipped"])
)
if suites == 0 or totals["failures"] or totals["errors"]:
    sys.exit(1)
