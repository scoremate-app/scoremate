#!/usr/bin/env bash
# Fails if Kotlin sources use floating point (ADR-0003: derived figures use integer arithmetic only).
#
# "Double" on its own is a domain word in ScoreMate (Ring.Double, Double In, Double Out), so this
# guard never matches the bare word. It matches floating-point *use*: type annotations, type
# arguments, casts, the Double/Float companion objects, toDouble()/toFloat() and floating-point
# literals. Comments and string literals are ignored.
#
# Usage: scripts/check-no-float.sh [path ...]   (default: core/src/commonMain)
set -euo pipefail

paths=("$@")
[ ${#paths[@]} -eq 0 ] && paths=(core/src/commonMain)

files=()
while IFS= read -r -d '' file; do files+=("$file"); done < <(find "${paths[@]}" -name '*.kt' -print0)
[ ${#files[@]} -eq 0 ] && { echo "check-no-float: no Kotlin files in ${paths[*]}" >&2; exit 2; }

perl -e '
  my @rules = (
    [ qr/:\s*(?:Double|Float)\b/,                              "floating-point type" ],
    [ qr/<\s*(?:Double|Float)\b/,                              "floating-point type argument" ],
    [ qr/\bas\??\s+(?:Double|Float)\b/,                        "cast to floating point" ],
    [ qr/(?<![.\w])(?:Double|Float)\s*\./,                     "Double/Float companion object" ],
    [ qr/\bto(?:Double|Float)\s*\(/,                           "conversion to floating point" ],
    [ qr/(?<![\w.])\d[\d_]*\.\d[\d_]*(?:[eE][+-]?\d+)?[fF]?\b/, "floating-point literal" ],
    [ qr/(?<![\w.])\d[\d_]*[eE][+-]?\d+[fF]?\b/,               "floating-point literal" ],
    [ qr/(?<![\w.])\d[\d_]*[fF]\b/,                            "floating-point literal" ],
  );
  my $found = 0;
  for my $file (@ARGV) {
    open(my $fh, "<", $file) or die "$file: $!";
    my $src = do { local $/; <$fh> };
    # Blank out raw strings, strings, line comments and block comments, keeping line breaks.
    $src =~ s{("""(?s:.*?)"""|"(?:\\.|[^"\\\n])*"|//[^\n]*|/\*(?s:.*?)\*/)}{ (my $m = $1) =~ s/[^\n]/ /g; $m }ge;
    my $n = 0;
    for my $line (split /\n/, $src, -1) {
      $n++;
      for my $rule (@rules) {
        if ($line =~ $rule->[0]) { print "$file:$n: $rule->[1]\n"; $found = 1; last; }
      }
    }
  }
  exit($found ? 1 : 0);
' "${files[@]}" && echo "check-no-float: OK (${#files[@]} files)" || { echo "check-no-float: floating point found (ADR-0003)" >&2; exit 1; }
