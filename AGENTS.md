Read PRODUCT.md, STATUS.md and ROADMAP.md first. The owner approves scope and design. Validate core tasks offline, permissions, accessibility and network behavior. No ads, tracking or collection of user data. Keep all features free. Update STATUS.md with evidence and next steps.

Follow the architecture decision in PRODUCT.md. Separate UI and business logic, give each state value one owner and prefer immutable updates. Handle empty, loading and error states. Centralize tokens and localized strings. Keep dependencies minimal. Document and run the platform build, formatting, lint and test commands.

Maintain unit, integration and critical UI tests alongside features. Add regression tests for reproducible fixes. Target 80% business logic coverage and test all critical behavior. Use .github/pull_request_template.md before merging.

Prepare RELEASE-READINESS.md for each candidate with status counts, evidence and a release decision. Apply RELEASE-REVIEW.md before publication. No background requests, remote assets, advertising SDKs, analytics, telemetry, fingerprinting or third-party crash reporting. Bundle fonts locally. Keep data local and provide export and deletion where applicable. Use secure storage for sensitive values. Prefer built-ins, pin dependencies and review transitive changes. Record any proposed exception for explicit owner approval without weakening the product promises.

After initialization, use PRs for all changes to main. Use Conventional Commits and PR titles. Squash by default after owner approval. Verify bot attribution and the reviewed head before removing merged remote feature branches. Generate changelogs per platform from merged history and use independent semantic versions with platform-prefixed tags.

Use only verified yellowdramatic-bot[bot] tooling for this repository. Stop Git writes if unavailable. Never use personal credentials. Get approval for merges, releases, posts, spending and destructive changes. Keep private studio files and keys outside the app.

After decisions, releases, updates and withdrawals, record the impact on the studio website in STATUS.md. Include affected pages, current public evidence and pending edits, or explain why nothing changes. Hand off to the private studio for preview and publication approval. Never copy private registry data into this repository.
