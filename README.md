# Highway Traffic Simulation

A Java discrete-event simulation of traffic flowing through a 207-cell road
network with on-ramps, off-ramps, two-lane segments, and three-way
junctions. Cars and buses arrive following a Poisson process, are routed
randomly through the topology, and propagate cell-by-cell. Originally built
as my CMIS202 class project; returned to it later, did a thorough code
review, and fixed correctness bugs that had silently invalidated the
original results.

## Tech

- Java (JDK 8+)
- No external dependencies

## Build and run

```bash
cd src
javac *.java
java Main
```

`Main.java` runs a single replication with `lambda=1`, `serviceTime=1`,
`toll=1.0`, `duration=100`.

## Configuring a run

`Simulation` has two constructors:

```java
new Simulation(int lambda, double serviceTime, double toll);
new Simulation(int lambda, double serviceTime, double toll, long seed);
```

The seeded version makes runs reproducible. Without a seed, the default is
`0L`, so `Main` is deterministic out of the box. Multiple `Simulation`
instances can run back-to-back without cross-contamination — every
instance owns its own seeded `Random`.

## Sample output

Default `Main` config:

```
Simulation is over
Vehicles served: 59
Vehicles created: 107
Passengers carried by car: 78
Passengers carried by Bus: 409
```

`served < created` because some vehicles are still in the road network at
the end of the duration window. The `toll` parameter shifts the car/bus
mode share — at `toll=0` every vehicle is a car, at `toll=5` buses
dominate. Toll sweep at `seed=0`:

| toll | Cars created | Car passengers | Bus passengers |
|-----:|-------------:|---------------:|---------------:|
| 0.0  | 107          | 165            |   0            |
| 1.0  | 107          |  78            | 409            |
| 5.0  | 107          |  33            | 664            |

## Project layout

```
.
├── src/                       Java sources (compile + run from here)
│   ├── Main.java              entry point
│   ├── Simulation.java        event loop: arrivals vs. end-of-service, routing, stats
│   ├── ArrivalProcess.java    Poisson arrivals, delegates vehicle creation to VehicleMaker
│   ├── VehicleMaker.java      weighted random Car-vs-Bus pick, toll-sensitive
│   ├── NewRoad.java           single-cell queue with an end-of-service clock
│   ├── NewRouting.java        207-cell topology: on-ramps, off-ramps, lane changes
│   ├── Vehicle.java / Car.java / Bus.java
│   ├── RandomDistribution.java
│   └── ExponentialDistribution.java
└── README.md
```

## Iteration history

The first version, submitted for CMIS202, "ran" — it produced numbers — but
several of those numbers were silently wrong. After taking the honors-track
follow-up I came back to do a structured code review, and the bugs I found
explain a lot of what had looked off in the original results.

**Critical correctness bugs (now fixed):**

- **Lost vehicles on full queues.** `NewRoad.enqueue` returned `false` on
  capacity overflow, but no caller checked the return value — back-pressure
  was being silently dropped instead of held upstream. Now the event loop
  peeks `hasRoom()` before moving and uses `delayService()` to keep a
  vehicle in place when its destination is full.
- **Stale end-of-service clocks.** When a vehicle entered an empty cell,
  the cell's `endServiceTime` was whatever it had last been, often far in
  the past, causing the event loop to fire it immediately. `enqueue` now
  re-anchors `endServiceTime = currentTime + serviceTime` on entry into an
  empty cell.
- **Doubled arrival rate.** Each arrival event called `getVehicle()` twice,
  advancing the inter-arrival sample twice and silently doubling λ.
  Collapsed to one call per event.
- **Buses literally never spawned.** `chooseVehicle()` computed
  `chance = value / toll` with `value = 100` and the default `toll = 1`,
  giving `chance = 100`. The comparison `person < chance` (where
  `person ∈ [0, 99]`) was therefore always true and the maker only ever
  produced cars. Replaced with `chance = value / (1 + toll)`, which is
  smooth, non-singular at `toll = 0`, and gives the expected toll-sweep
  behavior.

**Structural cleanup:**

- Removed all static mutable state (`Toll`, `currentTime`, `counter` were
  globals); every `Simulation` now owns its own seeded `Random`, time
  cursor, and vehicle counter, so back-to-back runs don't contaminate
  each other.
- Replaced two pre-allocated `1,000,000`-element arrays
  (`MasterList`, `ListOfServiceTimes`) with a single `ArrayList<Vehicle>`.
  `stats()` no longer scans a million slots to count served vehicles.
- Collapsed `NewRouting.nextQueue` from a 4-level if/else chain of bare
  magic numbers (`14, 44, 51, -49, 99, 149, 164, 194, 205, 207, ...`) into
  two `Map.of` lookups (three-way junctions, on-ramp destinations) plus
  named constants `LANE_FORWARD`, `LANE_CHANGE_FWD`, `LANE_CHANGE_BACK`.
- Replaced passenger-count-based Car/Bus discrimination
  (`getAmountOfPeople() <= Car.getMaxPeople()`) with `instanceof` checks.
  The old version happened to land correctly on the boundary today but
  would silently miscount if `Car.maxPeople` ever changed.
- Renamed `Vehicles` → `Vehicle`, lowercased PascalCase fields, deleted
  commented-out `Road.java` / `Routing.java` and ad-hoc `unitTest()`
  println methods.

**Behavioral verification of the fixes:**

- `Bus passengers` is non-zero for the first time (was always `0`).
- The toll sweep table above shows the expected monotonic mode-share
  shift; the original code couldn't have produced it.
- Two back-to-back runs with the same seed produce byte-identical output,
  proving the per-instance RNG isolates simulations.

## My contribution

Solo project. Wrote the original CMIS202 simulation; returned to it after
the honors-track follow-up and did the code review and refactor described
above.

## Lessons learned

- **Silent failures are the worst kind.** Three of the four critical bugs
  didn't crash anything — they just produced numbers that looked
  plausible. The original sim was running at double its intended arrival
  rate with zero buses, and I didn't notice because the totals were in
  the right ballpark. When results look "fine," check whether they're
  suspiciously clean (smooth distributions, no edge cases) before
  trusting them.
- **Static state is a trap.** It made the original `Simulation`
  impossible to compose or test in isolation, because every constructor
  silently reset shared globals. Threading the RNG seed and toll through
  constructors cost about twenty lines of plumbing and bought
  reproducibility, parallel runs, and a path to unit tests.
- **Magic numbers compound.** The original `nextQueue` was a four-level
  if/else of bare integers. Once I extracted them into `Map.of` lookups
  and named constants for the lane-change deltas, the road topology
  became readable for the first time.
- **Coming back to your own code is humbling.** I genuinely could not
  remember why several routing branches were structured the way they
  were. Strong argument for naming things well the first time.

## Ideas to extend

- Move ad-hoc smoke tests into JUnit so CI can run them.
- Make `NewRoad` capacity configurable per cell, then revisit issue #3
  (slot-0 overwrite) which only matters at capacity > 1.
- Replace the hard-coded 207-cell topology with a config-loaded graph so
  alternate road networks can be swept without code changes.
- Add a CLI front-end to sweep `(lambda, toll, seed)` triples and emit a
  CSV of summary stats.
