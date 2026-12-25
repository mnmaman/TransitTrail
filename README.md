# TransitTrail: Regional Bus Route Planner (EEI4365)

Java CLI route planner using custom data structures (no built-in Java collections).

## Rules
- Parameter `R` sets the home stop, closed roads, and congestion rules at load time
- Original `stops.csv` and `roads.csv` are not edited

## Run
```bash
mkdir -p out && javac -d out src/*.java
java -cp out Main
java -cp out BenchmarkRunner
Rscript r/regional_bus_route_planner.R
```