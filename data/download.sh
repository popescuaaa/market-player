#!/usr/bin/env bash
set -euo pipefail

# Download spot XLM/EUR daily OHLCV for May 1-August 31, 2026, UTC.
# Public market data: no API keys. Requires bash, curl, and jq.
# Run in the directory where you want the two CSV files saved.
START_MS=1735682400000         # 2025-01-01 00:00:00 UTC, inclusive
END_EXCLUSIVE_MS=1788220800000 # 2026-09-01 00:00:00 UTC, exclusive
DAY_MS=86400000

BINANCE_PAIR="XLMEUR"
OKX_PAIR="XLM-EUR"
BINANCE_OUT="binance_xlm_eur_jan_2025_sep_2026.csv"
OKX_OUT="okx_xlm_eur_jan_2025_sep_2026.csv"

for dependency in curl jq mktemp; do
  command -v "$dependency" >/dev/null 2>&1 || {
    echo "Missing dependency: $dependency" >&2
    exit 1
  }
done

# Stage both files before replacing any existing output.
work_dir=$(mktemp -d "./xlm-download.XXXXXX")
trap 'rm -rf -- "$work_dir"' EXIT
trap 'exit 130' INT
trap 'exit 143' TERM

fetch() {
  curl --fail --silent --show-error --retry 3 \
    --connect-timeout 10 --max-time 60 --get "$@"
}

echo "Downloading Binance ${BINANCE_PAIR} (UTC daily candles)..."
fetch "https://data-api.binance.vision/api/v3/klines" \
  --data-urlencode "symbol=${BINANCE_PAIR}" \
  --data-urlencode "interval=1d" \
  --data-urlencode "timeZone=0" \
  --data-urlencode "startTime=${START_MS}" \
  --data-urlencode "endTime=$((END_EXCLUSIVE_MS - 1))" \
  --data-urlencode "limit=1000" \
  --output "${work_dir}/binance.json"

echo "Downloading OKX ${OKX_PAIR} (UTC daily candles)..."
# OKX: after means older; before means newer. The range has 123 days,
# which fits the documented history-candles limit of 300 per request.
fetch "https://www.okx.com/api/v5/market/history-candles" \
  --data-urlencode "instId=${OKX_PAIR}" \
  --data-urlencode "bar=1Dutc" \
  --data-urlencode "after=${END_EXCLUSIVE_MS}" \
  --data-urlencode "before=$((START_MS - 1))" \
  --data-urlencode "limit=300" \
  --output "${work_dir}/okx.json"

for exchange in binance okx; do
  jq -r --arg exchange "$exchange" \
    --argjson start "$START_MS" --argjson end "$END_EXCLUSIVE_MS" \
    --argjson day "$DAY_MS" '
    (
      if $exchange == "binance" then
        if type == "array" then .
        else error("Binance API error: " + (.msg // tostring)) end
      else
        if .code == "0" and (.data | type) == "array" then
          [.data[] | select(.[8] == "1")]
        else error("OKX API error: " + (.msg // tostring)) end
      end
      | map(.[0] = (.[0] | tonumber))
      | map(select(.[0] >= $start and .[0] < $end))
      | sort_by(.[0])
    ) as $rows
    | if ($rows | map(.[0])) != [range($start; $end; $day)] then
        error($exchange + ": expected a complete UTC daily series of "
          + ((($end - $start) / $day) | tostring) + " candles; got "
          + ($rows | length | tostring)
          + ". Check pair availability, missing dates, and API limits.")
      else
        (["date_utc","open_time_ms","open","high","low","close",
          "volume_xlm","volume_eur"] | @csv),
        ($rows[] | [
          (.[0] / 1000 | strftime("%Y-%m-%d")),
          .[0], .[1], .[2], .[3], .[4], .[5], .[7]
        ] | @csv)
      end
  ' "${work_dir}/${exchange}.json" > "${work_dir}/${exchange}.csv"
done

mv -- "${work_dir}/binance.csv" "$BINANCE_OUT"
mv -- "${work_dir}/okx.csv" "$OKX_OUT"
echo "Saved ${BINANCE_OUT} and ${OKX_OUT} (123 daily rows each)."
