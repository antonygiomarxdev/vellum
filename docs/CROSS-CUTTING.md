# Cross-cutting concerns

Every FRD answers each row: applies (how) or "n/a: <reason>".

| ID | Concern | Rule | Check |
|---|---|---|---|
| CC-1 | Security | Vellum asks only for the permissions a launcher needs, notification access, calendar access for its Calendar widget (D-22), and contacts access for search, only after the user turns it on (D-38). Each access is optional; never an accessibility service. | Set in the cross-cutting TP |
| CC-2 | Privacy | Notification content stays on the device and is never written to disk or logs. | Set in the cross-cutting TP |
| CC-3 | Accessibility | Every control has a content description; text follows the system font scale; motion is off when the system asks to remove animations. | Set in the cross-cutting TP |
| CC-4 | Languages | Interface strings exist in English and Spanish from the first build; documents, code and commits are in English (L-1). | Set in the cross-cutting TP |
| CC-5 | Performance budget | Page swipes and app opens run at the display refresh rate with under 1% janky frames on the Pixel 9 Pro XL. | Set in the cross-cutting TP |
| CC-6 | iOS behavior | Each behavior is checked against Apple's guides and cites the page used; a difference from iOS names the decision or the non-goal that allows it. The guides are indexed in the [iOS behavior reference](research/ios-reference.md) (D-23). What they leave out is checked against published measures, pictures and videos of iOS, by the [check list](research/ios-check-list.md) (D-40). | Document review |
