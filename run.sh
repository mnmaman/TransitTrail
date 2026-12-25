mkdir -p out && javac -d out src/*.java
java -cp out Main
java -cp out BenchmarkRunner
Rscript r/regional_bus_route_planner.R
