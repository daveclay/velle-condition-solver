# Refinement map: peptides

The map took 68 ms, with prohibitions set to all. Every relationship below is proven by the tableau, or shown by one of the tableau's sketches. Anything else is reported as not settled.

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
| LabValidated | GreenhouseValidated | Not settled: whether LabValidated and GreenhouseValidated can overlap is not settled; whether LabValidated is always a GreenhouseValidated is not settled; whether GreenhouseValidated is always a LabValidated is not settled; a record can be in neither, as shown. | Not settled, LabValidated and GreenhouseValidated together: no clash found, but the tableau did not reason about: a GreenhouseResult.trial.peptide == this; a LabExperiment of this.completedReplicates (= count(#1 Assay related to a LabExperiment of this by Assay.experiment where #1 is CompletedAssay (which means: at least 1 of #2...<br>Not settled, LabValidated outside GreenhouseValidated: no clash found, but the tableau did not reason about: a LabExperiment of this.completedReplicates (= count(#1 Assay related to a LabExperiment of this by Assay.experiment where #1 is CompletedAssay (which means: at least 1 of #2 AssayReading related to #1 by AssayReading...<br>Not settled, GreenhouseValidated outside LabValidated: no clash found, but the tableau did not reason about: a GreenhouseResult.trial.peptide == this<br>Shown possible, outside both: a sketch of 1 record (Peptide) |
| LabValidated | Deprioritized | Not settled: whether LabValidated and Deprioritized can overlap is not settled; whether LabValidated is always a Deprioritized is not settled; whether Deprioritized is always a LabValidated is not settled; a record can be in neither, as shown. | Not settled, LabValidated and Deprioritized together: no clash found, but the tableau did not reason about: a LabExperiment of this.completedReplicates (= count(#1 Assay related to a LabExperiment of this by Assay.experiment where #1 is CompletedAssay (which means: at least 1 of #2 AssayReading related to #1 by AssayReading...<br>Not settled, LabValidated outside Deprioritized: no clash found, but the tableau did not reason about: a LabExperiment of this.completedReplicates (= count(#1 Assay related to a LabExperiment of this by Assay.experiment where #1 is CompletedAssay (which means: at least 1 of #2 AssayReading related to #1 by AssayReading...<br>Not settled, Deprioritized outside LabValidated: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by a GreenhouseTrial of this in GreenhouseTrial.treatedPlots) >= (a GreenhouseTrial of this.protocol).plotsPerArm; count(#1 GreenhousePlot held by a GreenhouseTrial of this in GreenhouseTr...<br>Shown possible, outside both: a sketch of 1 record (Peptide) |
| LabValidated | FieldValidated | Not settled: whether LabValidated and FieldValidated can overlap is not settled; whether LabValidated is always a FieldValidated is not settled; whether FieldValidated is always a LabValidated is not settled; a record can be in neither, as shown. | Not settled, LabValidated and FieldValidated together: no clash found, but the tableau did not reason about: a LabExperiment of this.completedReplicates (= count(#1 Assay related to a LabExperiment of this by Assay.experiment where #1 is CompletedAssay (which means: at least 1 of #2 AssayReading related to #1 by AssayReading...<br>Not settled, LabValidated outside FieldValidated: no clash found, but the tableau did not reason about: a LabExperiment of this.completedReplicates (= count(#1 Assay related to a LabExperiment of this by Assay.experiment where #1 is CompletedAssay (which means: at least 1 of #2 AssayReading related to #1 by AssayReading...<br>Not settled, FieldValidated outside LabValidated: no clash found, but the tableau did not reason about: (a FieldTrial of this).yieldGain (derived) >= (a FieldTrial of this.protocol).yieldGainThreshold<br>Shown possible, outside both: a sketch of 1 record (Peptide) |
| GreenhouseValidated | Deprioritized | Not settled: whether GreenhouseValidated and Deprioritized can overlap is not settled; whether GreenhouseValidated is always a Deprioritized is not settled; whether Deprioritized is always a GreenhouseValidated is not settled; a record can be in neither, as shown. | Not settled, GreenhouseValidated and Deprioritized together: no clash found, but the tableau did not reason about: a GreenhouseResult.trial.peptide == this; count(#1 GreenhousePlot held by a GreenhouseTrial of this in GreenhouseTrial.treatedPlots) >= (a GreenhouseTrial of this.protocol).plotsPerArm; count(#1 GreenhousePlot held by...<br>Not settled, GreenhouseValidated outside Deprioritized: no clash found, but the tableau did not reason about: a GreenhouseResult.trial.peptide == this<br>Not settled, Deprioritized outside GreenhouseValidated: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by a GreenhouseTrial of this in GreenhouseTrial.treatedPlots) >= (a GreenhouseTrial of this.protocol).plotsPerArm; count(#1 GreenhousePlot held by a GreenhouseTrial of this in GreenhouseTr...<br>Shown possible, outside both: a sketch of 1 record (Peptide) |
| GreenhouseValidated | FieldValidated | Not settled: whether GreenhouseValidated and FieldValidated can overlap is not settled; whether GreenhouseValidated is always a FieldValidated is not settled; whether FieldValidated is always a GreenhouseValidated is not settled; a record can be in neither, as shown. | Not settled, GreenhouseValidated and FieldValidated together: no clash found, but the tableau did not reason about: a GreenhouseResult.trial.peptide == this; (a FieldTrial of this).yieldGain (derived) >= (a FieldTrial of this.protocol).yieldGainThreshold<br>Not settled, GreenhouseValidated outside FieldValidated: no clash found, but the tableau did not reason about: a GreenhouseResult.trial.peptide == this<br>Not settled, FieldValidated outside GreenhouseValidated: no clash found, but the tableau did not reason about: (a FieldTrial of this).yieldGain (derived) >= (a FieldTrial of this.protocol).yieldGainThreshold<br>Shown possible, outside both: a sketch of 1 record (Peptide) |
| Deprioritized | FieldValidated | Not settled: whether Deprioritized and FieldValidated can overlap is not settled; whether Deprioritized is always a FieldValidated is not settled; whether FieldValidated is always a Deprioritized is not settled; a record can be in neither, as shown. | Not settled, Deprioritized and FieldValidated together: no clash found, but the tableau did not reason about: (a FieldTrial of this).yieldGain (derived) >= (a FieldTrial of this.protocol).yieldGainThreshold; count(#1 GreenhousePlot held by a GreenhouseTrial of this in GreenhouseTrial.treatedPlots) >= (a GreenhouseTrial of thi...<br>Not settled, Deprioritized outside FieldValidated: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by a GreenhouseTrial of this in GreenhouseTrial.treatedPlots) >= (a GreenhouseTrial of this.protocol).plotsPerArm; count(#1 GreenhousePlot held by a GreenhouseTrial of this in GreenhouseTr...<br>Not settled, FieldValidated outside Deprioritized: no clash found, but the tableau did not reason about: (a FieldTrial of this).yieldGain (derived) >= (a FieldTrial of this.protocol).yieldGainThreshold<br>Shown possible, outside both: a sketch of 1 record (Peptide) |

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
| ApprovedGreenhouseRequest | RefusedGreenhouseRequest | ApprovedGreenhouseRequest and RefusedGreenhouseRequest split the records between them: every record is in exactly one of the two. | Proven impossible, ApprovedGreenhouseRequest and RefusedGreenhouseRequest together: a LabExperiment of this.peptide.pathogen == this.pathogen must hold (from part 1, through the definition of ApprovedGreenhouseRequest), and a LabExperiment of this.peptide.pathogen != this.pathogen must hold (from par...<br>Not settled, ApprovedGreenhouseRequest outside RefusedGreenhouseRequest: no clash found, but the tableau did not reason about: a LabExperiment of this.peptide.pathogen == this.pathogen; a LabExperiment of this.peptide.completedReplicates (= count(#1 Assay related to a LabExperiment of this.peptide by Assay.experiment where #1 is CompletedAssa...<br>Shown possible, RefusedGreenhouseRequest outside ApprovedGreenhouseRequest: a sketch of 2 records (RequestGreenhouseTrial, Peptide)<br>Proven impossible, outside both: a LabExperiment of this.peptide.pathogen == this.pathogen must hold (from part 2, through the negation of the definition of RefusedGreenhouseRequest), and a LabExperiment of this.peptide.pathogen != this.pathogen must... |

### Diagram

```mermaid
graph TD
  ApprovedGreenhouseRequest["ApprovedGreenhouseRequest"]
  RefusedGreenhouseRequest["RefusedGreenhouseRequest"]
  ApprovedGreenhouseRequest -. split .- RefusedGreenhouseRequest
```

## GreenhouseTrial

GreenhouseTrial has 8 refinements. 1 pair never overlaps without covering every record, 4 refinements are always cases of another, 6 pairs partly overlap, 12 pairs are not settled.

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
| TreatedTrial | LaidOutTrial | Not settled: whether TreatedTrial and LaidOutTrial can overlap is not settled; whether TreatedTrial is always a LaidOutTrial is not settled; whether LaidOutTrial is always a TreatedTrial is not settled; whether a record can be in neither is not settled. | Not settled, TreatedTrial and LaidOutTrial together: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.controlPlots) >= this.protocol.plotsPerArm<br>Not settled, TreatedTrial outside LaidOutTrial: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) < this.protocol.plotsPerArm<br>Not settled, LaidOutTrial outside TreatedTrial: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.controlPlots) >= this.protocol.plotsPerArm<br>Not settled, outside both: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) < this.protocol.plotsPerArm |
| TreatedTrial | ObservedToEnd | ObservedToEnd is always a TreatedTrial, and the two are possibly the same records, because the tableau did not settle whether a TreatedTrial can be outside ObservedToEnd. | Shown possible, TreatedTrial and ObservedToEnd together: a sketch of 2 records (GreenhouseTrial, Treatment)<br>Not settled, TreatedTrial outside ObservedToEnd: no clash found, but the tableau did not reason about: (a GreenhousePlot of this).lastObservedDay (derived) < this.protocol.finalDay<br>Proven impossible, ObservedToEnd outside TreatedTrial: this must be a TreatedTrial (from part 1, through the definition of ObservedToEnd), and must not be one (from part 2).<br>Shown possible, outside both: a sketch of 1 record (GreenhouseTrial) |
| TreatedTrial | CompleteTrial | CompleteTrial is always a TreatedTrial, and the two are possibly the same records, because the tableau did not settle whether a TreatedTrial can be outside CompleteTrial. | Not settled, TreatedTrial and CompleteTrial together: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.controlPlots) >= this.protocol.plotsPerArm<br>Not settled, TreatedTrial outside CompleteTrial: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) < this.protocol.plotsPerArm<br>Proven impossible, CompleteTrial outside TreatedTrial: this must be a TreatedTrial (from part 1, through the definition of ObservedToEnd, through the definition of CompleteTrial), and must not be one (from part 2).<br>Not settled, outside both: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) < this.protocol.plotsPerArm |
| TreatedTrial | EffectiveTrial | EffectiveTrial is always a TreatedTrial, and the two are possibly the same records, because the tableau did not settle whether a TreatedTrial can be outside EffectiveTrial. | Not settled, TreatedTrial and EffectiveTrial together: no clash found, but the tableau did not reason about: this.efficacy (derived) >= this.protocol.efficacyThreshold; count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.c...<br>Not settled, TreatedTrial outside EffectiveTrial: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) < this.protocol.plotsPerArm<br>Proven impossible, EffectiveTrial outside TreatedTrial: this must be a TreatedTrial (from part 1, through the definition of ObservedToEnd, through the definition of CompleteTrial, through the definition of EffectiveTrial), and must not be one (from part 2).<br>Not settled, outside both: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) < this.protocol.plotsPerArm |
| TreatedTrial | EvaluatedTrial | TreatedTrial and EvaluatedTrial partly overlap. | Shown possible, TreatedTrial and EvaluatedTrial together: a sketch of 3 records (GreenhouseTrial, Treatment, GreenhouseResult)<br>Shown possible, TreatedTrial outside EvaluatedTrial: a sketch of 2 records (GreenhouseTrial, Treatment)<br>Shown possible, EvaluatedTrial outside TreatedTrial: a sketch of 2 records (GreenhouseTrial, GreenhouseResult)<br>Shown possible, outside both: a sketch of 1 record (GreenhouseTrial) |
| TreatedTrial | ActiveTrial | ActiveTrial is always a TreatedTrial, and strictly so: some TreatedTrial is not an ActiveTrial. | Shown possible, TreatedTrial and ActiveTrial together: a sketch of 2 records (GreenhouseTrial, Treatment)<br>Shown possible, TreatedTrial outside ActiveTrial: a sketch of 3 records (GreenhouseTrial, Treatment, GreenhouseResult)<br>Proven impossible, ActiveTrial outside TreatedTrial: this must be a TreatedTrial (from part 1, through the definition of ActiveTrial), and must not be one (from part 2).<br>Shown possible, outside both: a sketch of 1 record (GreenhouseTrial) |
| TreatedTrial | CompromisedTrial | TreatedTrial and CompromisedTrial partly overlap. | Shown possible, TreatedTrial and CompromisedTrial together: a sketch of 2 records (GreenhouseTrial, Treatment)<br>Shown possible, TreatedTrial outside CompromisedTrial: a sketch of 2 records (GreenhouseTrial, Treatment)<br>Shown possible, CompromisedTrial outside TreatedTrial: a sketch of 1 record (GreenhouseTrial)<br>Shown possible, outside both: a sketch of 1 record (GreenhouseTrial) |
| LaidOutTrial | ObservedToEnd | Not settled: whether LaidOutTrial and ObservedToEnd can overlap is not settled; whether LaidOutTrial is always an ObservedToEnd is not settled; whether ObservedToEnd is always a LaidOutTrial is not settled; whether a record can be in neither is not settled. | Not settled, LaidOutTrial and ObservedToEnd together: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.controlPlots) >= this.protocol.plotsPerArm<br>Not settled, LaidOutTrial outside ObservedToEnd: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.controlPlots) >= this.protocol.plotsPerArm<br>Not settled, ObservedToEnd outside LaidOutTrial: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) < this.protocol.plotsPerArm<br>Not settled, outside both: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) < this.protocol.plotsPerArm |
| LaidOutTrial | CompleteTrial | CompleteTrial is always a LaidOutTrial, and the two are possibly the same records, because the tableau did not settle whether a LaidOutTrial can be outside CompleteTrial. | Not settled, LaidOutTrial and CompleteTrial together: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.controlPlots) >= this.protocol.plotsPerArm<br>Not settled, LaidOutTrial outside CompleteTrial: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.controlPlots) >= this.protocol.plotsPerArm<br>Proven impossible, CompleteTrial outside LaidOutTrial: this must be a LaidOutTrial (from part 1, through the definition of CompleteTrial), and must not be one (from part 2).<br>Not settled, outside both: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) < this.protocol.plotsPerArm |
| LaidOutTrial | EffectiveTrial | EffectiveTrial is always a LaidOutTrial, and the two are possibly the same records, because the tableau did not settle whether a LaidOutTrial can be outside EffectiveTrial. | Not settled, LaidOutTrial and EffectiveTrial together: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.controlPlots) >= this.protocol.plotsPerArm; this.efficacy (de...<br>Not settled, LaidOutTrial outside EffectiveTrial: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.controlPlots) >= this.protocol.plotsPerArm<br>Proven impossible, EffectiveTrial outside LaidOutTrial: this must be a LaidOutTrial (from part 1, through the definition of CompleteTrial, through the definition of EffectiveTrial), and must not be one (from part 2).<br>Not settled, outside both: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) < this.protocol.plotsPerArm |
| LaidOutTrial | EvaluatedTrial | Not settled: whether LaidOutTrial and EvaluatedTrial can overlap is not settled; whether LaidOutTrial is always an EvaluatedTrial is not settled; whether EvaluatedTrial is always a LaidOutTrial is not settled; whether a record can be in neither is not settled. | Not settled, LaidOutTrial and EvaluatedTrial together: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.controlPlots) >= this.protocol.plotsPerArm<br>Not settled, LaidOutTrial outside EvaluatedTrial: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.controlPlots) >= this.protocol.plotsPerArm<br>Not settled, EvaluatedTrial outside LaidOutTrial: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) < this.protocol.plotsPerArm<br>Not settled, outside both: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) < this.protocol.plotsPerArm |
| LaidOutTrial | ActiveTrial | Not settled: whether LaidOutTrial and ActiveTrial can overlap is not settled; whether LaidOutTrial is always an ActiveTrial is not settled; whether ActiveTrial is always a LaidOutTrial is not settled; whether a record can be in neither is not settled. | Not settled, LaidOutTrial and ActiveTrial together: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.controlPlots) >= this.protocol.plotsPerArm<br>Not settled, LaidOutTrial outside ActiveTrial: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.controlPlots) >= this.protocol.plotsPerArm<br>Not settled, ActiveTrial outside LaidOutTrial: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) < this.protocol.plotsPerArm<br>Not settled, outside both: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) < this.protocol.plotsPerArm |
| LaidOutTrial | CompromisedTrial | Not settled: whether LaidOutTrial and CompromisedTrial can overlap is not settled; whether LaidOutTrial is always a CompromisedTrial is not settled; whether CompromisedTrial is always a LaidOutTrial is not settled; whether a record can be in neither is not settled. | Not settled, LaidOutTrial and CompromisedTrial together: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.controlPlots) >= this.protocol.plotsPerArm<br>Not settled, LaidOutTrial outside CompromisedTrial: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.controlPlots) >= this.protocol.plotsPerArm<br>Not settled, CompromisedTrial outside LaidOutTrial: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) < this.protocol.plotsPerArm<br>Not settled, outside both: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) < this.protocol.plotsPerArm |
| ObservedToEnd | CompleteTrial | CompleteTrial is always an ObservedToEnd, and the two are possibly the same records, because the tableau did not settle whether an ObservedToEnd can be outside CompleteTrial. | Not settled, ObservedToEnd and CompleteTrial together: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.controlPlots) >= this.protocol.plotsPerArm<br>Not settled, ObservedToEnd outside CompleteTrial: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) < this.protocol.plotsPerArm<br>Proven impossible, CompleteTrial outside ObservedToEnd: this must be an ObservedToEnd (from part 1, through the definition of CompleteTrial), and must not be one (from part 2).<br>Shown possible, outside both: a sketch of 1 record (GreenhouseTrial) |
| ObservedToEnd | EffectiveTrial | EffectiveTrial is always an ObservedToEnd, and the two are possibly the same records, because the tableau did not settle whether an ObservedToEnd can be outside EffectiveTrial. | Not settled, ObservedToEnd and EffectiveTrial together: no clash found, but the tableau did not reason about: this.efficacy (derived) >= this.protocol.efficacyThreshold; count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.c...<br>Not settled, ObservedToEnd outside EffectiveTrial: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) < this.protocol.plotsPerArm<br>Proven impossible, EffectiveTrial outside ObservedToEnd: this must be an ObservedToEnd (from part 1, through the definition of CompleteTrial, through the definition of EffectiveTrial), and must not be one (from part 2).<br>Shown possible, outside both: a sketch of 1 record (GreenhouseTrial) |
| ObservedToEnd | EvaluatedTrial | ObservedToEnd and EvaluatedTrial partly overlap. | Shown possible, ObservedToEnd and EvaluatedTrial together: a sketch of 3 records (GreenhouseTrial, GreenhouseResult, Treatment)<br>Shown possible, ObservedToEnd outside EvaluatedTrial: a sketch of 2 records (GreenhouseTrial, Treatment)<br>Shown possible, EvaluatedTrial outside ObservedToEnd: a sketch of 2 records (GreenhouseTrial, GreenhouseResult)<br>Shown possible, outside both: a sketch of 1 record (GreenhouseTrial) |
| ObservedToEnd | ActiveTrial | Not settled: ObservedToEnd and ActiveTrial can overlap, as shown; ObservedToEnd can be outside ActiveTrial, as shown; whether ActiveTrial is always an ObservedToEnd is not settled; a record can be in neither, as shown. | Shown possible, ObservedToEnd and ActiveTrial together: a sketch of 2 records (GreenhouseTrial, Treatment)<br>Shown possible, ObservedToEnd outside ActiveTrial: a sketch of 3 records (GreenhouseTrial, Treatment, GreenhouseResult)<br>Not settled, ActiveTrial outside ObservedToEnd: no clash found, but the tableau did not reason about: (a GreenhousePlot of this).lastObservedDay (derived) < this.protocol.finalDay<br>Shown possible, outside both: a sketch of 1 record (GreenhouseTrial) |
| ObservedToEnd | CompromisedTrial | ObservedToEnd and CompromisedTrial partly overlap. | Shown possible, ObservedToEnd and CompromisedTrial together: a sketch of 2 records (GreenhouseTrial, Treatment)<br>Shown possible, ObservedToEnd outside CompromisedTrial: a sketch of 2 records (GreenhouseTrial, Treatment)<br>Shown possible, CompromisedTrial outside ObservedToEnd: a sketch of 1 record (GreenhouseTrial)<br>Shown possible, outside both: a sketch of 1 record (GreenhouseTrial) |
| CompleteTrial | EffectiveTrial | EffectiveTrial is always a CompleteTrial, and the two are possibly the same records, because the tableau did not settle whether a CompleteTrial can be outside EffectiveTrial. | Not settled, CompleteTrial and EffectiveTrial together: no clash found, but the tableau did not reason about: this.efficacy (derived) >= this.protocol.efficacyThreshold; count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.c...<br>Not settled, CompleteTrial outside EffectiveTrial: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.controlPlots) >= this.protocol.plotsPerArm; this.efficacy (de...<br>Proven impossible, EffectiveTrial outside CompleteTrial: this must be a CompleteTrial (from part 1, through the definition of EffectiveTrial), and must not be one (from part 2).<br>Not settled, outside both: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) < this.protocol.plotsPerArm |
| CompleteTrial | EvaluatedTrial | Not settled: whether CompleteTrial and EvaluatedTrial can overlap is not settled; whether CompleteTrial is always an EvaluatedTrial is not settled; whether EvaluatedTrial is always a CompleteTrial is not settled; whether a record can be in neither is not settled. | Not settled, CompleteTrial and EvaluatedTrial together: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.controlPlots) >= this.protocol.plotsPerArm<br>Not settled, CompleteTrial outside EvaluatedTrial: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.controlPlots) >= this.protocol.plotsPerArm<br>Not settled, EvaluatedTrial outside CompleteTrial: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) < this.protocol.plotsPerArm<br>Not settled, outside both: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) < this.protocol.plotsPerArm |
| CompleteTrial | ActiveTrial | Not settled: whether CompleteTrial and ActiveTrial can overlap is not settled; whether CompleteTrial is always an ActiveTrial is not settled; whether ActiveTrial is always a CompleteTrial is not settled; whether a record can be in neither is not settled. | Not settled, CompleteTrial and ActiveTrial together: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.controlPlots) >= this.protocol.plotsPerArm<br>Not settled, CompleteTrial outside ActiveTrial: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.controlPlots) >= this.protocol.plotsPerArm<br>Not settled, ActiveTrial outside CompleteTrial: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) < this.protocol.plotsPerArm<br>Not settled, outside both: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) < this.protocol.plotsPerArm |
| CompleteTrial | CompromisedTrial | Not settled: whether CompleteTrial and CompromisedTrial can overlap is not settled; whether CompleteTrial is always a CompromisedTrial is not settled; whether CompromisedTrial is always a CompleteTrial is not settled; whether a record can be in neither is not settled. | Not settled, CompleteTrial and CompromisedTrial together: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.controlPlots) >= this.protocol.plotsPerArm<br>Not settled, CompleteTrial outside CompromisedTrial: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.controlPlots) >= this.protocol.plotsPerArm<br>Not settled, CompromisedTrial outside CompleteTrial: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) < this.protocol.plotsPerArm<br>Not settled, outside both: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) < this.protocol.plotsPerArm |
| EffectiveTrial | EvaluatedTrial | Not settled: whether EffectiveTrial and EvaluatedTrial can overlap is not settled; whether EffectiveTrial is always an EvaluatedTrial is not settled; whether EvaluatedTrial is always an EffectiveTrial is not settled; whether a record can be in neither is not settled. | Not settled, EffectiveTrial and EvaluatedTrial together: no clash found, but the tableau did not reason about: this.efficacy (derived) >= this.protocol.efficacyThreshold; count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.c...<br>Not settled, EffectiveTrial outside EvaluatedTrial: no clash found, but the tableau did not reason about: this.efficacy (derived) >= this.protocol.efficacyThreshold; count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.c...<br>Not settled, EvaluatedTrial outside EffectiveTrial: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) < this.protocol.plotsPerArm<br>Not settled, outside both: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) < this.protocol.plotsPerArm |
| EffectiveTrial | ActiveTrial | Not settled: whether EffectiveTrial and ActiveTrial can overlap is not settled; whether EffectiveTrial is always an ActiveTrial is not settled; whether ActiveTrial is always an EffectiveTrial is not settled; whether a record can be in neither is not settled. | Not settled, EffectiveTrial and ActiveTrial together: no clash found, but the tableau did not reason about: this.efficacy (derived) >= this.protocol.efficacyThreshold; count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.c...<br>Not settled, EffectiveTrial outside ActiveTrial: no clash found, but the tableau did not reason about: this.efficacy (derived) >= this.protocol.efficacyThreshold; count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.c...<br>Not settled, ActiveTrial outside EffectiveTrial: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) < this.protocol.plotsPerArm<br>Not settled, outside both: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) < this.protocol.plotsPerArm |
| EffectiveTrial | CompromisedTrial | Not settled: whether EffectiveTrial and CompromisedTrial can overlap is not settled; whether EffectiveTrial is always a CompromisedTrial is not settled; whether CompromisedTrial is always an EffectiveTrial is not settled; whether a record can be in neither is not settled. | Not settled, EffectiveTrial and CompromisedTrial together: no clash found, but the tableau did not reason about: this.efficacy (derived) >= this.protocol.efficacyThreshold; count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.c...<br>Not settled, EffectiveTrial outside CompromisedTrial: no clash found, but the tableau did not reason about: this.efficacy (derived) >= this.protocol.efficacyThreshold; count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.c...<br>Not settled, CompromisedTrial outside EffectiveTrial: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) < this.protocol.plotsPerArm<br>Not settled, outside both: no clash found, but the tableau did not reason about: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) < this.protocol.plotsPerArm |
| EvaluatedTrial | ActiveTrial | EvaluatedTrial and ActiveTrial never overlap. | Proven impossible, EvaluatedTrial and ActiveTrial together: this must have no GreenhouseResult records related to it (from part 2, through the definition of ActiveTrial), but a GreenhouseResult of this is required (from part 1, through the definition of EvaluatedTrial).<br>Shown possible, EvaluatedTrial outside ActiveTrial: a sketch of 2 records (GreenhouseTrial, GreenhouseResult)<br>Shown possible, ActiveTrial outside EvaluatedTrial: a sketch of 2 records (GreenhouseTrial, Treatment)<br>Shown possible, outside both: a sketch of 1 record (GreenhouseTrial) |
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
| ApplicableCorrection | RefusedCorrection | ApplicableCorrection and RefusedCorrection split the records between them: every record is in exactly one of the two. | Proven impossible, ApplicableCorrection and RefusedCorrection together: this.observation must be a LockedObservation (from part 2, through the definition of RefusedCorrection), and must not be one (from part 1, through the definition of ApplicableCorrection).<br>Shown possible, ApplicableCorrection outside RefusedCorrection: a sketch of 5 records (CorrectObservation, PlotObservation, GreenhousePlot, GreenhouseTrial, Treatment)<br>Shown possible, RefusedCorrection outside ApplicableCorrection: a sketch of 6 records (CorrectObservation, PlotObservation, GreenhousePlot, GreenhouseTrial, GreenhouseResult, Treatment)<br>Proven impossible, outside both: this.observation must be a LockedObservation (from part 1, through the negation of the definition of ApplicableCorrection), and must not be one (from part 2, through the negation of the definition of RefusedCorrection). |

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
| ApplicableVoid | RefusedVoid | ApplicableVoid and RefusedVoid split the records between them: every record is in exactly one of the two. | Proven impossible, ApplicableVoid and RefusedVoid together: this.observation must be a LockedObservation (from part 2, through the definition of RefusedVoid), and must not be one (from part 1, through the definition of ApplicableVoid).<br>Shown possible, ApplicableVoid outside RefusedVoid: a sketch of 5 records (VoidObservation, PlotObservation, GreenhousePlot, GreenhouseTrial, Treatment)<br>Shown possible, RefusedVoid outside ApplicableVoid: a sketch of 6 records (VoidObservation, PlotObservation, GreenhousePlot, GreenhouseTrial, GreenhouseResult, Treatment)<br>Proven impossible, outside both: this.observation must be a LockedObservation (from part 1, through the negation of the definition of ApplicableVoid), and must not be one (from part 2, through the negation of the definition of RefusedVoid). |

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
| ApplicableMove | RefusedMove | ApplicableMove and RefusedMove split the records between them: every record is in exactly one of the two. | Proven impossible, ApplicableMove and RefusedMove together: this.plot must be a TreatedPlot (from part 2, through the definition of RefusedMove), and must not be one (from part 1, through the definition of ApplicableMove).<br>Shown possible, ApplicableMove outside RefusedMove: a sketch of 3 records (MovePlot, GreenhousePlot, GreenhouseTrial)<br>Shown possible, RefusedMove outside ApplicableMove: a sketch of 4 records (MovePlot, GreenhousePlot, GreenhouseTrial, Treatment)<br>Proven impossible, outside both: this.plot must be a TreatedPlot (from part 1, through the negation of the definition of ApplicableMove), and must not be one (from part 2, through the negation of the definition of RefusedMove). |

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
| OpenExcursion | ClosableExcursion | ClosableExcursion is always an OpenExcursion, and strictly so: some OpenExcursion is not a ClosableExcursion. | Shown possible, OpenExcursion and ClosableExcursion together: a sketch of 2 records (ClimateExcursion, Greenhouse)<br>Shown possible, OpenExcursion outside ClosableExcursion: a sketch of 2 records (ClimateExcursion, Greenhouse)<br>Proven impossible, ClosableExcursion outside OpenExcursion: this must be an OpenExcursion (from part 1, through the definition of ClosableExcursion), and must not be one (from part 2).<br>Shown possible, outside both: a sketch of 2 records (ClimateExcursion, ExcursionEnd) |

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
| ApprovedFieldRequest | RefusedFieldRequest | ApprovedFieldRequest and RefusedFieldRequest split the records between them: every record is in exactly one of the two. | Proven impossible, ApprovedFieldRequest and RefusedFieldRequest together: a GreenhouseResult.trial.pathogen == this.pathogen must hold (from part 1, through the definition of ApprovedFieldRequest), and a GreenhouseResult.trial.pathogen != this.pathogen must hold (from part 2, through the de...<br>Not settled, ApprovedFieldRequest outside RefusedFieldRequest: no clash found, but the tableau did not reason about: a GreenhouseResult.trial.peptide == this.peptide; a GreenhouseResult.trial.pathogen == this.pathogen<br>Shown possible, RefusedFieldRequest outside ApprovedFieldRequest: a sketch of 1 record (RequestFieldTrial)<br>Proven impossible, outside both: a GreenhouseResult.trial.pathogen == this.pathogen must hold (from part 2, through the negation of the definition of RefusedFieldRequest), and a GreenhouseResult.trial.pathogen != this.pathogen must hold (from part 1,... |

### Diagram

```mermaid
graph TD
  ApprovedFieldRequest["ApprovedFieldRequest"]
  RefusedFieldRequest["RefusedFieldRequest"]
  ApprovedFieldRequest -. split .- RefusedFieldRequest
```

## FieldTrial

FieldTrial has 6 refinements. 2 refinements are always cases of another, 5 pairs partly overlap, 8 pairs are not settled.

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
| PermittedTrial | PlantedTrial | Not settled: whether PermittedTrial and PlantedTrial can overlap is not settled; whether PermittedTrial is always a PlantedTrial is not settled; PlantedTrial can be outside PermittedTrial, as shown; a record can be in neither, as shown. | Not settled, PermittedTrial and PlantedTrial together: no clash found, but the tableau did not reason about: a Permit of this.site.crop == this.crop<br>Not settled, PermittedTrial outside PlantedTrial: no clash found, but the tableau did not reason about: a Permit of this.site.crop == this.crop<br>Shown possible, PlantedTrial outside PermittedTrial: a sketch of 3 records (FieldTrial, Planting, FieldSite)<br>Shown possible, outside both: a sketch of 2 records (FieldTrial, FieldSite) |
| PermittedTrial | NeverScouted | Not settled: whether PermittedTrial and NeverScouted can overlap is not settled; whether PermittedTrial is always a NeverScouted is not settled; NeverScouted can be outside PermittedTrial, as shown; a record can be in neither, as shown. | Not settled, PermittedTrial and NeverScouted together: no clash found, but the tableau did not reason about: a Permit of this.site.crop == this.crop<br>Not settled, PermittedTrial outside NeverScouted: no clash found, but the tableau did not reason about: a Permit of this.site.crop == this.crop<br>Shown possible, NeverScouted outside PermittedTrial: a sketch of 4 records (FieldTrial, FieldPlot, Planting, FieldSite)<br>Shown possible, outside both: a sketch of 2 records (FieldTrial, FieldSite) |
| PermittedTrial | HarvestedTrial | Not settled: whether PermittedTrial and HarvestedTrial can overlap is not settled; whether PermittedTrial is always a HarvestedTrial is not settled; HarvestedTrial can be outside PermittedTrial, as shown; a record can be in neither, as shown. | Not settled, PermittedTrial and HarvestedTrial together: no clash found, but the tableau did not reason about: a Permit of this.site.crop == this.crop<br>Not settled, PermittedTrial outside HarvestedTrial: no clash found, but the tableau did not reason about: a Permit of this.site.crop == this.crop<br>Shown possible, HarvestedTrial outside PermittedTrial: a sketch of 4 records (FieldTrial, FieldPlot, FieldSite, Harvest)<br>Shown possible, outside both: a sketch of 2 records (FieldTrial, FieldSite) |
| PermittedTrial | SuccessfulFieldTrial | Not settled: whether PermittedTrial and SuccessfulFieldTrial can overlap is not settled; whether PermittedTrial is always a SuccessfulFieldTrial is not settled; whether SuccessfulFieldTrial is always a PermittedTrial is not settled; a record can be in neither, as shown. | Not settled, PermittedTrial and SuccessfulFieldTrial together: no clash found, but the tableau did not reason about: this.yieldGain (derived) >= this.protocol.yieldGainThreshold; a Permit of this.site.crop == this.crop<br>Not settled, PermittedTrial outside SuccessfulFieldTrial: no clash found, but the tableau did not reason about: a Permit of this.site.crop == this.crop<br>Not settled, SuccessfulFieldTrial outside PermittedTrial: no clash found, but the tableau did not reason about: this.yieldGain (derived) >= this.protocol.yieldGainThreshold<br>Shown possible, outside both: a sketch of 2 records (FieldTrial, FieldSite) |
| PermittedTrial | HaltedTrial | Not settled: whether PermittedTrial and HaltedTrial can overlap is not settled; whether PermittedTrial is always a HaltedTrial is not settled; HaltedTrial can be outside PermittedTrial, as shown; a record can be in neither, as shown. | Not settled, PermittedTrial and HaltedTrial together: no clash found, but the tableau did not reason about: a Permit of this.site.crop == this.crop<br>Not settled, PermittedTrial outside HaltedTrial: no clash found, but the tableau did not reason about: a Permit of this.site.crop == this.crop<br>Shown possible, HaltedTrial outside PermittedTrial: a sketch of 4 records (FieldTrial, FieldPlot, PhytotoxicityReport, FieldSite)<br>Shown possible, outside both: a sketch of 2 records (FieldTrial, FieldSite) |
| PlantedTrial | NeverScouted | NeverScouted is always a PlantedTrial, and strictly so: some PlantedTrial is not a NeverScouted. | Shown possible, PlantedTrial and NeverScouted together: a sketch of 3 records (FieldTrial, Planting, FieldPlot)<br>Shown possible, PlantedTrial outside NeverScouted: a sketch of 2 records (FieldTrial, Planting)<br>Proven impossible, NeverScouted outside PlantedTrial: this must be a PlantedTrial (from part 1, through the definition of NeverScouted), and must not be one (from part 2).<br>Shown possible, outside both: a sketch of 1 record (FieldTrial) |
| PlantedTrial | HarvestedTrial | PlantedTrial and HarvestedTrial partly overlap. | Shown possible, PlantedTrial and HarvestedTrial together: a sketch of 4 records (FieldTrial, Planting, FieldPlot, Harvest)<br>Shown possible, PlantedTrial outside HarvestedTrial: a sketch of 2 records (FieldTrial, Planting)<br>Shown possible, HarvestedTrial outside PlantedTrial: a sketch of 3 records (FieldTrial, FieldPlot, Harvest)<br>Shown possible, outside both: a sketch of 1 record (FieldTrial) |
| PlantedTrial | SuccessfulFieldTrial | Not settled: whether PlantedTrial and SuccessfulFieldTrial can overlap is not settled; PlantedTrial can be outside SuccessfulFieldTrial, as shown; whether SuccessfulFieldTrial is always a PlantedTrial is not settled; a record can be in neither, as shown. | Not settled, PlantedTrial and SuccessfulFieldTrial together: no clash found, but the tableau did not reason about: this.yieldGain (derived) >= this.protocol.yieldGainThreshold<br>Shown possible, PlantedTrial outside SuccessfulFieldTrial: a sketch of 2 records (FieldTrial, Planting)<br>Not settled, SuccessfulFieldTrial outside PlantedTrial: no clash found, but the tableau did not reason about: this.yieldGain (derived) >= this.protocol.yieldGainThreshold<br>Shown possible, outside both: a sketch of 1 record (FieldTrial) |
| PlantedTrial | HaltedTrial | PlantedTrial and HaltedTrial partly overlap. | Shown possible, PlantedTrial and HaltedTrial together: a sketch of 4 records (FieldTrial, Planting, FieldPlot, PhytotoxicityReport)<br>Shown possible, PlantedTrial outside HaltedTrial: a sketch of 2 records (FieldTrial, Planting)<br>Shown possible, HaltedTrial outside PlantedTrial: a sketch of 3 records (FieldTrial, FieldPlot, PhytotoxicityReport)<br>Shown possible, outside both: a sketch of 1 record (FieldTrial) |
| NeverScouted | HarvestedTrial | NeverScouted and HarvestedTrial partly overlap. | Shown possible, NeverScouted and HarvestedTrial together: a sketch of 4 records (FieldTrial, FieldPlot, Planting, Harvest)<br>Shown possible, NeverScouted outside HarvestedTrial: a sketch of 4 records (FieldTrial, FieldPlot, Planting, FieldPlot)<br>Shown possible, HarvestedTrial outside NeverScouted: a sketch of 3 records (FieldTrial, FieldPlot, Harvest)<br>Shown possible, outside both: a sketch of 1 record (FieldTrial) |
| NeverScouted | SuccessfulFieldTrial | Not settled: whether NeverScouted and SuccessfulFieldTrial can overlap is not settled; NeverScouted can be outside SuccessfulFieldTrial, as shown; whether SuccessfulFieldTrial is always a NeverScouted is not settled; a record can be in neither, as shown. | Not settled, NeverScouted and SuccessfulFieldTrial together: no clash found, but the tableau did not reason about: this.yieldGain (derived) >= this.protocol.yieldGainThreshold<br>Shown possible, NeverScouted outside SuccessfulFieldTrial: a sketch of 4 records (FieldTrial, FieldPlot, Planting, FieldPlot)<br>Not settled, SuccessfulFieldTrial outside NeverScouted: no clash found, but the tableau did not reason about: this.yieldGain (derived) >= this.protocol.yieldGainThreshold<br>Shown possible, outside both: a sketch of 1 record (FieldTrial) |
| NeverScouted | HaltedTrial | NeverScouted and HaltedTrial partly overlap. | Shown possible, NeverScouted and HaltedTrial together: a sketch of 5 records (FieldTrial, FieldPlot, FieldPlot, PhytotoxicityReport, Planting)<br>Shown possible, NeverScouted outside HaltedTrial: a sketch of 3 records (FieldTrial, FieldPlot, Planting)<br>Shown possible, HaltedTrial outside NeverScouted: a sketch of 3 records (FieldTrial, FieldPlot, PhytotoxicityReport)<br>Shown possible, outside both: a sketch of 1 record (FieldTrial) |
| HarvestedTrial | SuccessfulFieldTrial | SuccessfulFieldTrial is always a HarvestedTrial, and the two are possibly the same records, because the tableau did not settle whether a HarvestedTrial can be outside SuccessfulFieldTrial. | Not settled, HarvestedTrial and SuccessfulFieldTrial together: no clash found, but the tableau did not reason about: this.yieldGain (derived) >= this.protocol.yieldGainThreshold<br>Not settled, HarvestedTrial outside SuccessfulFieldTrial: no clash found, but the tableau did not reason about: this.yieldGain (derived) < this.protocol.yieldGainThreshold<br>Proven impossible, SuccessfulFieldTrial outside HarvestedTrial: this must be a HarvestedTrial (from part 1, through the definition of SuccessfulFieldTrial), and must not be one (from part 2).<br>Shown possible, outside both: a sketch of 1 record (FieldTrial) |
| HarvestedTrial | HaltedTrial | HarvestedTrial and HaltedTrial partly overlap. | Shown possible, HarvestedTrial and HaltedTrial together: a sketch of 4 records (FieldTrial, FieldPlot, PhytotoxicityReport, Harvest)<br>Shown possible, HarvestedTrial outside HaltedTrial: a sketch of 3 records (FieldTrial, FieldPlot, Harvest)<br>Shown possible, HaltedTrial outside HarvestedTrial: a sketch of 4 records (FieldTrial, FieldPlot, PhytotoxicityReport, FieldPlot)<br>Shown possible, outside both: a sketch of 1 record (FieldTrial) |
| SuccessfulFieldTrial | HaltedTrial | Not settled: whether SuccessfulFieldTrial and HaltedTrial can overlap is not settled; whether SuccessfulFieldTrial is always a HaltedTrial is not settled; HaltedTrial can be outside SuccessfulFieldTrial, as shown; a record can be in neither, as shown. | Not settled, SuccessfulFieldTrial and HaltedTrial together: no clash found, but the tableau did not reason about: this.yieldGain (derived) >= this.protocol.yieldGainThreshold<br>Not settled, SuccessfulFieldTrial outside HaltedTrial: no clash found, but the tableau did not reason about: this.yieldGain (derived) >= this.protocol.yieldGainThreshold<br>Shown possible, HaltedTrial outside SuccessfulFieldTrial: a sketch of 4 records (FieldTrial, FieldPlot, PhytotoxicityReport, FieldPlot)<br>Shown possible, outside both: a sketch of 1 record (FieldTrial) |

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
| DoneTask | OpenTask | DoneTask and OpenTask split the records between them: every record is in exactly one of the two. | Proven impossible, DoneTask and OpenTask together: this.plotsPending == 0 (from part 1, through the definition of DoneTask) and this.plotsPending > 0 (from part 2, through the definition of OpenTask), where this.plotsPending = (count(#1 GreenhousePlot related to this....<br>Not settled, DoneTask outside OpenTask: no clash found, but the tableau did not reason about: this.plotsPending (= (count(#1 GreenhousePlot related to this.trial by GreenhousePlot.trial where at most 0 of #2 PlotObservation related to #1 by PlotObservation.plot where #2.dayAfterTreatment >= this.dayMark) + cou...<br>Not settled, OpenTask outside DoneTask: no clash found, but the tableau did not reason about: this.plotsPending (= (count(#1 GreenhousePlot related to this.trial by GreenhousePlot.trial where at most 0 of #2 PlotObservation related to #1 by PlotObservation.plot where #2.dayAfterTreatment >= this.dayMark) + cou...<br>Proven impossible, outside both: this.plotsPending != 0 (from part 1, through the negation of the definition of DoneTask) and this.plotsPending <= 0 (from part 2, through the negation of the definition of OpenTask), together with the fact that a coun... |
| DoneTask | OverdueTask | DoneTask and OverdueTask never overlap. | Proven impossible, DoneTask and OverdueTask together: this.plotsPending == 0 (from part 1, through the definition of DoneTask) and this.plotsPending > 0 (from part 2, through the definition of OpenTask, through the definition of OverdueTask), where this.plotsPending = (c...<br>Not settled, DoneTask outside OverdueTask: no clash found, but the tableau did not reason about: this.plotsPending (= (count(#1 GreenhousePlot related to this.trial by GreenhousePlot.trial where at most 0 of #2 PlotObservation related to #1 by PlotObservation.plot where #2.dayAfterTreatment >= this.dayMark) + cou...<br>Not settled, OverdueTask outside DoneTask: no clash found, but the tableau did not reason about: this.plotsPending (= (count(#1 GreenhousePlot related to this.trial by GreenhousePlot.trial where at most 0 of #2 PlotObservation related to #1 by PlotObservation.plot where #2.dayAfterTreatment >= this.dayMark) + cou...<br>Not settled, outside both: no clash found, but the tableau did not reason about: this.plotsPending (= (count(#1 GreenhousePlot related to this.trial by GreenhousePlot.trial where at most 0 of #2 PlotObservation related to #1 by PlotObservation.plot where #2.dayAfterTreatment >= this.dayMark) + cou... |
| OpenTask | OverdueTask | OverdueTask is always an OpenTask, and the two are possibly the same records, because the tableau did not settle whether an OpenTask can be outside OverdueTask. | Not settled, OpenTask and OverdueTask together: no clash found, but the tableau did not reason about: this.plotsPending (= (count(#1 GreenhousePlot related to this.trial by GreenhousePlot.trial where at most 0 of #2 PlotObservation related to #1 by PlotObservation.plot where #2.dayAfterTreatment >= this.dayMark) + cou...<br>Not settled, OpenTask outside OverdueTask: no clash found, but the tableau did not reason about: this.plotsPending (= (count(#1 GreenhousePlot related to this.trial by GreenhousePlot.trial where at most 0 of #2 PlotObservation related to #1 by PlotObservation.plot where #2.dayAfterTreatment >= this.dayMark) + cou...<br>Proven impossible, OverdueTask outside OpenTask: this must be an OpenTask (from part 1, through the definition of OverdueTask), and must not be one (from part 2).<br>Not settled, outside both: no clash found, but the tableau did not reason about: this.plotsPending (= (count(#1 GreenhousePlot related to this.trial by GreenhousePlot.trial where at most 0 of #2 PlotObservation related to #1 by PlotObservation.plot where #2.dayAfterTreatment >= this.dayMark) + cou... |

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
| ApplicableReschedule | RefusedReschedule | ApplicableReschedule and RefusedReschedule split the records between them: every record is in exactly one of the two. | Proven impossible, ApplicableReschedule and RefusedReschedule together: this.task must be a DoneTask (from part 2, through the definition of RefusedReschedule), and must not be one (from part 1, through the definition of ApplicableReschedule).<br>Not settled, ApplicableReschedule outside RefusedReschedule: no clash found, but the tableau did not reason about: this.task.plotsPending (= (count(#1 GreenhousePlot related to this.task.trial by GreenhousePlot.trial where at most 0 of #2 PlotObservation related to #1 by PlotObservation.plot where #2.dayAfterTreatment >= this.task...<br>Not settled, RefusedReschedule outside ApplicableReschedule: no clash found, but the tableau did not reason about: this.task.plotsPending (= (count(#1 GreenhousePlot related to this.task.trial by GreenhousePlot.trial where at most 0 of #2 PlotObservation related to #1 by PlotObservation.plot where #2.dayAfterTreatment >= this.task...<br>Proven impossible, outside both: this.task must be a DoneTask (from part 1, through the negation of the definition of ApplicableReschedule), and must not be one (from part 2, through the negation of the definition of RefusedReschedule). |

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
| ApplicableCancel | RefusedCancel | ApplicableCancel and RefusedCancel split the records between them: every record is in exactly one of the two. | Proven impossible, ApplicableCancel and RefusedCancel together: this.task must be a DoneTask (from part 2, through the definition of RefusedCancel), and must not be one (from part 1, through the definition of ApplicableCancel).<br>Not settled, ApplicableCancel outside RefusedCancel: no clash found, but the tableau did not reason about: this.task.plotsPending (= (count(#1 GreenhousePlot related to this.task.trial by GreenhousePlot.trial where at most 0 of #2 PlotObservation related to #1 by PlotObservation.plot where #2.dayAfterTreatment >= this.task...<br>Not settled, RefusedCancel outside ApplicableCancel: no clash found, but the tableau did not reason about: this.task.plotsPending (= (count(#1 GreenhousePlot related to this.task.trial by GreenhousePlot.trial where at most 0 of #2 PlotObservation related to #1 by PlotObservation.plot where #2.dayAfterTreatment >= this.task...<br>Proven impossible, outside both: this.task must be a DoneTask (from part 1, through the negation of the definition of ApplicableCancel), and must not be one (from part 2, through the negation of the definition of RefusedCancel). |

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
