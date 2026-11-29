# Accept mixed Training Load sources without conversion

Each session's Training Load comes from the first available source: Polar Cardio Load, then TRIMP computed from heart rate, then an RPE-based estimate. These sources are on different scales, so one ACWR window can mix them when the watch misses sessions. We accept that, convert nothing, and record the source on every session, so conversion or per-source reporting can be added later without losing information.

## Considered Options

- **One source for the whole history:** rejected, because a single missed recording would drop the session from the load entirely and hide a spike.
- **Convert every source to a common scale:** rejected for now. There is no validated conversion, and a wrong one would look authoritative.
