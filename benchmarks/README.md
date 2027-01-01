# Benchmarks with Hyperfoil

We use [Hyperfoil](https://hyperfoil.io/) whenever a kata has explicit throughput, tail latency (p95/p99), elasticity, or resource-efficiency requirements — or when comparing **Quarkus** against another Java runtime (e.g., Vert.x, Helidon, plain JDK Virtual Threads).

## Guidelines

1. **Avoid coordinated omission:** prefer open-model phases (`constantRate`, `increasingRate`) when measuring tail latency.
2. **Always warm up first:** include a warmup phase before measuring on the JVM (JIT compilation).
3. **Record the environment:** JDK version, heap (`-Xmx`), GC, CPU/RAM, and exact command used.
4. **Compare apples to apples:** same payload, same contract, and same load profile.
