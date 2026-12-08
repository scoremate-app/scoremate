#!/usr/bin/env bash
# Self-test for check-no-float.sh: domain uses of "Double" must pass, every floating-point use must fail.
set -uo pipefail
cd "$(dirname "$0")"
fixtures=no-float-fixtures
status=0

if ./check-no-float.sh "$fixtures/allowed" >/dev/null; then
  echo "ok   allowed fixtures pass"
else
  echo "FAIL allowed fixtures were flagged:"; ./check-no-float.sh "$fixtures/allowed"; status=1
fi

for file in "$fixtures"/forbidden/*.kt; do
  if ./check-no-float.sh "$file" >/dev/null 2>&1; then
    echo "FAIL not flagged: $file"; status=1
  else
    echo "ok   flagged: $(basename "$file")"
  fi
done

exit $status
