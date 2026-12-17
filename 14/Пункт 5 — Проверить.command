#!/bin/bash
set -e
cd -- "$(dirname -- "$0")/starter_project"
export PATH="$HOME/.local/bin:$PATH"
exec mvn -Dtest=BonusCalculatorTest#kpiBoundaryCases test
