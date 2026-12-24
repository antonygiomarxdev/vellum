# REQ-5: The model that reviews documents before approval

Status: Accepted

## Summary

The owner wants a fresh reader to look for gaps in a document before he is asked to approve it. Answered by the short path: the project configuration names the model, `claude-sonnet-5-6`. The first round reads PRODUCT, the home PRD and one FRD, to learn what a review takes before the other 12.

Last change: 2026-12-24, accepted with the short path

Short path: .scriptorium/config.json

## Who asked and when
Antony, the owner, 2026-12-24.

## What they said
> Pregúntale a scriptorium

Scriptorium recommended Sonnet 5.6. Asked whether to configure it and review the first three documents, he said:

> lo otro pues hacelo

## The problem behind it
The checks read only the form of a document. Gaps reach the owner, who then approves a document that is not complete.

## Evidence
In Scriptorium's own trial, Sonnet 5.6 found 27 of 30 planted errors and Opus 5.6 found 25, at a higher price. FRD-12 of the home has had no independent review.

## Decision
Accepted. The model is `claude-sonnet-5-6`. After the first round the owner decides whether the other 12 FRDs follow.
