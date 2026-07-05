#!/bin/bash
# ============================================================
# build.sh – Compile and package MovieRecommendation
# Requirements: JDK 11+ on PATH
# Usage: chmod +x build.sh && ./build.sh
# ============================================================

set -e

SRC_DIR="src/main/java"
OUT_DIR="out"
JAR_NAME="MovieRecommendation.jar"
MAIN_CLASS="com.movierecommendation.gui.MainFrame"

echo "=== Cleaning output directory ==="
rm -rf "$OUT_DIR"
mkdir -p "$OUT_DIR"

echo "=== Compiling sources ==="
find "$SRC_DIR" -name "*.java" > sources.txt
javac -d "$OUT_DIR" -sourcepath "$SRC_DIR" @sources.txt
echo "Compilation successful."

echo "=== Creating JAR ==="
cat > manifest.txt << EOF
Main-Class: $MAIN_CLASS
EOF

jar cfm "$JAR_NAME" manifest.txt -C "$OUT_DIR" .
echo "JAR created: $JAR_NAME"

echo ""
echo "=== To run the application ==="
echo "   java -jar $JAR_NAME"
echo ""
echo "Make sure the 'data/' folder is in the SAME directory as the JAR:"
echo "   data/main_data.csv"
echo "   data/target_user.csv"
echo "   data/movies.csv"

rm -f sources.txt manifest.txt
