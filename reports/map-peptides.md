# Refinement map: peptides

The map took 108 ms, with prohibitions set to all. Every relationship below is proven by the tableau, or shown by one of the tableau's sketches. Anything else is reported as not settled.

Closing: 120 questions tried to close collections, 80 ended in a checked example, 40 did not, 11 members were added, 0 stopped at a cap, 74 ms. Failures: 40 x the evaluator could not decide something about the example.

## Assay

Assay has 1 refinement. There are no pairs to compare.

### Hierarchy

- CompletedAssay

### Pairs

There are no pairs to compare.

### Diagram

```mermaid
graph TD
  CompletedAssay["CompletedAssay"]
```

## LabExperiment

LabExperiment has 1 refinement. There are no pairs to compare.

### Hierarchy

- HitExperiment

### Pairs

There are no pairs to compare.

### Diagram

```mermaid
graph TD
  HitExperiment["HitExperiment"]
```

## Peptide

Peptide has 4 refinements. 6 pairs are not settled.

### Hierarchy

- LabValidated
- GreenhouseValidated
- Deprioritized
- FieldValidated

### Pairs

| A | B | relationship | evidence |
|---|---|---|---|
| LabValidated | GreenhouseValidated | Not settled: whether LabValidated and GreenhouseValidated can overlap is not settled; whether LabValidated is always a GreenhouseValidated is not settled; GreenhouseValidated can be outside LabValidated, as shown; a record can be in neither, as shown. | Not settled, LabValidated and GreenhouseValidated together: no clash found, but the tableau did not reason about: a GreenhouseResult.trial.peptide == this; a LabExperiment of this.completedReplicates (= count(#1 Assay related to a LabExperiment of this by Assay.experiment where #1 is CompletedAssay (which means: at least 1 of #2...<br>Not settled, LabValidated outside GreenhouseValidated: no clash found, but the tableau did not reason about: a LabExperiment of this.completedReplicates (= count(#1 Assay related to a LabExperiment of this by Assay.experiment where #1 is CompletedAssay (which means: at least 1 of #2 AssayReading related to #1 by AssayReading...<br>Shown possible, GreenhouseValidated outside LabValidated: a checked example of 3 records (Peptide, GreenhouseResult, GreenhouseTrial)<br>Shown possible, outside both: a checked example of 1 record (Peptide)<br>Example, GreenhouseValidated outside LabValidated: #0 Peptide (this): code="text 1", sequence="text 2"; #1 GreenhouseResult (a GreenhouseResult): efficacy=0, effective=true, recordedOn=2024-10-04T00:00, trial=#2; #2 GreenhouseTrial (a GreenhouseResult.trial): requestKey="text 3", approvedOn=2024-10-04T00:00, peptide=#0 |
| LabValidated | Deprioritized | Not settled: whether LabValidated and Deprioritized can overlap is not settled; whether LabValidated is always a Deprioritized is not settled; whether Deprioritized is always a LabValidated is not settled; a record can be in neither, as shown. | Not settled, LabValidated and Deprioritized together: no clash found, but the tableau did not reason about: a LabExperiment of this.completedReplicates (= count(#1 Assay related to a LabExperiment of this by Assay.experiment where #1 is CompletedAssay (which means: at least 1 of #2 AssayReading related to #1 by AssayReading...<br>Not settled, LabValidated outside Deprioritized: no clash found, but the tableau did not reason about: a LabExperiment of this.completedReplicates (= count(#1 Assay related to a LabExperiment of this by Assay.experiment where #1 is CompletedAssay (which means: at least 1 of #2 AssayReading related to #1 by AssayReading...<br>Not settled, Deprioritized outside LabValidated: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by a GreenhouseTrial of this in GreenhouseTrial.treatedPlots) >= (a GreenhouseTrial of this.protocol).plotsPerArm; count(#1 GreenhousePlot held by a GreenhouseTrial of this in GreenhouseTr...<br>Shown possible, outside both: a checked example of 1 record (Peptide)<br>Example, outside both: #0 Peptide (this): code="text 1", sequence="text 2" |
| LabValidated | FieldValidated | Not settled: whether LabValidated and FieldValidated can overlap is not settled; whether LabValidated is always a FieldValidated is not settled; whether FieldValidated is always a LabValidated is not settled; a record can be in neither, as shown. | Not settled, LabValidated and FieldValidated together: no clash found, but the tableau did not reason about: a LabExperiment of this.completedReplicates (= count(#1 Assay related to a LabExperiment of this by Assay.experiment where #1 is CompletedAssay (which means: at least 1 of #2 AssayReading related to #1 by AssayReading...<br>Not settled, LabValidated outside FieldValidated: no clash found, but the tableau did not reason about: a LabExperiment of this.completedReplicates (= count(#1 Assay related to a LabExperiment of this by Assay.experiment where #1 is CompletedAssay (which means: at least 1 of #2 AssayReading related to #1 by AssayReading...<br>Not settled, FieldValidated outside LabValidated: no clash found, but the tableau did not reason about: (a FieldTrial of this).yieldGain (derived) >= (a FieldTrial of this.protocol).yieldGainThreshold<br>Shown possible, outside both: a checked example of 1 record (Peptide)<br>Example, outside both: #0 Peptide (this): code="text 1", sequence="text 2" |
| GreenhouseValidated | Deprioritized | Not settled: whether GreenhouseValidated and Deprioritized can overlap is not settled; GreenhouseValidated can be outside Deprioritized, as shown; whether Deprioritized is always a GreenhouseValidated is not settled; a record can be in neither, as shown. | Not settled, GreenhouseValidated and Deprioritized together: no clash found, but the tableau did not reason about: a GreenhouseResult.trial.peptide == this; count(#1 GreenhousePlot held by a GreenhouseTrial of this in GreenhouseTrial.treatedPlots) >= (a GreenhouseTrial of this.protocol).plotsPerArm; count(#1 GreenhousePlot held by...<br>Shown possible, GreenhouseValidated outside Deprioritized: a checked example of 3 records (Peptide, GreenhouseResult, GreenhouseTrial)<br>Not settled, Deprioritized outside GreenhouseValidated: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by a GreenhouseTrial of this in GreenhouseTrial.treatedPlots) >= (a GreenhouseTrial of this.protocol).plotsPerArm; count(#1 GreenhousePlot held by a GreenhouseTrial of this in GreenhouseTr...<br>Shown possible, outside both: a checked example of 1 record (Peptide)<br>Example, GreenhouseValidated outside Deprioritized: #0 Peptide (this): code="text 1", sequence="text 2"; #1 GreenhouseResult (a GreenhouseResult): efficacy=0, effective=true, recordedOn=2024-10-04T00:00, trial=#2; #2 GreenhouseTrial (a GreenhouseResult.trial): requestKey="text 3", approvedOn=2024-10-04T00:00, peptide=#0 |
| GreenhouseValidated | FieldValidated | Not settled: whether GreenhouseValidated and FieldValidated can overlap is not settled; GreenhouseValidated can be outside FieldValidated, as shown; whether FieldValidated is always a GreenhouseValidated is not settled; a record can be in neither, as shown. | Not settled, GreenhouseValidated and FieldValidated together: no clash found, but the tableau did not reason about: a GreenhouseResult.trial.peptide == this; (a FieldTrial of this).yieldGain (derived) >= (a FieldTrial of this.protocol).yieldGainThreshold<br>Shown possible, GreenhouseValidated outside FieldValidated: a checked example of 3 records (Peptide, GreenhouseResult, GreenhouseTrial)<br>Not settled, FieldValidated outside GreenhouseValidated: no clash found, but the tableau did not reason about: (a FieldTrial of this).yieldGain (derived) >= (a FieldTrial of this.protocol).yieldGainThreshold<br>Shown possible, outside both: a checked example of 1 record (Peptide)<br>Example, GreenhouseValidated outside FieldValidated: #0 Peptide (this): code="text 1", sequence="text 2"; #1 GreenhouseResult (a GreenhouseResult): efficacy=0, effective=true, recordedOn=2024-10-04T00:00, trial=#2; #2 GreenhouseTrial (a GreenhouseResult.trial): requestKey="text 3", approvedOn=2024-10-04T00:00, peptide=#0 |
| Deprioritized | FieldValidated | Not settled: whether Deprioritized and FieldValidated can overlap is not settled; whether Deprioritized is always a FieldValidated is not settled; whether FieldValidated is always a Deprioritized is not settled; a record can be in neither, as shown. | Not settled, Deprioritized and FieldValidated together: no clash found, but the tableau did not reason about: (a FieldTrial of this).yieldGain (derived) >= (a FieldTrial of this.protocol).yieldGainThreshold; count(#1 GreenhousePlot held by a GreenhouseTrial of this in GreenhouseTrial.treatedPlots) >= (a GreenhouseTrial of thi...<br>Not settled, Deprioritized outside FieldValidated: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by a GreenhouseTrial of this in GreenhouseTrial.treatedPlots) >= (a GreenhouseTrial of this.protocol).plotsPerArm; count(#1 GreenhousePlot held by a GreenhouseTrial of this in GreenhouseTr...<br>Not settled, FieldValidated outside Deprioritized: no clash found, but the tableau did not reason about: (a FieldTrial of this).yieldGain (derived) >= (a FieldTrial of this.protocol).yieldGainThreshold<br>Shown possible, outside both: a checked example of 1 record (Peptide)<br>Example, outside both: #0 Peptide (this): code="text 1", sequence="text 2" |

### Diagram

```mermaid
graph TD
  LabValidated["LabValidated"]
  GreenhouseValidated["GreenhouseValidated"]
  Deprioritized["Deprioritized"]
  FieldValidated["FieldValidated"]
```

## RequestGreenhouseTrial

RequestGreenhouseTrial has 2 refinements. 1 pair splits the RequestGreenhouseTrial records between them.

### Hierarchy

- ApprovedGreenhouseRequest
- RefusedGreenhouseRequest

### Pairs

| A | B | relationship | evidence |
|---|---|---|---|
| ApprovedGreenhouseRequest | RefusedGreenhouseRequest | ApprovedGreenhouseRequest and RefusedGreenhouseRequest split the records between them: every record is in exactly one of the two. | Proven impossible, ApprovedGreenhouseRequest and RefusedGreenhouseRequest together: a LabExperiment of this.peptide.pathogen == this.pathogen must hold (from part 1, through the definition of ApprovedGreenhouseRequest), and a LabExperiment of this.peptide.pathogen != this.pathogen must hold (from par...<br>Not settled, ApprovedGreenhouseRequest outside RefusedGreenhouseRequest: no clash found, but the tableau did not reason about: a LabExperiment of this.peptide.pathogen == this.pathogen; a LabExperiment of this.peptide.completedReplicates (= count(#1 Assay related to a LabExperiment of this.peptide by Assay.experiment where #1 is CompletedAssa...<br>Shown possible, RefusedGreenhouseRequest outside ApprovedGreenhouseRequest: a checked example of 2 records (RequestGreenhouseTrial, Peptide)<br>Proven impossible, outside both: a LabExperiment of this.peptide.pathogen == this.pathogen must hold (from part 2, through the negation of the definition of RefusedGreenhouseRequest), and a LabExperiment of this.peptide.pathogen != this.pathogen must...<br>Example, RefusedGreenhouseRequest outside ApprovedGreenhouseRequest: #0 RequestGreenhouseTrial (this): requestKey="text 1", peptide=#1; #1 Peptide (this.peptide): code="text 2", sequence="text 3" |

### Diagram

```mermaid
graph TD
  ApprovedGreenhouseRequest["ApprovedGreenhouseRequest"]
  RefusedGreenhouseRequest["RefusedGreenhouseRequest"]
  ApprovedGreenhouseRequest -. split .- RefusedGreenhouseRequest
```

## GreenhouseTrial

GreenhouseTrial has 8 refinements. 1 pair never overlaps without covering every record, 4 refinements are always cases of another, 12 pairs partly overlap, 6 pairs are not settled.

### Hierarchy

- TreatedTrial
  - ObservedToEnd
    - CompleteTrial
      - EffectiveTrial
  - ActiveTrial
- LaidOutTrial
  - CompleteTrial (listed again, a case of several refinements)
- EvaluatedTrial
- CompromisedTrial

### Pairs

| A | B | relationship | evidence |
|---|---|---|---|
| TreatedTrial | LaidOutTrial | TreatedTrial and LaidOutTrial partly overlap. | Shown possible, TreatedTrial and LaidOutTrial together: a checked example of 3 records (GreenhouseTrial, Treatment, GreenhouseProtocol)<br>Shown possible, TreatedTrial outside LaidOutTrial: a checked example of 3 records (GreenhouseTrial, Treatment, GreenhouseProtocol)<br>Shown possible, LaidOutTrial outside TreatedTrial: a checked example of 2 records (GreenhouseTrial, GreenhouseProtocol)<br>Shown possible, outside both: a checked example of 2 records (GreenhouseTrial, GreenhouseProtocol)<br>Example, TreatedTrial and LaidOutTrial together: #0 GreenhouseTrial (this): requestKey="text 1", approvedOn=2024-10-04T00:00, protocol=#2; #1 Treatment (a Treatment of this): treatedAt=2024-10-04T00:00, trial=#0; #2 GreenhouseProtocol (this.protocol): name="text 2", plotsPerArm=0, finalDay=0, efficacyThreshold=0 |
| TreatedTrial | ObservedToEnd | ObservedToEnd is always a TreatedTrial, and the two are possibly the same records, because the tableau did not settle whether a TreatedTrial can be outside ObservedToEnd. | Shown possible, TreatedTrial and ObservedToEnd together: a checked example of 2 records (GreenhouseTrial, Treatment)<br>Not settled, TreatedTrial outside ObservedToEnd: no clash found, but the tableau did not reason about: (a GreenhousePlot of this).lastObservedDay (derived) < this.protocol.finalDay<br>Proven impossible, ObservedToEnd outside TreatedTrial: this must be a TreatedTrial (from part 1, through the definition of ObservedToEnd), and must not be one (from part 2).<br>Shown possible, outside both: a checked example of 1 record (GreenhouseTrial)<br>Example, TreatedTrial and ObservedToEnd together: #0 GreenhouseTrial (this): requestKey="text 1", approvedOn=2024-10-04T00:00; #1 Treatment (a Treatment of this): treatedAt=2024-10-04T00:00, trial=#0 |
| TreatedTrial | CompleteTrial | CompleteTrial is always a TreatedTrial, and strictly so: some TreatedTrial is not a CompleteTrial. | Shown possible, TreatedTrial and CompleteTrial together: a checked example of 3 records (GreenhouseTrial, Treatment, GreenhouseProtocol)<br>Shown possible, TreatedTrial outside CompleteTrial: a checked example of 3 records (GreenhouseTrial, Treatment, GreenhouseProtocol)<br>Proven impossible, CompleteTrial outside TreatedTrial: this must be a TreatedTrial (from part 1, through the definition of ObservedToEnd, through the definition of CompleteTrial), and must not be one (from part 2).<br>Shown possible, outside both: a checked example of 2 records (GreenhouseTrial, GreenhouseProtocol)<br>Example, TreatedTrial and CompleteTrial together: #0 GreenhouseTrial (this): requestKey="text 1", approvedOn=2024-10-04T00:00, protocol=#2; #1 Treatment (a Treatment of this): treatedAt=2024-10-04T00:00, trial=#0; #2 GreenhouseProtocol (this.protocol): name="text 2", plotsPerArm=0, finalDay=0, efficacyThreshold=0 |
| TreatedTrial | EffectiveTrial | EffectiveTrial is always a TreatedTrial, and strictly so: some TreatedTrial is not an EffectiveTrial. | Not settled, TreatedTrial and EffectiveTrial together: no clash found, but the tableau did not reason about: this.efficacy (derived) >= this.protocol.efficacyThreshold; count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.c...<br>Shown possible, TreatedTrial outside EffectiveTrial: a checked example of 3 records (GreenhouseTrial, Treatment, GreenhouseProtocol)<br>Proven impossible, EffectiveTrial outside TreatedTrial: this must be a TreatedTrial (from part 1, through the definition of ObservedToEnd, through the definition of CompleteTrial, through the definition of EffectiveTrial), and must not be one (from part 2).<br>Shown possible, outside both: a checked example of 2 records (GreenhouseTrial, GreenhouseProtocol)<br>Example, TreatedTrial outside EffectiveTrial: #0 GreenhouseTrial (this): requestKey="text 1", approvedOn=2024-10-04T00:00, protocol=#2; #1 Treatment (a Treatment of this): treatedAt=2024-10-04T00:00, trial=#0; #2 GreenhouseProtocol (this.protocol): name="text 2", plotsPerArm=1, finalDay=0, efficacyThreshold=0 |
| TreatedTrial | EvaluatedTrial | TreatedTrial and EvaluatedTrial partly overlap. | Shown possible, TreatedTrial and EvaluatedTrial together: a checked example of 3 records (GreenhouseTrial, Treatment, GreenhouseResult)<br>Shown possible, TreatedTrial outside EvaluatedTrial: a checked example of 2 records (GreenhouseTrial, Treatment)<br>Shown possible, EvaluatedTrial outside TreatedTrial: a checked example of 2 records (GreenhouseTrial, GreenhouseResult)<br>Shown possible, outside both: a checked example of 1 record (GreenhouseTrial)<br>Example, TreatedTrial and EvaluatedTrial together: #0 GreenhouseTrial (this): requestKey="text 1", approvedOn=2024-10-04T00:00; #1 Treatment (a Treatment of this): treatedAt=2024-10-04T00:00, trial=#0; #2 GreenhouseResult (a GreenhouseResult of this): efficacy=0, effective=false, recordedOn=2024-10-04T00:00, trial=#0 |
| TreatedTrial | ActiveTrial | ActiveTrial is always a TreatedTrial, and strictly so: some TreatedTrial is not an ActiveTrial. | Shown possible, TreatedTrial and ActiveTrial together: a checked example of 2 records (GreenhouseTrial, Treatment)<br>Shown possible, TreatedTrial outside ActiveTrial: a checked example of 3 records (GreenhouseTrial, Treatment, GreenhouseResult)<br>Proven impossible, ActiveTrial outside TreatedTrial: this must be a TreatedTrial (from part 1, through the definition of ActiveTrial), and must not be one (from part 2).<br>Shown possible, outside both: a checked example of 1 record (GreenhouseTrial)<br>Example, TreatedTrial and ActiveTrial together: #0 GreenhouseTrial (this): requestKey="text 1", approvedOn=2024-10-04T00:00; #1 Treatment (a Treatment of this): treatedAt=2024-10-04T00:00, trial=#0 |
| TreatedTrial | CompromisedTrial | TreatedTrial and CompromisedTrial partly overlap. | Shown possible, TreatedTrial and CompromisedTrial together: a sketch of 2 records (GreenhouseTrial, Treatment)<br>Shown possible, TreatedTrial outside CompromisedTrial: a sketch of 2 records (GreenhouseTrial, Treatment)<br>Shown possible, CompromisedTrial outside TreatedTrial: a sketch of 1 record (GreenhouseTrial)<br>Shown possible, outside both: a sketch of 1 record (GreenhouseTrial) |
| LaidOutTrial | ObservedToEnd | LaidOutTrial and ObservedToEnd partly overlap. | Shown possible, LaidOutTrial and ObservedToEnd together: a checked example of 3 records (GreenhouseTrial, GreenhouseProtocol, Treatment)<br>Shown possible, LaidOutTrial outside ObservedToEnd: a checked example of 2 records (GreenhouseTrial, GreenhouseProtocol)<br>Shown possible, ObservedToEnd outside LaidOutTrial: a checked example of 3 records (GreenhouseTrial, Treatment, GreenhouseProtocol)<br>Shown possible, outside both: a checked example of 2 records (GreenhouseTrial, GreenhouseProtocol)<br>Example, LaidOutTrial and ObservedToEnd together: #0 GreenhouseTrial (this): requestKey="text 1", approvedOn=2024-10-04T00:00, protocol=#1; #1 GreenhouseProtocol (this.protocol): name="text 2", plotsPerArm=0, finalDay=0, efficacyThreshold=0; #2 Treatment (a Treatment of this): treatedAt=2024-10-04T00:00, trial=#0 |
| LaidOutTrial | CompleteTrial | CompleteTrial is always a LaidOutTrial, and strictly so: some LaidOutTrial is not a CompleteTrial. | Shown possible, LaidOutTrial and CompleteTrial together: a checked example of 3 records (GreenhouseTrial, GreenhouseProtocol, Treatment)<br>Shown possible, LaidOutTrial outside CompleteTrial: a checked example of 2 records (GreenhouseTrial, GreenhouseProtocol)<br>Proven impossible, CompleteTrial outside LaidOutTrial: this must be a LaidOutTrial (from part 1, through the definition of CompleteTrial), and must not be one (from part 2).<br>Shown possible, outside both: a checked example of 2 records (GreenhouseTrial, GreenhouseProtocol)<br>Example, LaidOutTrial and CompleteTrial together: #0 GreenhouseTrial (this): requestKey="text 1", approvedOn=2024-10-04T00:00, protocol=#1; #1 GreenhouseProtocol (this.protocol): name="text 2", plotsPerArm=0, finalDay=0, efficacyThreshold=0; #2 Treatment (a Treatment of this): treatedAt=2024-10-04T00:00, trial=#0 |
| LaidOutTrial | EffectiveTrial | EffectiveTrial is always a LaidOutTrial, and strictly so: some LaidOutTrial is not an EffectiveTrial. | Not settled, LaidOutTrial and EffectiveTrial together: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.controlPlots) >= this.protocol.plotsPerArm; this.efficacy (de...<br>Shown possible, LaidOutTrial outside EffectiveTrial: a checked example of 2 records (GreenhouseTrial, GreenhouseProtocol)<br>Proven impossible, EffectiveTrial outside LaidOutTrial: this must be a LaidOutTrial (from part 1, through the definition of CompleteTrial, through the definition of EffectiveTrial), and must not be one (from part 2).<br>Shown possible, outside both: a checked example of 2 records (GreenhouseTrial, GreenhouseProtocol)<br>Example, LaidOutTrial outside EffectiveTrial: #0 GreenhouseTrial (this): requestKey="text 1", approvedOn=2024-10-04T00:00, protocol=#1; #1 GreenhouseProtocol (this.protocol): name="text 2", plotsPerArm=0, finalDay=0, efficacyThreshold=0 |
| LaidOutTrial | EvaluatedTrial | LaidOutTrial and EvaluatedTrial partly overlap. | Shown possible, LaidOutTrial and EvaluatedTrial together: a checked example of 3 records (GreenhouseTrial, GreenhouseProtocol, GreenhouseResult)<br>Shown possible, LaidOutTrial outside EvaluatedTrial: a checked example of 2 records (GreenhouseTrial, GreenhouseProtocol)<br>Shown possible, EvaluatedTrial outside LaidOutTrial: a checked example of 3 records (GreenhouseTrial, GreenhouseResult, GreenhouseProtocol)<br>Shown possible, outside both: a checked example of 2 records (GreenhouseTrial, GreenhouseProtocol)<br>Example, LaidOutTrial and EvaluatedTrial together: #0 GreenhouseTrial (this): requestKey="text 1", approvedOn=2024-10-04T00:00, protocol=#1; #1 GreenhouseProtocol (this.protocol): name="text 2", plotsPerArm=0, finalDay=0, efficacyThreshold=0; #2 GreenhouseResult (a GreenhouseResult of this): efficacy=0, effective=false, recordedOn=2024-10-04T00:00, trial=#0 |
| LaidOutTrial | ActiveTrial | LaidOutTrial and ActiveTrial partly overlap. | Shown possible, LaidOutTrial and ActiveTrial together: a checked example of 3 records (GreenhouseTrial, GreenhouseProtocol, Treatment)<br>Shown possible, LaidOutTrial outside ActiveTrial: a checked example of 2 records (GreenhouseTrial, GreenhouseProtocol)<br>Shown possible, ActiveTrial outside LaidOutTrial: a checked example of 3 records (GreenhouseTrial, Treatment, GreenhouseProtocol)<br>Shown possible, outside both: a checked example of 2 records (GreenhouseTrial, GreenhouseProtocol)<br>Example, LaidOutTrial and ActiveTrial together: #0 GreenhouseTrial (this): requestKey="text 1", approvedOn=2024-10-04T00:00, protocol=#1; #1 GreenhouseProtocol (this.protocol): name="text 2", plotsPerArm=0, finalDay=0, efficacyThreshold=0; #2 Treatment (a Treatment of this): treatedAt=2024-10-04T00:00, trial=#0 |
| LaidOutTrial | CompromisedTrial | Not settled: whether LaidOutTrial and CompromisedTrial can overlap is not settled; whether LaidOutTrial is always a CompromisedTrial is not settled; whether CompromisedTrial is always a LaidOutTrial is not settled; whether a record can be in neither is not settled. | Not settled, LaidOutTrial and CompromisedTrial together: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.controlPlots) >= this.protocol.plotsPerArm<br>Not settled, LaidOutTrial outside CompromisedTrial: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.controlPlots) >= this.protocol.plotsPerArm<br>Not settled, CompromisedTrial outside LaidOutTrial: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) < this.protocol.plotsPerArm<br>Not settled, outside both: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) < this.protocol.plotsPerArm |
| ObservedToEnd | CompleteTrial | CompleteTrial is always an ObservedToEnd, and strictly so: some ObservedToEnd is not a CompleteTrial. | Shown possible, ObservedToEnd and CompleteTrial together: a checked example of 3 records (GreenhouseTrial, Treatment, GreenhouseProtocol)<br>Shown possible, ObservedToEnd outside CompleteTrial: a checked example of 3 records (GreenhouseTrial, Treatment, GreenhouseProtocol)<br>Proven impossible, CompleteTrial outside ObservedToEnd: this must be an ObservedToEnd (from part 1, through the definition of CompleteTrial), and must not be one (from part 2).<br>Shown possible, outside both: a checked example of 1 record (GreenhouseTrial)<br>Example, ObservedToEnd and CompleteTrial together: #0 GreenhouseTrial (this): requestKey="text 1", approvedOn=2024-10-04T00:00, protocol=#2; #1 Treatment (a Treatment of this): treatedAt=2024-10-04T00:00, trial=#0; #2 GreenhouseProtocol (this.protocol): name="text 2", plotsPerArm=0, finalDay=0, efficacyThreshold=0 |
| ObservedToEnd | EffectiveTrial | EffectiveTrial is always an ObservedToEnd, and strictly so: some ObservedToEnd is not an EffectiveTrial. | Not settled, ObservedToEnd and EffectiveTrial together: no clash found, but the tableau did not reason about: this.efficacy (derived) >= this.protocol.efficacyThreshold; count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.c...<br>Shown possible, ObservedToEnd outside EffectiveTrial: a checked example of 3 records (GreenhouseTrial, Treatment, GreenhouseProtocol)<br>Proven impossible, EffectiveTrial outside ObservedToEnd: this must be an ObservedToEnd (from part 1, through the definition of CompleteTrial, through the definition of EffectiveTrial), and must not be one (from part 2).<br>Shown possible, outside both: a checked example of 1 record (GreenhouseTrial)<br>Example, ObservedToEnd outside EffectiveTrial: #0 GreenhouseTrial (this): requestKey="text 1", approvedOn=2024-10-04T00:00, protocol=#2; #1 Treatment (a Treatment of this): treatedAt=2024-10-04T00:00, trial=#0; #2 GreenhouseProtocol (this.protocol): name="text 2", plotsPerArm=1, finalDay=0, efficacyThreshold=0 |
| ObservedToEnd | EvaluatedTrial | ObservedToEnd and EvaluatedTrial partly overlap. | Shown possible, ObservedToEnd and EvaluatedTrial together: a checked example of 3 records (GreenhouseTrial, GreenhouseResult, Treatment)<br>Shown possible, ObservedToEnd outside EvaluatedTrial: a checked example of 2 records (GreenhouseTrial, Treatment)<br>Shown possible, EvaluatedTrial outside ObservedToEnd: a checked example of 2 records (GreenhouseTrial, GreenhouseResult)<br>Shown possible, outside both: a checked example of 1 record (GreenhouseTrial)<br>Example, ObservedToEnd and EvaluatedTrial together: #0 GreenhouseTrial (this): requestKey="text 1", approvedOn=2024-10-04T00:00; #1 GreenhouseResult (a GreenhouseResult of this): efficacy=0, effective=false, recordedOn=2024-10-04T00:00, trial=#0; #2 Treatment (a Treatment of this): treatedAt=2024-10-04T00:00, trial=#0 |
| ObservedToEnd | ActiveTrial | Not settled: ObservedToEnd and ActiveTrial can overlap, as shown; ObservedToEnd can be outside ActiveTrial, as shown; whether ActiveTrial is always an ObservedToEnd is not settled; a record can be in neither, as shown. | Shown possible, ObservedToEnd and ActiveTrial together: a checked example of 2 records (GreenhouseTrial, Treatment)<br>Shown possible, ObservedToEnd outside ActiveTrial: a checked example of 3 records (GreenhouseTrial, Treatment, GreenhouseResult)<br>Not settled, ActiveTrial outside ObservedToEnd: no clash found, but the tableau did not reason about: (a GreenhousePlot of this).lastObservedDay (derived) < this.protocol.finalDay<br>Shown possible, outside both: a checked example of 1 record (GreenhouseTrial)<br>Example, ObservedToEnd and ActiveTrial together: #0 GreenhouseTrial (this): requestKey="text 1", approvedOn=2024-10-04T00:00; #1 Treatment (a Treatment of this): treatedAt=2024-10-04T00:00, trial=#0 |
| ObservedToEnd | CompromisedTrial | ObservedToEnd and CompromisedTrial partly overlap. | Shown possible, ObservedToEnd and CompromisedTrial together: a sketch of 2 records (GreenhouseTrial, Treatment)<br>Shown possible, ObservedToEnd outside CompromisedTrial: a sketch of 2 records (GreenhouseTrial, Treatment)<br>Shown possible, CompromisedTrial outside ObservedToEnd: a sketch of 1 record (GreenhouseTrial)<br>Shown possible, outside both: a sketch of 1 record (GreenhouseTrial) |
| CompleteTrial | EffectiveTrial | EffectiveTrial is always a CompleteTrial, and the two are possibly the same records, because the tableau did not settle whether a CompleteTrial can be outside EffectiveTrial. | Not settled, CompleteTrial and EffectiveTrial together: no clash found, but the tableau did not reason about: this.efficacy (derived) >= this.protocol.efficacyThreshold; count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.c...<br>Not settled, CompleteTrial outside EffectiveTrial: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.controlPlots) >= this.protocol.plotsPerArm; this.efficacy (de...<br>Proven impossible, EffectiveTrial outside CompleteTrial: this must be a CompleteTrial (from part 1, through the definition of EffectiveTrial), and must not be one (from part 2).<br>Shown possible, outside both: a checked example of 2 records (GreenhouseTrial, GreenhouseProtocol)<br>Example, outside both: #0 GreenhouseTrial (this): requestKey="text 1", approvedOn=2024-10-04T00:00, protocol=#1; #1 GreenhouseProtocol (this.protocol): name="text 2", plotsPerArm=1, finalDay=0, efficacyThreshold=0 |
| CompleteTrial | EvaluatedTrial | CompleteTrial and EvaluatedTrial partly overlap. | Shown possible, CompleteTrial and EvaluatedTrial together: a checked example of 4 records (GreenhouseTrial, GreenhouseResult, GreenhouseProtocol, Treatment)<br>Shown possible, CompleteTrial outside EvaluatedTrial: a checked example of 3 records (GreenhouseTrial, GreenhouseProtocol, Treatment)<br>Shown possible, EvaluatedTrial outside CompleteTrial: a checked example of 3 records (GreenhouseTrial, GreenhouseResult, GreenhouseProtocol)<br>Shown possible, outside both: a checked example of 2 records (GreenhouseTrial, GreenhouseProtocol)<br>Example, CompleteTrial and EvaluatedTrial together: #0 GreenhouseTrial (this): requestKey="text 1", approvedOn=2024-10-04T00:00, protocol=#2; #1 GreenhouseResult (a GreenhouseResult of this): efficacy=0, effective=false, recordedOn=2024-10-04T00:00, trial=#0; #2 GreenhouseProtocol (this.protocol): name="text 2", plotsPerArm=0, finalDay=0, efficacyThreshold=0; #3 Treatment (a Treatment of this): treatedAt=2024-10-04T00:00, trial=#0 |
| CompleteTrial | ActiveTrial | CompleteTrial and ActiveTrial partly overlap. | Shown possible, CompleteTrial and ActiveTrial together: a checked example of 3 records (GreenhouseTrial, GreenhouseProtocol, Treatment)<br>Shown possible, CompleteTrial outside ActiveTrial: a checked example of 4 records (GreenhouseTrial, GreenhouseProtocol, Treatment, GreenhouseResult)<br>Shown possible, ActiveTrial outside CompleteTrial: a checked example of 3 records (GreenhouseTrial, Treatment, GreenhouseProtocol)<br>Shown possible, outside both: a checked example of 2 records (GreenhouseTrial, GreenhouseProtocol)<br>Example, CompleteTrial and ActiveTrial together: #0 GreenhouseTrial (this): requestKey="text 1", approvedOn=2024-10-04T00:00, protocol=#1; #1 GreenhouseProtocol (this.protocol): name="text 2", plotsPerArm=0, finalDay=0, efficacyThreshold=0; #2 Treatment (a Treatment of this): treatedAt=2024-10-04T00:00, trial=#0 |
| CompleteTrial | CompromisedTrial | Not settled: whether CompleteTrial and CompromisedTrial can overlap is not settled; whether CompleteTrial is always a CompromisedTrial is not settled; whether CompromisedTrial is always a CompleteTrial is not settled; whether a record can be in neither is not settled. | Not settled, CompleteTrial and CompromisedTrial together: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.controlPlots) >= this.protocol.plotsPerArm<br>Not settled, CompleteTrial outside CompromisedTrial: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.controlPlots) >= this.protocol.plotsPerArm<br>Not settled, CompromisedTrial outside CompleteTrial: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) < this.protocol.plotsPerArm<br>Not settled, outside both: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) < this.protocol.plotsPerArm |
| EffectiveTrial | EvaluatedTrial | Not settled: whether EffectiveTrial and EvaluatedTrial can overlap is not settled; whether EffectiveTrial is always an EvaluatedTrial is not settled; EvaluatedTrial can be outside EffectiveTrial, as shown; a record can be in neither, as shown. | Not settled, EffectiveTrial and EvaluatedTrial together: no clash found, but the tableau did not reason about: this.efficacy (derived) >= this.protocol.efficacyThreshold; count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.c...<br>Not settled, EffectiveTrial outside EvaluatedTrial: no clash found, but the tableau did not reason about: this.efficacy (derived) >= this.protocol.efficacyThreshold; count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.c...<br>Shown possible, EvaluatedTrial outside EffectiveTrial: a checked example of 3 records (GreenhouseTrial, GreenhouseResult, GreenhouseProtocol)<br>Shown possible, outside both: a checked example of 2 records (GreenhouseTrial, GreenhouseProtocol)<br>Example, EvaluatedTrial outside EffectiveTrial: #0 GreenhouseTrial (this): requestKey="text 1", approvedOn=2024-10-04T00:00, protocol=#2; #1 GreenhouseResult (a GreenhouseResult of this): efficacy=0, effective=false, recordedOn=2024-10-04T00:00, trial=#0; #2 GreenhouseProtocol (this.protocol): name="text 2", plotsPerArm=1, finalDay=0, efficacyThreshold=0 |
| EffectiveTrial | ActiveTrial | Not settled: whether EffectiveTrial and ActiveTrial can overlap is not settled; whether EffectiveTrial is always an ActiveTrial is not settled; ActiveTrial can be outside EffectiveTrial, as shown; a record can be in neither, as shown. | Not settled, EffectiveTrial and ActiveTrial together: no clash found, but the tableau did not reason about: this.efficacy (derived) >= this.protocol.efficacyThreshold; count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.c...<br>Not settled, EffectiveTrial outside ActiveTrial: no clash found, but the tableau did not reason about: this.efficacy (derived) >= this.protocol.efficacyThreshold; count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.c...<br>Shown possible, ActiveTrial outside EffectiveTrial: a checked example of 3 records (GreenhouseTrial, Treatment, GreenhouseProtocol)<br>Shown possible, outside both: a checked example of 2 records (GreenhouseTrial, GreenhouseProtocol)<br>Example, ActiveTrial outside EffectiveTrial: #0 GreenhouseTrial (this): requestKey="text 1", approvedOn=2024-10-04T00:00, protocol=#2; #1 Treatment (a Treatment of this): treatedAt=2024-10-04T00:00, trial=#0; #2 GreenhouseProtocol (this.protocol): name="text 2", plotsPerArm=1, finalDay=0, efficacyThreshold=0 |
| EffectiveTrial | CompromisedTrial | Not settled: whether EffectiveTrial and CompromisedTrial can overlap is not settled; whether EffectiveTrial is always a CompromisedTrial is not settled; whether CompromisedTrial is always an EffectiveTrial is not settled; whether a record can be in neither is not settled. | Not settled, EffectiveTrial and CompromisedTrial together: no clash found, but the tableau did not reason about: this.efficacy (derived) >= this.protocol.efficacyThreshold; count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.c...<br>Not settled, EffectiveTrial outside CompromisedTrial: no clash found, but the tableau did not reason about: this.efficacy (derived) >= this.protocol.efficacyThreshold; count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.c...<br>Not settled, CompromisedTrial outside EffectiveTrial: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) < this.protocol.plotsPerArm<br>Not settled, outside both: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) < this.protocol.plotsPerArm |
| EvaluatedTrial | ActiveTrial | EvaluatedTrial and ActiveTrial never overlap. | Proven impossible, EvaluatedTrial and ActiveTrial together: this must have no GreenhouseResult records related to it (from part 2, through the definition of ActiveTrial), but a GreenhouseResult of this is required (from part 1, through the definition of EvaluatedTrial).<br>Shown possible, EvaluatedTrial outside ActiveTrial: a checked example of 2 records (GreenhouseTrial, GreenhouseResult)<br>Shown possible, ActiveTrial outside EvaluatedTrial: a checked example of 2 records (GreenhouseTrial, Treatment)<br>Shown possible, outside both: a checked example of 1 record (GreenhouseTrial)<br>Example, EvaluatedTrial outside ActiveTrial: #0 GreenhouseTrial (this): requestKey="text 1", approvedOn=2024-10-04T00:00; #1 GreenhouseResult (a GreenhouseResult of this): efficacy=0, effective=false, recordedOn=2024-10-04T00:00, trial=#0 |
| EvaluatedTrial | CompromisedTrial | EvaluatedTrial and CompromisedTrial partly overlap. | Shown possible, EvaluatedTrial and CompromisedTrial together: a sketch of 2 records (GreenhouseTrial, GreenhouseResult)<br>Shown possible, EvaluatedTrial outside CompromisedTrial: a sketch of 2 records (GreenhouseTrial, GreenhouseResult)<br>Shown possible, CompromisedTrial outside EvaluatedTrial: a sketch of 1 record (GreenhouseTrial)<br>Shown possible, outside both: a sketch of 1 record (GreenhouseTrial) |
| ActiveTrial | CompromisedTrial | ActiveTrial and CompromisedTrial partly overlap. | Shown possible, ActiveTrial and CompromisedTrial together: a sketch of 2 records (GreenhouseTrial, Treatment)<br>Shown possible, ActiveTrial outside CompromisedTrial: a sketch of 2 records (GreenhouseTrial, Treatment)<br>Shown possible, CompromisedTrial outside ActiveTrial: a sketch of 1 record (GreenhouseTrial)<br>Shown possible, outside both: a sketch of 1 record (GreenhouseTrial) |

### Diagram

```mermaid
graph TD
  TreatedTrial["TreatedTrial"]
  LaidOutTrial["LaidOutTrial"]
  ObservedToEnd["ObservedToEnd"]
  CompleteTrial["CompleteTrial"]
  EffectiveTrial["EffectiveTrial"]
  EvaluatedTrial["EvaluatedTrial"]
  ActiveTrial["ActiveTrial"]
  CompromisedTrial["CompromisedTrial"]
  ObservedToEnd --> TreatedTrial
  CompleteTrial --> LaidOutTrial
  CompleteTrial --> ObservedToEnd
  EffectiveTrial --> CompleteTrial
  ActiveTrial --> TreatedTrial
  ActiveTrial -. never overlap .- EvaluatedTrial
```

## PlotObservation

PlotObservation has 1 refinement. There are no pairs to compare.

### Hierarchy

- LockedObservation

### Pairs

There are no pairs to compare.

### Diagram

```mermaid
graph TD
  LockedObservation["LockedObservation"]
```

## CorrectObservation

CorrectObservation has 2 refinements. 1 pair splits the CorrectObservation records between them.

### Hierarchy

- ApplicableCorrection
- RefusedCorrection

### Pairs

| A | B | relationship | evidence |
|---|---|---|---|
| ApplicableCorrection | RefusedCorrection | ApplicableCorrection and RefusedCorrection split the records between them: every record is in exactly one of the two. | Proven impossible, ApplicableCorrection and RefusedCorrection together: this.observation must be a LockedObservation (from part 2, through the definition of RefusedCorrection), and must not be one (from part 1, through the definition of ApplicableCorrection).<br>Shown possible, ApplicableCorrection outside RefusedCorrection: a checked example of 5 records (CorrectObservation, PlotObservation, GreenhousePlot, GreenhouseTrial, Treatment)<br>Shown possible, RefusedCorrection outside ApplicableCorrection: a checked example of 6 records (CorrectObservation, PlotObservation, GreenhousePlot, GreenhouseTrial, GreenhouseResult, Treatment)<br>Proven impossible, outside both: this.observation must be a LockedObservation (from part 1, through the negation of the definition of ApplicableCorrection), and must not be one (from part 2, through the negation of the definition of RefusedCorrection).<br>Example, ApplicableCorrection outside RefusedCorrection: #0 CorrectObservation (this): correctedSeverity=0, reason="text 1", observation=#1; #1 PlotObservation (this.observation): dayAfterTreatment=0, recordedSeverity=0, observedOn=2024-10-04, plot=#2; #2 GreenhousePlot (this.observation.plot): bench="text 2", treatment="peptide", trial=#3; #3 GreenhouseTrial (this.observation.plot.trial): requestKey="text 3", approvedOn=2024-10-04T00:00; #4 Treatment (a Treatment of th... |

### Diagram

```mermaid
graph TD
  ApplicableCorrection["ApplicableCorrection"]
  RefusedCorrection["RefusedCorrection"]
  ApplicableCorrection -. split .- RefusedCorrection
```

## VoidObservation

VoidObservation has 2 refinements. 1 pair splits the VoidObservation records between them.

### Hierarchy

- ApplicableVoid
- RefusedVoid

### Pairs

| A | B | relationship | evidence |
|---|---|---|---|
| ApplicableVoid | RefusedVoid | ApplicableVoid and RefusedVoid split the records between them: every record is in exactly one of the two. | Proven impossible, ApplicableVoid and RefusedVoid together: this.observation must be a LockedObservation (from part 2, through the definition of RefusedVoid), and must not be one (from part 1, through the definition of ApplicableVoid).<br>Shown possible, ApplicableVoid outside RefusedVoid: a checked example of 5 records (VoidObservation, PlotObservation, GreenhousePlot, GreenhouseTrial, Treatment)<br>Shown possible, RefusedVoid outside ApplicableVoid: a checked example of 6 records (VoidObservation, PlotObservation, GreenhousePlot, GreenhouseTrial, GreenhouseResult, Treatment)<br>Proven impossible, outside both: this.observation must be a LockedObservation (from part 1, through the negation of the definition of ApplicableVoid), and must not be one (from part 2, through the negation of the definition of RefusedVoid).<br>Example, ApplicableVoid outside RefusedVoid: #0 VoidObservation (this): reason="text 1", observation=#1; #1 PlotObservation (this.observation): dayAfterTreatment=0, recordedSeverity=0, observedOn=2024-10-04, plot=#2; #2 GreenhousePlot (this.observation.plot): bench="text 2", treatment="peptide", trial=#3; #3 GreenhouseTrial (this.observation.plot.trial): requestKey="text 3", approvedOn=2024-10-04T00:00; #4 Treatment (a Treatment of this.observation.plot.tria... |

### Diagram

```mermaid
graph TD
  ApplicableVoid["ApplicableVoid"]
  RefusedVoid["RefusedVoid"]
  ApplicableVoid -. split .- RefusedVoid
```

## GreenhousePlot

GreenhousePlot has 1 refinement. There are no pairs to compare.

### Hierarchy

- TreatedPlot

### Pairs

There are no pairs to compare.

### Diagram

```mermaid
graph TD
  TreatedPlot["TreatedPlot"]
```

## MovePlot

MovePlot has 2 refinements. 1 pair splits the MovePlot records between them.

### Hierarchy

- ApplicableMove
- RefusedMove

### Pairs

| A | B | relationship | evidence |
|---|---|---|---|
| ApplicableMove | RefusedMove | ApplicableMove and RefusedMove split the records between them: every record is in exactly one of the two. | Proven impossible, ApplicableMove and RefusedMove together: this.plot must be a TreatedPlot (from part 2, through the definition of RefusedMove), and must not be one (from part 1, through the definition of ApplicableMove).<br>Shown possible, ApplicableMove outside RefusedMove: a checked example of 3 records (MovePlot, GreenhousePlot, GreenhouseTrial)<br>Shown possible, RefusedMove outside ApplicableMove: a checked example of 4 records (MovePlot, GreenhousePlot, GreenhouseTrial, Treatment)<br>Proven impossible, outside both: this.plot must be a TreatedPlot (from part 1, through the negation of the definition of ApplicableMove), and must not be one (from part 2, through the negation of the definition of RefusedMove).<br>Example, ApplicableMove outside RefusedMove: #0 MovePlot (this): bench="text 1", plot=#1; #1 GreenhousePlot (this.plot): bench="text 2", treatment="peptide", trial=#2; #2 GreenhouseTrial (this.plot.trial): requestKey="text 3", approvedOn=2024-10-04T00:00 |

### Diagram

```mermaid
graph TD
  ApplicableMove["ApplicableMove"]
  RefusedMove["RefusedMove"]
  ApplicableMove -. split .- RefusedMove
```

## Greenhouse

Greenhouse has 2 refinements. 1 pair partly overlaps.

### Hierarchy

- OutOfBand
- SilentGreenhouse

### Pairs

| A | B | relationship | evidence |
|---|---|---|---|
| OutOfBand | SilentGreenhouse | OutOfBand and SilentGreenhouse partly overlap. | Shown possible, OutOfBand and SilentGreenhouse together: a sketch of 3 records (Greenhouse, GreenhouseTrial, Treatment)<br>Shown possible, OutOfBand outside SilentGreenhouse: a sketch of 1 record (Greenhouse)<br>Shown possible, SilentGreenhouse outside OutOfBand: a sketch of 3 records (Greenhouse, GreenhouseTrial, Treatment)<br>Shown possible, outside both: a sketch of 1 record (Greenhouse) |

### Diagram

```mermaid
graph TD
  OutOfBand["OutOfBand"]
  SilentGreenhouse["SilentGreenhouse"]
```

## ClimateExcursion

ClimateExcursion has 2 refinements. 1 refinement is always a case of another.

### Hierarchy

- OpenExcursion
  - ClosableExcursion

### Pairs

| A | B | relationship | evidence |
|---|---|---|---|
| OpenExcursion | ClosableExcursion | ClosableExcursion is always an OpenExcursion, and strictly so: some OpenExcursion is not a ClosableExcursion. | Shown possible, OpenExcursion and ClosableExcursion together: a sketch of 2 records (ClimateExcursion, Greenhouse)<br>Shown possible, OpenExcursion outside ClosableExcursion: a sketch of 2 records (ClimateExcursion, Greenhouse)<br>Proven impossible, ClosableExcursion outside OpenExcursion: this must be an OpenExcursion (from part 1, through the definition of ClosableExcursion), and must not be one (from part 2).<br>Shown possible, outside both: a checked example of 2 records (ClimateExcursion, ExcursionEnd)<br>Example, outside both: #0 ClimateExcursion (this): startedAt=2024-10-04T00:00, temperature=0; #1 ExcursionEnd (an ExcursionEnd of this): endedAt=2024-10-04T00:00, excursion=#0 |

### Diagram

```mermaid
graph TD
  OpenExcursion["OpenExcursion"]
  ClosableExcursion["ClosableExcursion"]
  ClosableExcursion --> OpenExcursion
```

## RequestFieldTrial

RequestFieldTrial has 2 refinements. 1 pair splits the RequestFieldTrial records between them.

### Hierarchy

- ApprovedFieldRequest
- RefusedFieldRequest

### Pairs

| A | B | relationship | evidence |
|---|---|---|---|
| ApprovedFieldRequest | RefusedFieldRequest | ApprovedFieldRequest and RefusedFieldRequest split the records between them: every record is in exactly one of the two. | Proven impossible, ApprovedFieldRequest and RefusedFieldRequest together: a GreenhouseResult.trial.pathogen == this.pathogen must hold (from part 1, through the definition of ApprovedFieldRequest), and a GreenhouseResult.trial.pathogen != this.pathogen must hold (from part 2, through the de...<br>Shown possible, ApprovedFieldRequest outside RefusedFieldRequest: a checked example of 5 records (RequestFieldTrial, GreenhouseResult, GreenhouseTrial, Peptide, Pathogen)<br>Shown possible, RefusedFieldRequest outside ApprovedFieldRequest: a checked example of 1 record (RequestFieldTrial)<br>Proven impossible, outside both: a GreenhouseResult.trial.pathogen == this.pathogen must hold (from part 2, through the negation of the definition of RefusedFieldRequest), and a GreenhouseResult.trial.pathogen != this.pathogen must hold (from part 1,...<br>Example, ApprovedFieldRequest outside RefusedFieldRequest: #0 RequestFieldTrial (this): requestKey="text 1", peptide=#3, pathogen=#4; #1 GreenhouseResult (a GreenhouseResult): efficacy=0, effective=true, recordedOn=2024-10-04T00:00, trial=#2; #2 GreenhouseTrial (a GreenhouseResult.trial): requestKey="text 2", approvedOn=2024-10-04T00:00, peptide=#3, pathogen=#4; #3 Peptide (a GreenhouseResult.trial.peptide): code="text 3", sequence="text 4"; #4 Pathogen (a GreenhouseResul... |

### Diagram

```mermaid
graph TD
  ApprovedFieldRequest["ApprovedFieldRequest"]
  RefusedFieldRequest["RefusedFieldRequest"]
  ApprovedFieldRequest -. split .- RefusedFieldRequest
```

## FieldTrial

FieldTrial has 6 refinements. 2 refinements are always cases of another, 9 pairs partly overlap, 4 pairs are not settled.

### Hierarchy

- PermittedTrial
- PlantedTrial
  - NeverScouted
- HarvestedTrial
  - SuccessfulFieldTrial
- HaltedTrial

### Pairs

| A | B | relationship | evidence |
|---|---|---|---|
| PermittedTrial | PlantedTrial | PermittedTrial and PlantedTrial partly overlap. | Shown possible, PermittedTrial and PlantedTrial together: a checked example of 5 records (FieldTrial, FieldSite, Permit, Planting, Crop)<br>Shown possible, PermittedTrial outside PlantedTrial: a checked example of 4 records (FieldTrial, FieldSite, Permit, Crop)<br>Shown possible, PlantedTrial outside PermittedTrial: a checked example of 3 records (FieldTrial, Planting, FieldSite)<br>Shown possible, outside both: a checked example of 2 records (FieldTrial, FieldSite)<br>Example, PermittedTrial and PlantedTrial together: #0 FieldTrial (this): requestKey="text 1", approvedOn=2024-10-04T00:00, crop=#4, site=#1; #1 FieldSite (this.site): name="text 2", region="text 3"; #2 Permit (a Permit of this.site): issuedOn=1970-01-01, expiresOn=1970-01-01, site=#1, crop=#4; #3 Planting (a Planting of this): plantedOn=2024-10-04, seedLot="text 4", recordedOn=2024-10-04T00:00, trial=#0; #4 Crop (a Permit of this.site.crop): name="text 5"; today =... |
| PermittedTrial | NeverScouted | PermittedTrial and NeverScouted partly overlap. | Shown possible, PermittedTrial and NeverScouted together: a checked example of 6 records (FieldTrial, FieldSite, Permit, Crop, FieldPlot, Planting)<br>Shown possible, PermittedTrial outside NeverScouted: a checked example of 4 records (FieldTrial, FieldSite, Permit, Crop)<br>Shown possible, NeverScouted outside PermittedTrial: a checked example of 4 records (FieldTrial, FieldPlot, Planting, FieldSite)<br>Shown possible, outside both: a checked example of 2 records (FieldTrial, FieldSite)<br>Example, PermittedTrial and NeverScouted together: #0 FieldTrial (this): requestKey="text 1", approvedOn=2024-10-04T00:00, crop=#3, site=#1; #1 FieldSite (this.site): name="text 2", region="text 3"; #2 Permit (a Permit of this.site): issuedOn=1970-01-01, expiresOn=1970-01-01, site=#1, crop=#3; #3 Crop (a Permit of this.site.crop): name="text 4"; #4 FieldPlot (a FieldPlot of this): block=0, treatment="peptide", trial=#0; #5 Planting (a Planting of this): plantedOn=... |
| PermittedTrial | HarvestedTrial | PermittedTrial and HarvestedTrial partly overlap. | Shown possible, PermittedTrial and HarvestedTrial together: a checked example of 6 records (FieldTrial, FieldSite, Permit, Crop, FieldPlot, Harvest)<br>Shown possible, PermittedTrial outside HarvestedTrial: a checked example of 4 records (FieldTrial, FieldSite, Permit, Crop)<br>Shown possible, HarvestedTrial outside PermittedTrial: a checked example of 4 records (FieldTrial, FieldPlot, FieldSite, Harvest)<br>Shown possible, outside both: a checked example of 2 records (FieldTrial, FieldSite)<br>Example, PermittedTrial and HarvestedTrial together: #0 FieldTrial (this): requestKey="text 1", approvedOn=2024-10-04T00:00, crop=#3, site=#1; #1 FieldSite (this.site): name="text 2", region="text 3"; #2 Permit (a Permit of this.site): issuedOn=1970-01-01, expiresOn=1970-01-01, site=#1, crop=#3; #3 Crop (a Permit of this.site.crop): name="text 4"; #4 FieldPlot (a FieldPlot of this): block=0, treatment="peptide", trial=#0; #5 Harvest (a Harvest of a FieldPlot of this... |
| PermittedTrial | SuccessfulFieldTrial | Not settled: whether PermittedTrial and SuccessfulFieldTrial can overlap is not settled; PermittedTrial can be outside SuccessfulFieldTrial, as shown; whether SuccessfulFieldTrial is always a PermittedTrial is not settled; a record can be in neither, as shown. | Not settled, PermittedTrial and SuccessfulFieldTrial together: no clash found, but the tableau did not reason about: this.yieldGain (derived) >= this.protocol.yieldGainThreshold; a Permit of this.site.crop == this.crop<br>Shown possible, PermittedTrial outside SuccessfulFieldTrial: a checked example of 4 records (FieldTrial, FieldSite, Permit, Crop)<br>Not settled, SuccessfulFieldTrial outside PermittedTrial: no clash found, but the tableau did not reason about: this.yieldGain (derived) >= this.protocol.yieldGainThreshold<br>Shown possible, outside both: a checked example of 2 records (FieldTrial, FieldSite)<br>Example, PermittedTrial outside SuccessfulFieldTrial: #0 FieldTrial (this): requestKey="text 1", approvedOn=2024-10-04T00:00, crop=#3, site=#1; #1 FieldSite (this.site): name="text 2", region="text 3"; #2 Permit (a Permit of this.site): issuedOn=1970-01-01, expiresOn=1970-01-01, site=#1, crop=#3; #3 Crop (a Permit of this.site.crop): name="text 4"; today = 1970-01-01; now = 1970-01-01T12:00 |
| PermittedTrial | HaltedTrial | PermittedTrial and HaltedTrial partly overlap. | Shown possible, PermittedTrial and HaltedTrial together: a checked example of 6 records (FieldTrial, FieldSite, Permit, FieldPlot, Crop, PhytotoxicityReport)<br>Shown possible, PermittedTrial outside HaltedTrial: a checked example of 4 records (FieldTrial, FieldSite, Permit, Crop)<br>Shown possible, HaltedTrial outside PermittedTrial: a checked example of 4 records (FieldTrial, FieldPlot, PhytotoxicityReport, FieldSite)<br>Shown possible, outside both: a checked example of 2 records (FieldTrial, FieldSite)<br>Example, PermittedTrial and HaltedTrial together: #0 FieldTrial (this): requestKey="text 1", approvedOn=2024-10-04T00:00, crop=#4, site=#1; #1 FieldSite (this.site): name="text 2", region="text 3"; #2 Permit (a Permit of this.site): issuedOn=1970-01-01, expiresOn=1970-01-01, site=#1, crop=#4; #3 FieldPlot (a FieldPlot of this): block=0, treatment="peptide", trial=#0; #4 Crop (a Permit of this.site.crop): name="text 4"; #5 PhytotoxicityReport (a PhytotoxicityRepor... |
| PlantedTrial | NeverScouted | NeverScouted is always a PlantedTrial, and strictly so: some PlantedTrial is not a NeverScouted. | Shown possible, PlantedTrial and NeverScouted together: a checked example of 3 records (FieldTrial, Planting, FieldPlot)<br>Shown possible, PlantedTrial outside NeverScouted: a checked example of 2 records (FieldTrial, Planting)<br>Proven impossible, NeverScouted outside PlantedTrial: this must be a PlantedTrial (from part 1, through the definition of NeverScouted), and must not be one (from part 2).<br>Shown possible, outside both: a checked example of 1 record (FieldTrial)<br>Example, PlantedTrial and NeverScouted together: #0 FieldTrial (this): requestKey="text 1", approvedOn=2024-10-04T00:00; #1 Planting (a Planting of this): plantedOn=2024-10-04, seedLot="text 2", recordedOn=2024-10-04T00:00, trial=#0; #2 FieldPlot (a FieldPlot of this): block=0, treatment="peptide", trial=#0 |
| PlantedTrial | HarvestedTrial | PlantedTrial and HarvestedTrial partly overlap. | Shown possible, PlantedTrial and HarvestedTrial together: a checked example of 4 records (FieldTrial, Planting, FieldPlot, Harvest)<br>Shown possible, PlantedTrial outside HarvestedTrial: a checked example of 2 records (FieldTrial, Planting)<br>Shown possible, HarvestedTrial outside PlantedTrial: a checked example of 3 records (FieldTrial, FieldPlot, Harvest)<br>Shown possible, outside both: a checked example of 1 record (FieldTrial)<br>Example, PlantedTrial and HarvestedTrial together: #0 FieldTrial (this): requestKey="text 1", approvedOn=2024-10-04T00:00; #1 Planting (a Planting of this): plantedOn=2024-10-04, seedLot="text 2", recordedOn=2024-10-04T00:00, trial=#0; #2 FieldPlot (a FieldPlot of this): block=0, treatment="peptide", trial=#0; #3 Harvest (a Harvest of a FieldPlot of this): harvestedOn=2024-10-04, yieldKgPerHa=0, plot=#2 |
| PlantedTrial | SuccessfulFieldTrial | Not settled: whether PlantedTrial and SuccessfulFieldTrial can overlap is not settled; PlantedTrial can be outside SuccessfulFieldTrial, as shown; whether SuccessfulFieldTrial is always a PlantedTrial is not settled; a record can be in neither, as shown. | Not settled, PlantedTrial and SuccessfulFieldTrial together: no clash found, but the tableau did not reason about: this.yieldGain (derived) >= this.protocol.yieldGainThreshold<br>Shown possible, PlantedTrial outside SuccessfulFieldTrial: a checked example of 2 records (FieldTrial, Planting)<br>Not settled, SuccessfulFieldTrial outside PlantedTrial: no clash found, but the tableau did not reason about: this.yieldGain (derived) >= this.protocol.yieldGainThreshold<br>Shown possible, outside both: a checked example of 1 record (FieldTrial)<br>Example, PlantedTrial outside SuccessfulFieldTrial: #0 FieldTrial (this): requestKey="text 1", approvedOn=2024-10-04T00:00; #1 Planting (a Planting of this): plantedOn=2024-10-04, seedLot="text 2", recordedOn=2024-10-04T00:00, trial=#0 |
| PlantedTrial | HaltedTrial | PlantedTrial and HaltedTrial partly overlap. | Shown possible, PlantedTrial and HaltedTrial together: a checked example of 4 records (FieldTrial, Planting, FieldPlot, PhytotoxicityReport)<br>Shown possible, PlantedTrial outside HaltedTrial: a checked example of 2 records (FieldTrial, Planting)<br>Shown possible, HaltedTrial outside PlantedTrial: a checked example of 3 records (FieldTrial, FieldPlot, PhytotoxicityReport)<br>Shown possible, outside both: a checked example of 1 record (FieldTrial)<br>Example, PlantedTrial and HaltedTrial together: #0 FieldTrial (this): requestKey="text 1", approvedOn=2024-10-04T00:00; #1 Planting (a Planting of this): plantedOn=2024-10-04, seedLot="text 2", recordedOn=2024-10-04T00:00, trial=#0; #2 FieldPlot (a FieldPlot of this): block=0, treatment="peptide", trial=#0; #3 PhytotoxicityReport (a PhytotoxicityReport of a FieldPlot of this): observedOn=2024-10-04, severity=3, plot=#2 |
| NeverScouted | HarvestedTrial | NeverScouted and HarvestedTrial partly overlap. | Shown possible, NeverScouted and HarvestedTrial together: a checked example of 4 records (FieldTrial, FieldPlot, Planting, Harvest)<br>Shown possible, NeverScouted outside HarvestedTrial: a checked example of 4 records (FieldTrial, FieldPlot, Planting, FieldPlot)<br>Shown possible, HarvestedTrial outside NeverScouted: a checked example of 3 records (FieldTrial, FieldPlot, Harvest)<br>Shown possible, outside both: a checked example of 1 record (FieldTrial)<br>Example, NeverScouted and HarvestedTrial together: #0 FieldTrial (this): requestKey="text 1", approvedOn=2024-10-04T00:00; #1 FieldPlot (a FieldPlot of this): block=0, treatment="peptide", trial=#0; #2 Planting (a Planting of this): plantedOn=2024-10-04, seedLot="text 2", recordedOn=2024-10-04T00:00, trial=#0; #3 Harvest (a Harvest of a FieldPlot of this): harvestedOn=2024-10-04, yieldKgPerHa=0, plot=#1 |
| NeverScouted | SuccessfulFieldTrial | Not settled: whether NeverScouted and SuccessfulFieldTrial can overlap is not settled; NeverScouted can be outside SuccessfulFieldTrial, as shown; whether SuccessfulFieldTrial is always a NeverScouted is not settled; a record can be in neither, as shown. | Not settled, NeverScouted and SuccessfulFieldTrial together: no clash found, but the tableau did not reason about: this.yieldGain (derived) >= this.protocol.yieldGainThreshold<br>Shown possible, NeverScouted outside SuccessfulFieldTrial: a checked example of 4 records (FieldTrial, FieldPlot, Planting, FieldPlot)<br>Not settled, SuccessfulFieldTrial outside NeverScouted: no clash found, but the tableau did not reason about: this.yieldGain (derived) >= this.protocol.yieldGainThreshold<br>Shown possible, outside both: a checked example of 1 record (FieldTrial)<br>Example, NeverScouted outside SuccessfulFieldTrial: #0 FieldTrial (this): requestKey="text 1", approvedOn=2024-10-04T00:00; #1 FieldPlot (a FieldPlot of this): block=0, treatment="peptide", trial=#0; #2 Planting (a Planting of this): plantedOn=2024-10-04, seedLot="text 2", recordedOn=2024-10-04T00:00, trial=#0; #3 FieldPlot (a second FieldPlot of this): block=0, treatment="peptide", trial=#0 |
| NeverScouted | HaltedTrial | NeverScouted and HaltedTrial partly overlap. | Shown possible, NeverScouted and HaltedTrial together: a checked example of 5 records (FieldTrial, FieldPlot, FieldPlot, PhytotoxicityReport, Planting)<br>Shown possible, NeverScouted outside HaltedTrial: a checked example of 3 records (FieldTrial, FieldPlot, Planting)<br>Shown possible, HaltedTrial outside NeverScouted: a checked example of 3 records (FieldTrial, FieldPlot, PhytotoxicityReport)<br>Shown possible, outside both: a checked example of 1 record (FieldTrial)<br>Example, NeverScouted and HaltedTrial together: #0 FieldTrial (this): requestKey="text 1", approvedOn=2024-10-04T00:00; #1 FieldPlot (a FieldPlot of this): block=0, treatment="peptide", trial=#0; #2 FieldPlot (a second FieldPlot of this): block=0, treatment="peptide", trial=#0; #3 PhytotoxicityReport (a PhytotoxicityReport of a FieldPlot of this): observedOn=2024-10-04, severity=3, plot=#1; #4 Planting (a Planting of this): plantedOn=2024-10-04, seedLot="text 2... |
| HarvestedTrial | SuccessfulFieldTrial | SuccessfulFieldTrial is always a HarvestedTrial, and the two are possibly the same records, because the tableau did not settle whether a HarvestedTrial can be outside SuccessfulFieldTrial. | Not settled, HarvestedTrial and SuccessfulFieldTrial together: no clash found, but the tableau did not reason about: this.yieldGain (derived) >= this.protocol.yieldGainThreshold<br>Not settled, HarvestedTrial outside SuccessfulFieldTrial: no clash found, but the tableau did not reason about: this.yieldGain (derived) < this.protocol.yieldGainThreshold<br>Proven impossible, SuccessfulFieldTrial outside HarvestedTrial: this must be a HarvestedTrial (from part 1, through the definition of SuccessfulFieldTrial), and must not be one (from part 2).<br>Shown possible, outside both: a checked example of 1 record (FieldTrial)<br>Example, outside both: #0 FieldTrial (this): requestKey="text 1", approvedOn=2024-10-04T00:00 |
| HarvestedTrial | HaltedTrial | HarvestedTrial and HaltedTrial partly overlap. | Shown possible, HarvestedTrial and HaltedTrial together: a checked example of 4 records (FieldTrial, FieldPlot, PhytotoxicityReport, Harvest)<br>Shown possible, HarvestedTrial outside HaltedTrial: a checked example of 3 records (FieldTrial, FieldPlot, Harvest)<br>Shown possible, HaltedTrial outside HarvestedTrial: a checked example of 4 records (FieldTrial, FieldPlot, PhytotoxicityReport, FieldPlot)<br>Shown possible, outside both: a checked example of 1 record (FieldTrial)<br>Example, HarvestedTrial and HaltedTrial together: #0 FieldTrial (this): requestKey="text 1", approvedOn=2024-10-04T00:00; #1 FieldPlot (a FieldPlot of this): block=0, treatment="peptide", trial=#0; #2 PhytotoxicityReport (a PhytotoxicityReport of a FieldPlot of this): observedOn=2024-10-04, severity=3, plot=#1; #3 Harvest (a Harvest of a FieldPlot of this): harvestedOn=2024-10-04, yieldKgPerHa=0, plot=#1 |
| SuccessfulFieldTrial | HaltedTrial | Not settled: whether SuccessfulFieldTrial and HaltedTrial can overlap is not settled; whether SuccessfulFieldTrial is always a HaltedTrial is not settled; HaltedTrial can be outside SuccessfulFieldTrial, as shown; a record can be in neither, as shown. | Not settled, SuccessfulFieldTrial and HaltedTrial together: no clash found, but the tableau did not reason about: this.yieldGain (derived) >= this.protocol.yieldGainThreshold<br>Not settled, SuccessfulFieldTrial outside HaltedTrial: no clash found, but the tableau did not reason about: this.yieldGain (derived) >= this.protocol.yieldGainThreshold<br>Shown possible, HaltedTrial outside SuccessfulFieldTrial: a checked example of 4 records (FieldTrial, FieldPlot, PhytotoxicityReport, FieldPlot)<br>Shown possible, outside both: a checked example of 1 record (FieldTrial)<br>Example, HaltedTrial outside SuccessfulFieldTrial: #0 FieldTrial (this): requestKey="text 1", approvedOn=2024-10-04T00:00; #1 FieldPlot (a FieldPlot of this): block=0, treatment="peptide", trial=#0; #2 PhytotoxicityReport (a PhytotoxicityReport of a FieldPlot of this): observedOn=2024-10-04, severity=3, plot=#1; #3 FieldPlot (a second FieldPlot of this): block=0, treatment="peptide", trial=#0 |

### Diagram

```mermaid
graph TD
  PermittedTrial["PermittedTrial"]
  PlantedTrial["PlantedTrial"]
  NeverScouted["NeverScouted"]
  HarvestedTrial["HarvestedTrial"]
  SuccessfulFieldTrial["SuccessfulFieldTrial"]
  HaltedTrial["HaltedTrial"]
  NeverScouted --> PlantedTrial
  SuccessfulFieldTrial --> HarvestedTrial
```

## TreatmentApplication

TreatmentApplication has 1 refinement. There are no pairs to compare.

### Hierarchy

- WashedOffApplication

### Pairs

There are no pairs to compare.

### Diagram

```mermaid
graph TD
  WashedOffApplication["WashedOffApplication"]
```

## CollectionTask

CollectionTask has 3 refinements. 1 pair splits the CollectionTask records between them, 1 pair never overlaps without covering every record, 1 refinement is always a case of another.

### Hierarchy

- DoneTask
- OpenTask
  - OverdueTask

### Pairs

| A | B | relationship | evidence |
|---|---|---|---|
| DoneTask | OpenTask | DoneTask and OpenTask split the records between them: every record is in exactly one of the two. | Proven impossible, DoneTask and OpenTask together: this.plotsPending == 0 (from part 1, through the definition of DoneTask) and this.plotsPending > 0 (from part 2, through the definition of OpenTask), where this.plotsPending = (count(#1 GreenhousePlot related to this....<br>Shown possible, DoneTask outside OpenTask: a checked example of 2 records (CollectionTask, Trial)<br>Shown possible, OpenTask outside DoneTask: a checked example of 3 records (CollectionTask, Trial, GreenhousePlot)<br>Proven impossible, outside both: this.plotsPending != 0 (from part 1, through the negation of the definition of DoneTask) and this.plotsPending <= 0 (from part 2, through the negation of the definition of OpenTask), together with the fact that a coun...<br>Example, DoneTask outside OpenTask: #0 CollectionTask (this): dayMark=0, dueOn=2024-10-04, trial=#1; #1 GreenhouseTrial (this.trial): requestKey="text 1", approvedOn=2024-10-04T00:00 |
| DoneTask | OverdueTask | DoneTask and OverdueTask never overlap. | Proven impossible, DoneTask and OverdueTask together: this.plotsPending == 0 (from part 1, through the definition of DoneTask) and this.plotsPending > 0 (from part 2, through the definition of OpenTask, through the definition of OverdueTask), where this.plotsPending = (c...<br>Shown possible, DoneTask outside OverdueTask: a checked example of 2 records (CollectionTask, Trial)<br>Shown possible, OverdueTask outside DoneTask: a checked example of 3 records (CollectionTask, Trial, GreenhousePlot)<br>Shown possible, outside both: a checked example of 3 records (CollectionTask, Trial, GreenhousePlot)<br>Example, DoneTask outside OverdueTask: #0 CollectionTask (this): dayMark=0, dueOn=2024-10-04, trial=#1; #1 GreenhouseTrial (this.trial): requestKey="text 1", approvedOn=2024-10-04T00:00 |
| OpenTask | OverdueTask | OverdueTask is always an OpenTask, and strictly so: some OpenTask is not an OverdueTask. | Shown possible, OpenTask and OverdueTask together: a checked example of 3 records (CollectionTask, Trial, GreenhousePlot)<br>Shown possible, OpenTask outside OverdueTask: a checked example of 3 records (CollectionTask, Trial, GreenhousePlot)<br>Proven impossible, OverdueTask outside OpenTask: this must be an OpenTask (from part 1, through the definition of OverdueTask), and must not be one (from part 2).<br>Shown possible, outside both: a checked example of 2 records (CollectionTask, Trial)<br>Example, OpenTask and OverdueTask together: #0 CollectionTask (this): dayMark=0, dueOn=1970-01-01, trial=#1; #1 GreenhouseTrial (this.trial): requestKey="text 1", approvedOn=2024-10-04T00:00; #2 GreenhousePlot (a GreenhousePlot of this.trial): bench="text 2", treatment="peptide", trial=#1; today = 1970-01-02; now = 1970-01-02T12:00 |

### Diagram

```mermaid
graph TD
  DoneTask["DoneTask"]
  OpenTask["OpenTask"]
  OverdueTask["OverdueTask"]
  OverdueTask --> OpenTask
  DoneTask -. split .- OpenTask
```

## RescheduleTask

RescheduleTask has 2 refinements. 1 pair splits the RescheduleTask records between them.

### Hierarchy

- ApplicableReschedule
- RefusedReschedule

### Pairs

| A | B | relationship | evidence |
|---|---|---|---|
| ApplicableReschedule | RefusedReschedule | ApplicableReschedule and RefusedReschedule split the records between them: every record is in exactly one of the two. | Proven impossible, ApplicableReschedule and RefusedReschedule together: this.task must be a DoneTask (from part 2, through the definition of RefusedReschedule), and must not be one (from part 1, through the definition of ApplicableReschedule).<br>Shown possible, ApplicableReschedule outside RefusedReschedule: a checked example of 4 records (RescheduleTask, CollectionTask, Trial, GreenhousePlot)<br>Shown possible, RefusedReschedule outside ApplicableReschedule: a checked example of 3 records (RescheduleTask, CollectionTask, Trial)<br>Proven impossible, outside both: this.task must be a DoneTask (from part 1, through the negation of the definition of ApplicableReschedule), and must not be one (from part 2, through the negation of the definition of RefusedReschedule).<br>Example, ApplicableReschedule outside RefusedReschedule: #0 RescheduleTask (this): dueOn=2024-10-04, task=#1; #1 CollectionTask (this.task): dayMark=0, dueOn=2024-10-04, trial=#2; #2 GreenhouseTrial (this.task.trial): requestKey="text 1", approvedOn=2024-10-04T00:00; #3 GreenhousePlot (a GreenhousePlot of this.task.trial): bench="text 2", treatment="peptide", trial=#2 |

### Diagram

```mermaid
graph TD
  ApplicableReschedule["ApplicableReschedule"]
  RefusedReschedule["RefusedReschedule"]
  ApplicableReschedule -. split .- RefusedReschedule
```

## CancelTask

CancelTask has 2 refinements. 1 pair splits the CancelTask records between them.

### Hierarchy

- ApplicableCancel
- RefusedCancel

### Pairs

| A | B | relationship | evidence |
|---|---|---|---|
| ApplicableCancel | RefusedCancel | ApplicableCancel and RefusedCancel split the records between them: every record is in exactly one of the two. | Proven impossible, ApplicableCancel and RefusedCancel together: this.task must be a DoneTask (from part 2, through the definition of RefusedCancel), and must not be one (from part 1, through the definition of ApplicableCancel).<br>Shown possible, ApplicableCancel outside RefusedCancel: a checked example of 4 records (CancelTask, CollectionTask, Trial, GreenhousePlot)<br>Shown possible, RefusedCancel outside ApplicableCancel: a checked example of 3 records (CancelTask, CollectionTask, Trial)<br>Proven impossible, outside both: this.task must be a DoneTask (from part 1, through the negation of the definition of ApplicableCancel), and must not be one (from part 2, through the negation of the definition of RefusedCancel).<br>Example, ApplicableCancel outside RefusedCancel: #0 CancelTask (this): reason="text 1", task=#1; #1 CollectionTask (this.task): dayMark=0, dueOn=2024-10-04, trial=#2; #2 GreenhouseTrial (this.task.trial): requestKey="text 2", approvedOn=2024-10-04T00:00; #3 GreenhousePlot (a GreenhousePlot of this.task.trial): bench="text 3", treatment="peptide", trial=#2 |

### Diagram

```mermaid
graph TD
  ApplicableCancel["ApplicableCancel"]
  RefusedCancel["RefusedCancel"]
  ApplicableCancel -. split .- RefusedCancel
```

## Skipped refinements

These refinements do not have exactly one base shape, so the map does not compare them.

- Trial: over FieldTrial and GreenhouseTrial.
- Refusal: over CancelRefusal and CorrectionRefusal and FieldRefusal and GreenhouseRefusal and MoveRefusal and RescheduleRefusal and VoidRefusal.
