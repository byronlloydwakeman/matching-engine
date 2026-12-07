# Matching Engine - An example of a low-latency, high-throughput java system

## First iteration and PoC

The underlying program is a simple matching engine which acts as
a 'market-maker', which takes orders (bids and asks) as well as order
cancellation requests.

Think of it like a shop where someone is willing to buy a stock for up to a certain price
e.g. bid 100, or willing to sell a stock to a minimum price, e.g. ask 100.
The price that is already in the order book is the price that the matching engine uses.
If we have:

- Exchange 1 - bid 100, quantity - 1
- Exchange 2 - ask 99, quantity - 1
  Then the match happens at price 100, exchange 1 buys 1 for 100, and exchange 2 sells 1 for 100.

## Simulating the Matching Engine in practice

The metrics are gathered using an event sink, a separate interface with data structures that don't add much latency
to the hotpath.

The main thread of the application uses a BlockingQueue of commands to simulate 'commands'
from various exchanges, e.g. CreateOrder, Cancel.

This queue is the scalable, and therefore high-throughput way of dealing with an unknown amount of requests reliably.

The matching engine itself is only run concurrently on one thread, this avoids complexity of working between threads.

### Producing realistic mock data

We have a 'CommandFactory' and a 'MockOrderGenerator' working together to produce
random 'command' data, the order creation and cancellations, and the MockOrderGeneration which is responsible
for the nature of the command data getting inserted into the queue (a real world situation is unlikely to have a
consistent stream of orders)

The duration of the generator, and the number of orders produced in a second can be configured.

There are four 'order producer' threads, each of which has their own CommandFactory and MockOrderGenerator, effectively
emulating a number of exchanges feeding data into the system.

### Results from the first PoC

The first PoC makes no attempt to implement low latency techniques, it is simply an OOP solution to a matching engine
program. The results can be seen below.

## Local Prometheus metrics

The simulation exposes Prometheus metrics on `http://127.0.0.1:9404/metrics` while it runs.
It reports JVM memory, garbage collection, threads and classes, as well as command production,
queue depth, queue wait and end-to-end command duration, trades, and accepted/rejected cancellations.
The timers report counts and durations in seconds; recording metrics adds overhead to the matching path.

Install Java 17+, Maven and a [Prometheus server](https://prometheus.io/download/) on the same machine.
From the project directory, start Prometheus with the included configuration:

```powershell
prometheus.exe --config.file=prometheus.yml --storage.tsdb.path=prometheus-data
```

In another terminal, run the simulation:

```powershell
mvn compile exec:java '-Dexec.mainClass=org.finance.Main'
```

Open `http://localhost:9090/targets` to check the scrape target and `http://localhost:9090/graph`
to query metrics such as `matching_engine_queue_depth`, `matching_engine_commands_produced_total`,
and `matching_engine_command_duration_seconds_count`. Prometheus scrapes once per second because
the producers run for only 10 seconds. The target becomes unavailable when the simulation exits;
previously scraped samples remain in Prometheus. The endpoint binds only to localhost, so the
included configuration assumes Prometheus runs on the host rather than in a container.

To change the application port, set the JVM property `matching.metrics.port` and update the
target in `prometheus.yml` to match.

### Grafana dashboard

Add the local Prometheus server (`http://localhost:9090`) as a Grafana data source. In Grafana,
choose **Dashboards > New > Import**, upload `grafana/matching-engine-dashboard.json`, and select
that data source. The dashboard shows command and event throughput, queue depth, latency, and JVM
health. It queries the `matching-engine` job from the included Prometheus configuration.

Rate and average-latency panels use a 5-second window intended for the configured 1-second scrape
interval. They need at least two samples, so very short runs or missed scrapes may leave gaps. If you
change the scrape interval, adjust the query windows accordingly. Select a time range containing the
simulation run to inspect its retained samples after it exits. Latency averages are calculated from
timer sums and counts; the maximum panels show Micrometer's rolling maximum, not a percentile or
an exact maximum over the selected time range. Percentiles cannot be derived from the currently
exported timers because histogram buckets are not enabled.
