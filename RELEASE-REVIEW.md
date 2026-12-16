# Release quality, privacy and security review

Copy for each release. Record the version, commit, platform, build, reviewer and date. For every item include a result and evidence, or explain why the check does not apply. Use synthetic test data.

## Quality and compatibility

- [ ] Verify a clean installation and upgrade from a previous release. For the first release, document why upgrade testing is inapplicable.
- [ ] Test critical workflows in airplane mode on first use and after restart. Check data persistence and recovery.
- [ ] Exercise supported platform versions and small and large screens in light and dark modes.
- [ ] Test enlarged text, screen reader labels, focus order and relevant keyboard or touch controls.
- [ ] Record applicable performance checks, known regressions and automated suite results.

## Privacy and security

- [ ] Check startup, idle, background and feature traffic. No background requests. Match every optional request to a user action and the documented destination and fields. Confirm assets and fonts are bundled.
- [ ] Compare packaged permissions with the approved list and previous release. Verify denial and revocation behavior.
- [ ] Verify local storage, secure handling of sensitive values, backup behavior, export and deletion.
- [ ] Inspect code, release artifacts and logs for credentials, signing keys and sensitive output. Record findings without copying secrets.
- [ ] Check direct and transitive dependencies for ads, tracking, analytics, telemetry, fingerprinting, third-party crash reporting and user data collection.
- [ ] Confirm pinned versions, lockfiles where supported, maintenance status, vulnerability review, compatible licenses and notices.
- [ ] Compare actual behavior with the privacy policy and store disclosures.

## Decision

Record unresolved findings, remediation and any explicitly approved exceptions. Include scope, reason, alternatives, mitigations, owner approval date and review point. Never waive the founding promises. Hold publication if required checks remain unverified or findings remain unresolved. Record explicit owner approval for this release before publishing.
