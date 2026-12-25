# Final plotting script for Regional Bus Route Planner benchmark results.
# Plots measured Dijkstra runtimes against scaled O((V + E) * log2(V)) theory.

graphics.off()

csv_candidates <- c(
  "benchmark_results.csv",
  "../java/benchmark_results.csv",
  "../benchmark_results.csv",
  "r/benchmark_results.csv"
)

existing_csvs <- csv_candidates[file.exists(csv_candidates)]
if (length(existing_csvs) == 0) {
  stop("Could not find benchmark_results.csv. Current working directory: ", getwd())
}
csv_path <- existing_csvs[1]

bench <- read.csv(csv_path, stringsAsFactors = FALSE)

required_cols <- c("V", "E", "avg_time_ms", "v_plus_e_log2_v")
missing_cols <- setdiff(required_cols, names(bench))
if (length(missing_cols) > 0) {
  stop("Missing expected columns in CSV: ", paste(missing_cols, collapse = ", "))
}

bench$V <- as.numeric(bench$V)
bench$E <- as.numeric(bench$E)
bench$avg_time_ms <- as.numeric(bench$avg_time_ms)
bench$v_plus_e_log2_v <- as.numeric(bench$v_plus_e_log2_v)

valid <- is.finite(bench$V) &
  is.finite(bench$E) &
  is.finite(bench$avg_time_ms) &
  is.finite(bench$v_plus_e_log2_v)

bench <- bench[valid, , drop = FALSE]
if (nrow(bench) == 0) {
  stop("No finite rows available to plot in ", csv_path)
}

bench <- bench[order(bench$V), , drop = FALSE]

max_theory <- max(bench$v_plus_e_log2_v, na.rm = TRUE)
max_time <- max(bench$avg_time_ms, na.rm = TRUE)
scale_factor <- if (is.finite(max_theory) && max_theory > 0) max_time / max_theory else 1
bench$expected_scaled_ms <- bench$v_plus_e_log2_v * scale_factor

print(
  bench[, c("V", "E", "avg_time_ms", "v_plus_e_log2_v", "expected_scaled_ms")],
  row.names = FALSE
)

wd_norm <- normalizePath(getwd(), mustWork = TRUE)
csv_dir <- dirname(normalizePath(csv_path, mustWork = TRUE))

r_out_dir <- if (basename(wd_norm) == "r") {
  wd_norm
} else if (dir.exists("r")) {
  normalizePath("r", mustWork = TRUE)
} else if (basename(csv_dir) == "java" && dir.exists(file.path(dirname(csv_dir), "r"))) {
  normalizePath(file.path(dirname(csv_dir), "r"), mustWork = TRUE)
} else {
  csv_dir
}

dir.create(r_out_dir, recursive = TRUE, showWarnings = FALSE)
out_png <- file.path(r_out_dir, "dijkstra_benchmark.png")

if (file.exists(out_png)) {
  unlink(out_png)
}

caps <- capabilities()
png_type <- if (isTRUE(caps[["cairo"]])) "cairo" else NULL

if (is.null(png_type)) {
  png(filename = out_png, width = 1040, height = 640, res = 120)
} else {
  png(filename = out_png, width = 1040, height = 640, res = 120, type = png_type)
}

device_opened <- TRUE
on.exit({
  if (device_opened && dev.cur() > 1) {
    dev.off()
  }
}, add = TRUE)

y_max <- max(c(bench$avg_time_ms, bench$expected_scaled_ms), na.rm = TRUE)
y_top <- if (is.finite(y_max) && y_max > 0) y_max * 1.22 else 1

par(mar = c(5.2, 5.6, 4.2, 2.4) + 0.1)

plot(
  x = bench$V,
  y = bench$avg_time_ms,
  type = "b",
  pch = 19,
  lwd = 2.2,
  col = "#1b4f72",
  ylim = c(0, y_top),
  xlab = "Number of Stops (V)",
  ylab = "Time (ms, theory scaled to peak)",
  main = "Dijkstra Benchmark: Measured vs. Scaled O((V + E) log2 V)"
)

grid(col = "lightgray", lty = "dotted")

lines(
  x = bench$V,
  y = bench$expected_scaled_ms,
  type = "b",
  pch = 1,
  lty = 2,
  lwd = 2.2,
  col = "#b03a2e"
)

points(
  x = bench$V,
  y = bench$avg_time_ms,
  pch = 19,
  col = "#1b4f72"
)

label_pos <- rep(3, nrow(bench))
label_offset <- rep(0.65, nrow(bench))
if (nrow(bench) >= 3) {
  label_pos[nrow(bench) - 1] <- 4
  label_offset[nrow(bench) - 1] <- 0.5
}

text(
  x = bench$V,
  y = bench$avg_time_ms,
  labels = sprintf("%.2f ms", bench$avg_time_ms),
  pos = label_pos,
  offset = label_offset,
  cex = 0.85,
  col = "#1b4f72",
  xpd = NA
)

legend(
  "bottomright",
  inset = c(0.02, 0.04),
  legend = c("Measured Avg Time (ms)", "Scaled (V + E) log2(V)"),
  col = c("#1b4f72", "#b03a2e"),
  pch = c(19, 1),
  lty = c(1, 2),
  lwd = 2.2,
  bg = "white",
  box.col = "#cccccc"
)

dev.off()
device_opened <- FALSE

info <- file.info(out_png)
out_png_resolved <- normalizePath(out_png, mustWork = FALSE)
message("Saved plot to: ", out_png_resolved, " (size: ", info$size, " bytes)")
