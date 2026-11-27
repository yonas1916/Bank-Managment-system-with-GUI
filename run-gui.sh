#!/usr/bin/env bash
# Quick launcher for VaultBank GUI
set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

mkdir -p out/production/BankManagementSystem
javac -d out/production/BankManagementSystem $(find src -name "*.java")

echo "Starting VaultBank GUI..."
java -cp out/production/BankManagementSystem Main
