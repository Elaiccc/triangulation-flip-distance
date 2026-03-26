# Triangulation Flip Distance

BlueJ Java project for generating, visualizing, and comparing triangulations of convex `n`-gons, with edge-flip operations and BFS-based flip-distance solving.

## Overview

This project models triangulations of a convex polygon and studies how one triangulation can be transformed into another by flipping diagonals. It includes:

- a graphical BlueJ/ACM program for drawing two triangulations side by side,
- interactive edge flipping and history navigation,
- parsing from an encoded triangulation string,
- a console solver that computes flip distance using breadth-first search.

## Main Classes

- `TriangulationFlip.java`: main graphical application.
- `Triangulation.java`: graphical triangulation model and edge-flip logic.
- `ConsoleTriangulation.java`: non-graphical triangulation model for search.
- `ConsoleSolve.java`: BFS solver for exact flip distance.
- `ConsoleFlip.java`: console test harness for comparing solver behavior.
- `Node.java`, `Edge.java`, `Triangle.java`: geometric data structures.

## How It Works

Vertices of the polygon are placed on a circle. A triangulation is built by recursively splitting the polygon with valid diagonals until only triangles remain. Each triangulation is encoded as a tree/bracket-style representation, which is then converted into a binary-form state ID. The solver uses that encoded state to run breadth-first search over reachable triangulations and find the minimum number of flips needed to transform one triangulation into another.

When an internal edge is flipped, the program finds the two triangles that share that edge and replaces the diagonal with the other diagonal of the quadrilateral formed by those triangles.

## Running The Project

### In BlueJ

1. Open this folder as a BlueJ project.
2. Ensure `acm.jar` is available on the project classpath.
3. Run `TriangulationFlip`.

### From The Command Line

Compile the source files with `acm.jar` on the classpath, then run:

```bash
java -cp .:acm.jar TriangulationFlip
```

For the console solver:

```bash
java -cp .:acm.jar ConsoleSolve <n> <triangulation1> <triangulation2>
```

## Input Format

Triangulations can be read from a compact tree-style encoding that uses `a`, `(`, and `)`. The project converts that representation into an internal bracket/binary form for comparison and search.

## Notes

- This repository preserves the original BlueJ project structure.
- Generated `.class` files and local macOS artifacts are ignored in git.
