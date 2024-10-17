#!/bin/bash

echo "Building Java project..."

SRC_DIR="src"
BIN_DIR="bin"

# Create bin directory if it doesn't exist
if [ ! -d "$BIN_DIR" ]; then
  mkdir "$BIN_DIR"
fi

# Compile the Java files
javac -d "$BIN_DIR" "$SRC_DIR"/*.java

if [ $? -ne 0 ]; then
  echo "Build failed."
  exit 1
else
  echo "Build successful."
fi