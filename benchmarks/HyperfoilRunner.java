///usr/bin/env jbang "$0" "$@" ; exit $?
//JAVA 25
//DEPS io.hyperfoil:hyperfoil-core:0.30.0
//DEPS io.hyperfoil:hyperfoil-http:0.30.0

import io.hyperfoil.api.config.Benchmark;
import io.hyperfoil.api.config.BenchmarkData;
import io.hyperfoil.api.statistics.StatisticsSnapshot;
import io.hyperfoil.api.statistics.StatisticsSummary;
import io.hyperfoil.core.impl.LocalSimulationRunner;
import io.hyperfoil.core.parser.BenchmarkParser;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class HyperfoilRunner {

    private static final double[] PERCENTILES = {50.0, 95.0, 99.0};

    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.err.println("Usage: jbang benchmarks/HyperfoilRunner.java <benchmark.hf.yaml> [KEY=VALUE ...]");
            System.exit(2);
        }

        Path yamlPath = Path.of(args[0]);
        Map<String, String> params = new HashMap<>();
        for (int i = 1; i < args.length; i++) {
            int eq = args[i].indexOf('=');
            if (eq < 1) {
                throw new IllegalArgumentException("Expected KEY=VALUE parameter, got: " + args[i]);
            }
            params.put(args[i].substring(0, eq), args[i].substring(eq + 1));
        }

        String rawYaml = Files.readString(yamlPath, StandardCharsets.UTF_8);
        Pattern placeholder = Pattern.compile("\\$\\{([A-Za-z0-9_.-]+)(?::([^}]*))?}");
        Matcher matcher = placeholder.matcher(rawYaml);
        StringBuilder resolvedYaml = new StringBuilder();
        while (matcher.find()) {
            String key = matcher.group(1);
            String defaultValue = matcher.group(2);
            if (params.containsKey(key)) {
                matcher.appendReplacement(resolvedYaml, Matcher.quoteReplacement(params.get(key)));
            } else if (defaultValue != null) {
                matcher.appendReplacement(resolvedYaml, Matcher.quoteReplacement(defaultValue));
            } else {
                matcher.appendReplacement(resolvedYaml, Matcher.quoteReplacement(matcher.group(0)));
            }
        }
        matcher.appendTail(resolvedYaml);

        Benchmark benchmark;
        try (InputStream in = new ByteArrayInputStream(resolvedYaml.toString().getBytes(StandardCharsets.UTF_8))) {
            benchmark = BenchmarkParser.instance().buildBenchmark(in, BenchmarkData.EMPTY, params);
        }

        Set<String> warmupPhases = ConcurrentHashMap.newKeySet();
        benchmark.phases().stream()
                .filter(p -> p.isWarmup)
                .forEach(p -> warmupPhases.add(p.name));

        Map<String, StatisticsSnapshot> aggregated = new ConcurrentHashMap<>();
        new LocalSimulationRunner(benchmark, (phase, stepId, metric, snapshot, countDown) -> {
            if (!snapshot.isEmpty()) {
                String key = phase.name + "::" + metric;
                aggregated.compute(key, (k, existing) -> {
                    if (existing == null) {
                        return snapshot.clone();
                    }
                    existing.add(snapshot);
                    return existing;
                });
            }
            if (countDown != null) {
                countDown.countDown();
            }
        }, null, null).run();

        System.out.println();
        System.out.println("### Benchmark: `" + benchmark.name() + "`");
        System.out.println();
        System.out.println("| Phase | Metric | Requests | Responses | Errors | Req/s | Mean (ms) | p50 (ms) | p95 (ms) | p99 (ms) | Max (ms) |");
        System.out.println("|-------|--------|----------|-----------|--------|-------|-----------|----------|----------|----------|----------|");

        boolean failed = false;
        var entries = aggregated.entrySet().stream()
                .sorted(Comparator.comparing(Map.Entry::getKey))
                .toList();

        for (var entry : entries) {
            String[] parts = entry.getKey().split("::", 2);
            String phaseName = parts[0];
            String metric = parts[1];
            StatisticsSnapshot snapshot = entry.getValue();
            StatisticsSummary summary = snapshot.summary(PERCENTILES);
            double durationSec = Math.max(0.001, (summary.endTime - summary.startTime) / 1000.0);
            double rps = summary.responseCount / durationSec;
            long errors = snapshot.errors() + snapshot.invalid;

            System.out.printf(
                    "| %s | %s | %d | %d | %d | %.1f | %.2f | %.2f | %.2f | %.2f | %.2f |%n",
                    phaseName,
                    metric,
                    summary.requestCount,
                    summary.responseCount,
                    errors,
                    rps,
                    toMs(summary.meanResponseTime),
                    toMs(summary.percentileResponseTime.getOrDefault(50.0, 0L)),
                    toMs(summary.percentileResponseTime.getOrDefault(95.0, 0L)),
                    toMs(summary.percentileResponseTime.getOrDefault(99.0, 0L)),
                    toMs(summary.maxResponseTime)
            );

            if (!warmupPhases.contains(phaseName) && (errors > 0 || summary.responseCount == 0)) {
                failed = true;
            }
        }

        if (failed) {
            System.err.println("Benchmark failed: errors or zero responses detected in non-warmup phase.");
            System.exit(1);
        }
    }

    private static double toMs(long nanos) {
        return nanos / 1_000_000.0;
    }
}
