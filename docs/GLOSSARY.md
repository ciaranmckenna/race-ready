# Domain Glossary — Race Ready

Terms used across code, documentation, and agent instructions.

## Training Load Metrics

| Term | Definition | Source |
|------|-----------|--------|
| **Training Load** | The single number representing the physiological cost of one session. Taken from the first available source: Polar Cardio Load, then TRIMP computed from heart rate, then an RPE-based estimate. The source is recorded with each session. | Race Ready (derived) |
| **TRIMP** | Training Impulse. A Training Load source computed from duration × heart rate intensity. | Banister (1991) |
| **Daily Load** | The sum of Training Load across all sessions that started on one calendar day in the athlete's local time. A session is never split across midnight. A day with no sessions has a Daily Load of 0. | Race Ready (derived) |
| **Acute Load** | Sum of Daily Load over the acute window (default: 7 days), in weekly-load units. Represents recent training stress. | Hulin et al. (2014) |
| **Chronic Load** | Sum of Daily Load over the chronic window (default: 28 days) divided by the number of weeks in the window, in weekly-load units. Represents fitness / training capacity. | Hulin et al. (2014) |
| **ACWR** | Acute:Chronic Workload Ratio. `acuteLoad / chronicLoad`. A steady athlete scores about 1.0. Rounded half up to 2 decimal places, and the zones apply to the rounded value: 1.304 is 1.30 (Sweet Spot), 1.305 is 1.31 (Caution Zone). Undefined until 28 days have passed since the first recorded session. The primary injury-risk indicator. | Hulin et al. (2014) |
| **Undertrained** | ACWR below 0.8. The athlete is training less than they are conditioned for. | Blanch & Gabbett (2016) |
| **Sweet Spot** | ACWR from 0.8 up to and including 1.3. The athlete is progressing safely. | Blanch & Gabbett (2016) |
| **Caution Zone** | ACWR above 1.3 and below 1.5. Load is rising faster than conditioning. | Race Ready (derived) |
| **Danger Zone** | ACWR of 1.5 or above. The athlete has spiked training load relative to what they are conditioned for. Injury risk is elevated. | Blanch & Gabbett (2016) |
| **Training Monotony** | Mean Daily Load divided by its population standard deviation over the acute window (default: 7 days), with rest days counting as 0. High monotony (similar load every day) is associated with higher injury risk. Undefined when the standard deviation is 0, for example seven identical days. | Foster (1998) |
| **Strain** | Acute Load × Training Monotony. Shown as context beside the Injury-Risk Flag; it has no threshold of its own yet. | Foster (1998) |
| **Injury-Risk Flag** | Raised when ACWR is in the Danger Zone. | Race Ready (derived) |

## Recovery & Readiness

| Term | Definition | Source |
|------|-----------|--------|
| **Readiness Score** | A composite score (0–100) combining ACWR, Strain and Nightly Recharge. HRV and sleep quality are used only when Nightly Recharge is missing, because Nightly Recharge already contains them. In that case they split its weight equally and the score reports the fallback. Higher is better. Calculated each morning for a date from training load through the previous day, so that day's sessions are excluded, plus that morning's Nightly Recharge. ACWR is scored by zone (Sweet Spot highest). Strain is scored against the athlete's own last 28 days. Starting weights are Nightly Recharge 40%, ACWR 40%, Strain 20%. When an input is missing, the remaining inputs are reweighted to sum to 100% and the score reports which inputs it used. | Race Ready (derived) |
| **Nightly Recharge** | Polar's overnight recovery metric. Combines ANS (autonomic nervous system) recovery — HRV, breathing rate, heart rate — with sleep quality into a single score. | Polar |
| **HRV** | Heart Rate Variability. The variation in time between consecutive heartbeats. Higher HRV at rest generally indicates better recovery. | — |
| **ANS Recovery** | Autonomic Nervous System recovery. Measured during the first hours of sleep via HRV and breathing rate. Part of Nightly Recharge. | Polar |
| **Cardio Load** | Polar's measure of how much strain a training session puts on the cardiovascular system. The preferred Training Load source. It is not the same scale as TRIMP. | Polar |
| **RPE** | Rate of Perceived Exertion. A subjective 1–10 scale of how hard a session felt. The last-resort Training Load source when no heart rate data is available. | Borg (1982) |

## Wearable Integration

| Term | Definition |
|------|-----------|
| **External ID** | The unique identifier assigned to an exercise/session by the wearable provider (e.g. Polar exercise ID). Used for deduplication during sync. |
| **Sync** | The process of pulling new exercise data from the wearable provider's API and persisting it as `TrainingSession` entities. |
| **Deduplication** | Matching a synced session to a stored one by External ID, and updating the stored session instead of inserting a second copy. Sessions with no External ID, such as manual entries, are never deduplicated. |

## Software Factory

| Term | Definition | Source |
|------|-----------|--------|
| **Task** | A kind of work an agent performs (explore, implement, review, rework). | Pocock (2025) |
| **Trigger** | An event that starts a run (e.g. new ticket, PR opened, review requested). | Pocock (2025) |
| **Run** | A single execution of a task. A black box — takes an input, does the work, produces an output. | Pocock (2025) |
| **Runner** | A disposable machine that executes a run (CI runner, MicroVM, local terminal via herdr). | Pocock (2025) |
| **Brake** | A quality gate. Three types: automated checks (deterministic), automated review (cold-read agent), human review (findings become new checks). | Pocock (2025) |
