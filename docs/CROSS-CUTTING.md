# Cross-cutting concerns

Every FRD answers each row: applies (how) or "n/a: <reason>".

| ID | Concern | Rule | Check |
|---|---|---|---|
| CC-1 | Security | Vellum asks only for the permissions a launcher needs and notification access; never an accessibility service. | Set in the cross-cutting TP |
| CC-2 | Privacy | Notification content stays on the device and is never written to disk or logs. | Set in the cross-cutting TP |
| CC-3 | Accessibility | Every control has a content description; text follows the system font scale; motion is off when the system asks to remove animations. | Set in the cross-cutting TP |
| CC-4 | Languages | Interface strings exist in English and Spanish from the first build; documents, code and commits are in English (L-1). | Set in the cross-cutting TP |
| CC-5 | Performance budget | Page swipes and app opens run at the display refresh rate with under 1% janky frames on the Pixel 9 Pro XL. | Set in the cross-cutting TP |
