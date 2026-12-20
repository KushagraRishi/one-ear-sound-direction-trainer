#!/bin/sh
# Downloads the CIPIC HRTF database (45 people) in SOFA format from sofacoustics.org.
set -eu
DEST="${1:-data/cipic}"
mkdir -p "$DEST"
for s in 003 008 009 010 011 012 015 017 018 019 020 021 027 028 033 040 044 048 050 051 058 059 060 061 065 119 124 126 127 131 133 134 135 137 147 148 152 153 154 155 156 158 162 163 165; do
  [ -f "$DEST/subject_$s.sofa" ] || curl -sfL -o "$DEST/subject_$s.sofa" "https://sofacoustics.org/data/database/cipic/subject_$s.sofa"
done
ls "$DEST" | wc -l
