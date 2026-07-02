#!/usr/bin/env sh
set -e

if git diff --cached --name-only | grep -E '^(.env|.*\/\.env)$'; then
  echo "ERROR: Attempting to commit .env file. Abort."
  exit 1
fi

if git diff --cached | grep -E 'sk-[a-zA-Z0-9]{20,}'; then
  echo "ERROR: Possible API key detected in staged changes. Abort."
  exit 1
fi

echo "Secret scan passed."
