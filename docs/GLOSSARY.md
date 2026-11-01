# Domain Glossary — Race Ready

Terms used across code, documentation, and agent instructions.

## Training Load Metrics

| Term | Definition | Source |
|------|-----------|--------|
| **TRIMP** | Training Impulse. A single number representing the physiological cost of a session. Computed from duration × intensity (heart rate zones or RPE). | Banister (1991) |
| **Acute Load** | Sum of daily TRIMP over the acute window (default: 7 days). Represents recent training stress. | Hulin et al. (2014) |
| **Chronic Load** | Rolling average of daily TRIMP over the chronic window (default: 28 days). Represents fitness / training capacity. | Hulin et al. (2014) |
| **ACWR** | Acute:Chronic Workload Ratio. `acuteLoad / chronicLoad`. The primary injury-risk indicator. | Hulin et al. (2014) |
| **Sweet Spot** | ACWR between 0.8 and 1.3. The athlete is progressing safely. | Blanch & Gabbett (2016) |
| **Danger Zone** | ACWR above 1.5. The athlete has spiked training load relative to what they are conditioned for. Injury risk is elevated. | Blanch & Gabbett (2016) |
| **Training Monotony** | Standard deviation of daily load over a window. Low monotony (varied session types and loads) is associated with lower injury risk. | Foster (1998) |
| **Strain** | Weekly load × monotony. A combined indicator — high strain with high ACWR signals elevated injury risk. | Foster (1998) |

## Recovery & Readiness

| Term | Definition | Source |
|------|-----------|--------|
| **Readiness Score** | A composite score (0–100) combining ACWR, strain, HRV, sleep quality, and Nightly Recharge. Higher is better. | Race Ready (derived) |
| **Nightly Recharge** | Polar's overnight recovery metric. Combines ANS (autonomic nervous system) recovery — HRV, breathing rate, heart rate — with sleep quality into a single score. | Polar |
| **HRV** | Heart Rate Variability. The variation in time between consecutive heartbeats. Higher HRV at rest generally indicates better recovery. | — |
| **ANS Recovery** | Autonomic Nervous System recovery. Measured during the first hours of sleep via HRV and breathing rate. Part of Nightly Recharge. | Polar |
| **Cardio Load** | Polar's measure of how much strain a training session puts on the cardiovascular system. Equivalent to TRIMP for our purposes. | Polar |
| **RPE** | Rate of Perceived Exertion. A subjective 1–10 scale of how hard a session felt. Used as a fallback when no heart rate data is available. | Borg (1982) |

## Wearable Integration

| Term | Definition |
|------|-----------|
| **External ID** | The unique identifier assigned to an exercise/session by the wearable provider (e.g. Polar exercise ID). Used for deduplication during sync. |
| **Sync** | The process of pulling new exercise data from the wearable provider's API and persisting it as `TrainingSession` entities. |
| **Deduplication** | Checking `externalId` before inserting to avoid storing the same session twice. |

## Software Factory

| Term | Definition | Source |
|------|-----------|--------|
| **Task** | A kind of work an agent performs (explore, implement, review, rework). | Pocock (2025) |
| **Trigger** | An event that starts a run (e.g. new ticket, PR opened, review requested). | Pocock (2025) |
| **Run** | A single execution of a task. A black box — takes an input, does the work, produces an output. | Pocock (2025) |
| **Runner** | A disposable machine that executes a run (CI runner, MicroVM, local terminal via herdr). | Pocock (2025) |
| **Brake** | A quality gate. Three types: automated checks (deterministic), automated review (cold-read agent), human review (findings become new checks). | Pocock (2025) |
