#!/usr/bin/env bash
# Generates app/src/main/assets/contributors_stats.json: per-contributor commit
# count and lines added/removed, from local git history only (the launcher has no
# internet access, so the app ships this file and reads it from assets).
# Rerun whenever the stats should be refreshed.
set -euo pipefail

REPO_ROOT="$(git rev-parse --show-toplevel)"
OUT="$REPO_ROOT/app/src/main/assets/contributors_stats.json"

cd "$REPO_ROOT"

git log --all --no-merges --numstat --pretty=format:'%H	%an	%ae' |
  awk -F'\t' '
    # Fold known author emails onto the display names used in Settings.
    BEGIN {
      names["elnix91@proton.me"] = "Elnix90"
      names["elnix91@gmail.com"] = "Elnix90"
      names["150185321+Elnix90@users.noreply.github.com"] = "Elnix90"
      names["yoanndev@outlook.fr"] = "YoannDev90"
      names["85549951+LuckyTheCookie@users.noreply.github.com"] = "Lucky"
      names["lucas.thiebaut@epitech.eu"] = "Lucky"
      names["federicobuttafuori@gmail.com"] = "Federico"
    }
    /^[0-9a-f]{40}\t/ {
      # One commit header per commit; fold known emails onto display names.
      email = $3
      who = (email in names) ? names[email] : $2
      commits[who]++
      next
    }
    NF == 3 {
      if ($1 ~ /^[0-9]+$/) added[who] += $1
      if ($2 ~ /^[0-9]+$/) removed[who] += $2
    }
    END {
      for (who in commits)
        printf "%d\t%s\t%d\t%d\n", commits[who], who, added[who], removed[who]
    }
  ' | sort -t'	' -k1,1 -rn >"$OUT.stats"

{
  echo '{'
  echo '  "contributors": ['
  first=1
  while IFS=$'\t' read -r commits name added removed; do
    esc=$(printf '%s' "$name" | sed 's/\\/\\\\/g; s/"/\\"/g')
    if [[ $first -eq 1 ]]; then first=0; else echo ','; fi
    printf '    {\n      "name": "%s",\n      "commits": %s,\n      "added": %s,\n      "removed": %s\n    }' \
      "$esc" "$commits" "$added" "$removed"
  done <"$OUT.stats"
  echo ''
  echo '  ]'
  echo '}'
} >"$OUT"
rm -f "$OUT.stats"

echo "Wrote $OUT ($(grep -c '"commits"' "$OUT") contributors)"
