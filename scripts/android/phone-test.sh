#!/data/data/com.termux/files/usr/bin/bash
# TASK 1 — Termux phone test for run18 ARM64 artifact.
# Usage: bash phone-test.sh /path/to/obscura-android-arm64-stealth-render.zip
set -euo pipefail
ZIP="${1:?Usage: phone-test.sh <artifact.zip>}"
DEST="$HOME/obscura"
mkdir -p "$DEST"
unzip -o "$ZIP" -d "$DEST"
cd "$DEST"
chmod +x obscura obscura-worker
export LD_LIBRARY_PATH="$DEST"
file obscura | grep -q "ARM aarch64"
echo "=== --help ==="
./obscura --help
echo "=== fetch (normal) ==="
./obscura fetch https://example.com --dump text
echo "=== fetch (stealth) ==="
./obscura --stealth fetch https://example.com --dump text
echo "=== screenshot ==="
./obscura --stealth fetch https://example.com --screenshot page.png
ls -lh page.png
echo "=== MCP HTTP (start in background, curl /mcp) ==="
./obscura --stealth mcp --http --host 127.0.0.1 --port 8080 >mcp.log 2>&1 &
PID=$!
sleep 3
curl -sS -i -X POST http://127.0.0.1:8080/mcp \
  -H 'Content-Type: application/json' \
  -d '{"jsonrpc":"2.0","id":1,"method":"tools/list","params":{}}' | head -20
echo "=== MCP tool call (navigate + markdown) ==="
curl -sS -X POST http://127.0.0.1:8080/mcp \
  -H 'Content-Type: application/json' \
  -d '{"jsonrpc":"2.0","id":2,"method":"tools/call","params":{"name":"browser_navigate","arguments":{"url":"https://example.com"}}}' | head -20
kill "$PID" 2>/dev/null || true
echo "TASK 1 test complete."
