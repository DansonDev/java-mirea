#!/bin/bash
set -eo pipefail
cd -- "$(dirname -- "$0")"
echo 'SMS 11 — номер +7999000000 (11 символов вместе с плюсом)'
./Проверить.command | grep -E '^PASS (05 |06 |SMS 11 )|^FAIL |^SelfCheck:'
