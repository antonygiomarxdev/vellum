# Developing Vellum

Vellum is an Android launcher. Read [docs/PRODUCT.md](docs/PRODUCT.md) and [docs/DECISIONS.md](docs/DECISIONS.md) first.

- Documents follow the Scriptorium chain (plugin: `/plugin install scriptorium --marketplace antonygiomarxdev/scriptorium`). `/scriptorium:status` shows what is next. No code before an approved spec; only the owner approves.
- Behavior copies iOS (PRODUCT principle 1); the look never copies Apple (principle 2). A new behavior needs an owner decision recorded in DECISIONS.md the same day.
- Stack: Kotlin and Jetpack Compose (D-16). GitHub Actions builds the APK.
- English for code, docs and commits (L-1). Interface strings in English and Spanish.
- Commits: Conventional Commits, small.
- Git: `feature/<topic>` from `develop`, back by pull request with a merge commit, never squash or rebase. `release/0.x` and `hotfix/0.x.y` go to `main` and `develop`, with a tag and an APK. Only the owner merges (D-24, D-28).
- Check each behavior against [Apple's guides](docs/research/ios-reference.md) and cite the page (CC-6).
