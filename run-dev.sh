#!/bin/bash
# run-dev.sh — Build and run in one step (development mode)
# Requires Java 11+ (JRE is sufficient — no separate javac needed)

set -e
java Build.java
echo ""
echo "→ Starting server on http://localhost:8080 ..."
echo "   Press Ctrl+C to stop"
echo ""
java -jar out/jar/resume-generator.jar "$@"
