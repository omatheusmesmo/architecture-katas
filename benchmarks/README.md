# Benchmarks with Hyperfoil

We use [Hyperfoil](https://hyperfoil.io/) whenever a kata has explicit throughput, tail latency (p95/p99), elasticity, or resource-efficiency requirements — or when comparing **Quarkus** against another Java runtime (e.g., Vert.x, Helidon, plain JDK Virtual Threads).

## Running Benchmarks Locally

We ship a reusable JBang runner ([`HyperfoilRunner.java`](HyperfoilRunner.java)) powered by **Hyperfoil 0.30.0** (`LocalSimulationRunner`):

```bash
jbang benchmarks/HyperfoilRunner.java path/to/scenario.hf.yaml PORT=18080 BOOK_ID=<uuid>
```

- Resolves `${KEY}` / `${KEY:default}` placeholders for keys supplied on the CLI while preserving unmatched `${sessionVar}` placeholders for Hyperfoil session variables.
- Aggregates histograms per `(phase, metric)` and prints a Markdown table with `Mean`, `p50`, `p95`, `p99`, `Max` (in ms), `Req/s`, and `Errors` (including HTTP status validation failures).
- Exits with code `1` if any non-warmup phase records errors or zero responses.

## Guidelines

1. **Avoid coordinated omission:** prefer open-model phases (`constantRate`, `increasingRate`) when measuring tail latency.
2. **Always warm up first:** include a warmup phase before measuring on the JVM (JIT compilation).
3. **Record the environment:** JDK version, heap (`-Xmx`), GC, CPU/RAM, and exact command used.
4. **Compare apples to apples:** same payload, same contract, and same load profile.
