# REQ-4: The tool that writes the code

Status: Accepted

## Summary

The owner wants the code of each spec written by pi, driven by a cheaper agent, while Claude decides, reviews and commits. Answered by the short path: one configuration file that also names the branch flow and leaves every merge to the owner.

Last change: 2026-12-21, accepted with the short path

Short path: .augur/config.json

## Who asked and when
Antony, the owner, 2026-12-21.

## What they said
> Por debajo usan a pi cierto?

They were told that pi was not set up here, and said yes to setting it up.

## The problem behind it
Without the file no tool is chosen, so work falls to the most expensive model.

## Evidence
On 2026-12-21 three documents agents ran on the lead's own model because no tool was set.

## Decision
Accepted (D-30). Product, UX and technical documents stay with Claude; pi writes code and tests; a reviewer who did not write the code checks it.
