# Project development rules

- Keep code, comments, documentation, interface text and commit messages in English.
- Prefer simple loops, small methods and descriptive names suitable for a junior developer.
- Do not obfuscate code or add unrelated comments.
- Do not use standard Java collections, maps, streams or arrays as application data stores.
- Use custom linked structures. Keep business data separate from JavaFX controls.
- Maintain `docs/SYSTEM_DESIGN.md` when the model or business rules change.
- Maintain `docs/DEVELOPMENT_LOG.md` for each completed development step.
- Keep implemented features separate from planned features in documentation.
- Write meaningful JUnit tests before implementing new business rules where practical.
- Run `mvn verify` before a commit when the environment supports it. Report blockers honestly.
- Every commit needs an English subject and a detailed English body explaining
  the problem, changes, validation and any remaining limitations.
- Do not claim that tests or CI passed without execution evidence.
- Do not include private guest information, generated build output or local data files in Git.
