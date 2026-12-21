# REQ-2: Repository setup for agents

Status: Accepted

## Summary

The owner asked for the repository to be created with the Scriptorium documents, so later work in Claude Code starts from them. Answered by the short path: a README for people and a CLAUDE.md for agents.

Last change: 2026-12-21, accepted with the short path

Short path: README.md
Short path: CLAUDE.md

## Who asked and when
Antony, the owner, 2026-12-21, in the design thread.

## What they said
> Hagámoslo con Kotlin entonces, armate el repo, y la documentación con el formato de Scriptorium.

## The problem behind it
Without a README and agent instructions at the root, a new session cannot tell where the product is described or which rules apply.

## Evidence
One repository, created 2026-12-21, empty until this change.

## Decision
Accepted. The two root files point to the chain under `docs/` and carry no product rule of their own.
