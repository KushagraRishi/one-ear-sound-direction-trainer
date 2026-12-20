#!/bin/sh
# Builds the Kotlin core for the browser and copies it, with the ear filters, into web/.
set -eu
cd "$(dirname "$0")/.."
./gradlew -q :core:jsBrowserProductionLibraryDistribution
mkdir -p web/lib web/public
cp core/build/dist/js/productionLibrary/*.mjs web/lib/
cp assets/average-ear-full.bin web/public/
ls web/lib web/public
