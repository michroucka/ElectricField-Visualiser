#!/bin/bash

echo "Building Java project..."

SRC_DIR="src"
BIN_DIR="bin"
LIB_DIR="lib"

# Create bin directory if it doesn't exist
if [ ! -d "$BIN_DIR" ]; then
  mkdir "$BIN_DIR"
fi

# Compile the Java files with JFreeChart
javac -cp "$LIB_DIR/jfreechart-1.5.3.jar" -d "$BIN_DIR" "$SRC_DIR"/*.java

if [ $? -ne 0 ]; then
  echo "Build failed."
  exit 1
else
  echo "Build successful."
fi