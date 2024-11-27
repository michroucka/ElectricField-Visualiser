#!/bin/bash

echo "Running Java program..."

# Define the main class
MAIN_CLASS="Main"
LIB_DIR="lib"

# Check if any parameter is passed
if [ -z "$1" ]; then
  # Run without parameters (default route)
  java -cp "bin:$LIB_DIR/jfreechart-1.5.3.jar" "$MAIN_CLASS"
else
  # Run with the provided parameters
  java -cp "bin:$LIB_DIR/jfreechart-1.5.3.jar" "$MAIN_CLASS" "$@"
fi

if [ $? -ne 0 ]; then
  echo "Failed to run the program."
  exit 1
else
  echo "Program finished."
fi