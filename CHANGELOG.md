# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project adheres
to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## 6.2.0

### Fixed

- Synchronize the demo data with the core business service by adding the suspended demo partner and support the `SUSPENDED` business partner identity status

## 6.1.11

### Changed

- Upgrade ch.admin.bit.jeap:jeap-spring-boot-parent from 44.3.0 to 44.6.1

### Fixed

- Override commons-codec:commons-codec to 1.23.0 to remediate SNYK-JAVA-COMMONSCODEC-22391319 (high)
- Override npm needle to ^3.5.3 (less) and ^2.9.2 (probe-image-size) to remediate SNYK-JS-NEEDLE-24922350, SNYK-JS-NEEDLE-24922351 (high) and SNYK-JS-NEEDLE-24922354 (critical)
- Override npm serialize-javascript to ^7.1.6 to remediate SNYK-JS-SERIALIZEJAVASCRIPT-24922338 and SNYK-JS-SERIALIZEJAVASCRIPT-24922348 (high)
- Override npm ws to ^8.23.4 to remediate SNYK-JS-WS-24922366, SNYK-JS-WS-24922369, SNYK-JS-WS-24922372 and SNYK-JS-WS-24922375 (high)
- Override npm minimatch to ^11.0.31 to remediate SNYK-JS-MINIMATCH-24922290, SNYK-JS-MINIMATCH-24922292 and SNYK-JS-MINIMATCH-25031286 (high) and update @isaacs/nonrecursive-glob-match to 1.1.14 to remediate SNYK-JS-ISAACSNONRECURSIVEGLOBMATCH-25031287 (high)

### Removed

- Remove the obsolete org.apache.httpcomponents.client5:httpclient5 dependency override from the POM now managed by the parent
- Remove the obsolete npm basic-ftp override now resolved to 6.2.8 by get-uri

## 6.1.10

### Added

- Add 21-day Snyk ignores for SNYK-JS-CSSSELECT-24785834, SNYK-JS-CSSSELECT-24789174 and SNYK-JS-HTTPPROXY-24788770 (no fixed version available)

### Fixed

- Override org.apache.httpcomponents.client5:httpclient5 to 5.6.6 to remediate SNYK-JAVA-ORGAPACHEHTTPCOMPONENTSCLIENT5-24872700 and SNYK-JAVA-ORGAPACHEHTTPCOMPONENTSCLIENT5-24872755 (critical)
- Override npm basic-ftp to ^6.2.7 to remediate SNYK-JS-BASICFTP-24789381 (high)

## 6.1.9

### Changed

- Upgrade ch.admin.bit.jeap:jeap-spring-boot-parent from 44.1.0 to 44.3.0
- Renew the Snyk ignore for SNYK-JS-FLAT-22148819 in both .snyk files until 2027-01-18
- Update msgpackr in the UI lockfile from 2.1.4 to 2.1.6

## 6.1.8

### Changed

- Upgrade ch.admin.bit.jeap:jeap-spring-boot-parent from 43.1.0 to 44.1.0

### Fixed

- Override commons-codec:commons-codec to 1.23.0 to remediate SNYK-JAVA-COMMONSCODEC-22391319 (high)
- Override npm undici to ^7.30.4 to remediate SNYK-JS-UNDICI-22291102 etc (critical)
- Override npm domutils to ^4.1.0 to remediate SNYK-JS-DOMUTILS-23745867 etc (high)
- Override npm http-proxy-middleware to ^3.0.11 to remediate SNYK-JS-HTTPPROXYMIDDLEWARE-23188842 (high)
- Override npm msgpackr to ^2.1.4 to remediate SNYK-JS-MSGPACKR-22744130 (high)
- Override npm open to ^11.0.0 to remediate SNYK-JS-OPEN-22112123 (high)
- Override npm webpack-dev-server to ^5.2.7 to remediate SNYK-JS-WEBPACKDEVSERVER-21431002 (high)
- Override npm websocket-driver to ^0.8.3 to remediate SNYK-JS-WEBSOCKETDRIVER-22743215 etc (high)

## 6.1.6

### Changed

- Upgrade ch.admin.bit.jeap:jeap-spring-boot-parent from 42.9.0 to 43.1.0

### Added

- Add deferred_message_header Flyway migration V6_2_0 required by jeap-messaging-outbox
- Provide OutboxMessageHeadersRepository in the sliced DataJpaTest configuration
- Add npm overrides for open ^11.0.0 and websocket-driver ^0.8.3 in swiyu-trust-management-ui/package.json and update package-lock.json

### Removed

- Remove obsolete jaxb-runtime, jaxb-core and txw2 CVE overrides now managed by the parent

## 6.1.7

### Fixed

- Fix Prometheus endpoint authentication property names to match Vault secret keys (MONITORING_BASIC_AUTH_USERNAME/PASSWORD instead of PROMETHEUS_USER/PASSWORD) [EID-5692]

## 6.1.5

### Changed

- Upgrade ch.admin.bit.jeap:jeap-spring-boot-parent from 42.8.0 to 42.9.0
- Remove the obsolete websocket-driver npm override

### Fixed

- Override tools.jackson.core:jackson-core and jackson-databind to 3.3.1 to remediate SNYK-JAVA-TOOLSJACKSONCORE-24426172 (high)
- Override com.fasterxml.jackson.core:jackson-core and jackson-databind to 2.23.1 to remediate SNYK-JAVA-COMFASTERXMLJACKSONCORE-24426171 (high)

## 6.1.4

### Changed

- Upgrade ch.admin.bit.jeap:jeap-spring-boot-parent from 42.7.0 to 42.8.0

### Fixed

- Upgrade org.glassfish.jaxb:jaxb-runtime, jaxb-core and txw2 from 4.0.9 to 4.0.10 to remediate SNYK-JAVA-ORGGLASSFISHJAXB-20883142 (CVE-2026-92877) and drop the Snyk ignore
- Upgrade webpack-dev-server from 5.2.7 to 6.3.0 to remediate SNYK-JS-OPEN-22112123 and drop the Snyk ignore

## 6.1.3

### Changed

- fixed uid or isStateActor flag gets overwritten in trust statement on renewal flow

## 6.1.2

### Fixed

- Load the UI stylesheet through a single render-blocking, hashed link instead of Angular's critical-CSS
  inlining. The inlining emitted `<link rel="stylesheet" ... onload="this.media='all'">`, whose inline event
  handler the strict jEAP Content-Security-Policy (`script-src 'self'`) blocks, leaving the deployed page
  unstyled (seen on DEV). Critical-CSS inlining is disabled for the production build in `angular.json`

## 6.1.1

### Changed

- Upgrade ch.admin.bit.jeap:jeap-spring-boot-parent from 42.6.1 to 42.7.0

## 6.1.0

### Added

- Remove the trust of a single DID or of all DIDs of a business partner:
  `POST /ui-api/v1/business-partner-identity/{id}/untrust-identifier` and `/untrust-all-identifiers` (EDITOR).
  Revokes the trust statements of the DIDs and deactivates the identity with its last DID.
- History entry `TRUSTED_IDENTIFIER_REMOVED` per untrusted DID, the DID is returned in the history

### Fixed

- Removing a protected verification authorization revokes the active PVA trust statements of all DIDs of the partner
  for that field (they stayed active until the next activation) and writes the history entry
  `PROTECTED_VERIFICATION_AUTHORIZATION_REMOVED`

## 6.0.5

### Changed

- Upgrade ch.admin.bit.jeap:jeap-spring-boot-parent from 42.6.0 to 42.6.1
- Remove the obsolete classgraph override: querydsl 7.8 now manages classgraph 6.0.3, which no longer
  triggers SNYK-JAVA-IOGITHUBCLASSGRAPH-23787338, -23787339 and -23787340

### Fixed

- Load Vault secrets from `/vault/secrets-extra/*.env` in entrypoint.sh (EID-6952): fixes HSM/Primus transport
  configuration for JWT signing

## 6.0.4

### Fixed

- Moved from custom Content-Security-Policy to the more strict jEAP default

## 6.0.3

### Changed

- Documentation updated for the Trust Protocol 1 removal: the domain model no longer shows the TP 1 entities and V1
  statement types and now includes BusinessPartner, BusinessPartnerView and DeleteBusinessPartnerTask, the TP 1
  MetadataV1 flow diagram is deleted, and the README configuration section matches application.yml

## 6.0.2

### Fixed

- Add ch.admin.bit.jeap:jeap-spring-boot-db-rhos-starter to evict pooled PostgreSQL connections that became
  read-only after a failover or switchover (SQLSTATE `25006`)
- upgraded to jeap-spring-boot-parent 42.6.0

## 6.0.1

### Changed

- Update the business partner identity events to the versions carrying the shared BusinessPartnerIdentityStatus with
  SUSPENDED: ti-business-partner-identity-activated-event 4.0.0, ti-business-partner-identity-deactivated-event 3.0.0,
  ti-business-partner-identity-updated-event 4.0.0

## 6.0.0

### Removed

- TP 1 support is removed

## 5.7.13

### Changed

- Renew the Snyk ignore for SNYK-JAVA-ORGGLASSFISHJAXB-20883142 (CVE-2026-92877, XXE in jaxb-core) to 2027-02-19; 4.0.9
  is still the latest release and no fix is published, re-verified on 2026-12-08

## 5.7.12

### Changed

- Upgrade the container base image from bit-base-images-docker-hosted.nexus.bit.admin.ch/bit/eclipse-temurin:
  25-jre-ubi9-minimal
  to bit-base-images-docker-hosted.nexus.bit.admin.ch/bit/eclipse-temurin:25-jre-ubi10-minimal

## 5.7.11

### Changed

- Upgrade ch.admin.bit.jeap:jeap-spring-boot-parent from 42.2.0 to 42.3.0
- Remove the stale CVE overrides that no longer apply and re-add the ones still required: the parent (42.3.0), via
  Spring Boot 4.2.0, still manages commons-codec 1.22.1 (SNYK-JAVA-COMMONSCODEC-22391319) and
  querydsl 7.8 still manages classgraph 5.0.0 (SNYK-JAVA-IOGITHUBCLASSGRAPH-23787340 et al.), so the
  commons-codec 1.23.0 and classgraph 5.0.3 overrides stay
- Trim the UI CVE overrides in package.json to the seven still required after re-resolving the dependency
  tree: @angular/build > undici ^7.30.4, @angular/build > domutils ^4.1.0, @angular/build >
  css-select ^7.0.0, http-proxy-middleware ^3.0.11, msgpackr ^2.1.4, webpack-dev-server 5.2.7 and
  websocket-driver ^0.8.3
- The flat (SNYK-JS-FLAT-22148819) and open (SNYK-JS-OPEN-22112123) findings remain ignored until
  2026-12-21 (no compatible fix); the jaxb-core XXE finding SNYK-JAVA-ORGGLASSFISHJAXB-20883142 remains
  ignored until 2026-12-21 (4.0.9 is the latest release)
- Re-scan the dependency tree (Maven and npm) and the container image with Snyk: no open high or critical
  findings

## 5.7.10

### Changed

- fixed ui build warnings and errors (were flodding build logs)

## 5.7.9

### Fixed

- Reject trust onboarding submissions whose organisation name contains a language code outside `default`,
  `de-CH`, `fr-CH`, `it-CH`, `en-CH` and `rm-CH` with the predefined partner note, and never approve them
  automatically either. This also rejects a renewal, which keeps the identity valid until its old expiry date
- Block approving a trust onboarding task whose submission carries such a language code, so no name outside
  the allowlist can be signed into the idTS

## 5.7.8

### Changed

- Upgrade the jEAP Spring Boot parent from 42.0.0 to 42.2.0
- Update openfeign querydsl from 7.7 to 7.8 and override classgraph to 5.0.3 (SNYK-JAVA-IOGITHUBCLASSGRAPH-23787338)
- Update the npm overrides: undici 7.30.4 (@angular/build, node-gyp) and 8.14.1 (jsdom), vite 7.3.8, domutils 4.1.0,
  postcss-selector-parser 7.1.8, msgpackr 2.1.4, http-proxy-middleware 4.2.2, websocket-driver 0.8.3, ws 8.23.1,
  axios 1.21.1, websocket-extensions 0.2.0 and webpack-dev-server 5.2.7; drop the basic-ftp and parse5 overrides
- Update @openapitools/openapi-generator-cli from 2.42.0 to 2.43.0 (basic-ftp findings)
- Add a 14-day Snyk ignore for SNYK-JS-OPEN-22112123; renew the jaxb-core XXE and flat ignores to 2026-12-21

## 5.7.7

### Changed

- Upgrade the jEAP Spring Boot parent from 41.45.1 to 42.0.0
- Remove the postgresql 42.7.15 override: the parent now manages 42.7.15
- Keep the commons-codec 1.23.0 override: the parent (via Spring Boot 4.2.0) still manages 1.22.1
- Keep the npm overrides for axios, ws and http-proxy-middleware: they fix high findings reached only
  through build and test tooling (openapi-generator-cli, webpack-dev-server, jsdom) and are not part of
  the shipped bundle
- Re-scan the dependency trees, the UI dependency tree and the container image with Snyk: no open high or
  critical findings. The unfixed jaxb-core XXE and flat findings stay ignored until 2026-12-11

## 5.7.6

### Changed

- Upgrade the jEAP Spring Boot parent from 41.45.0 to 41.45.1
- Keep the postgresql 42.7.15 and commons-codec 1.23.0 overrides: the parent still manages 42.7.14 and
  1.22.1
- Add npm overrides for axios 1.21.1, ws 8.23.1 and http-proxy-middleware 4.2.2 to fix the newly published
  high findings SNYK-JS-AXIOS-23188833, SNYK-JS-WS-23188836 and SNYK-JS-HTTPPROXYMIDDLEWARE-23188842. They
  are reached only through build and test tooling (openapi-generator-cli, webpack-dev-server, jsdom) and are
  not part of the shipped bundle
- Re-scan the dependency trees, the UI dependency tree and the container image with Snyk: no open high or
  critical findings. The unfixed jaxb-core XXE and flat findings stay ignored until 2026-12-11

## 5.7.5

### Changed

- Upgrade the jEAP Spring Boot parent from 41.44.0 to 41.45.0
- Keep the postgresql 42.7.15 and commons-codec 1.23.0 overrides: the parent still manages 42.7.14 and
  1.22.1
- Keep the npm overrides: without them the UI scan reports 12 findings again (11 high, 1 critical) in undici,
  webpack-dev-server, websocket-driver and open
- Raise the websocket-driver override from 0.8.0 to 0.8.2 to fix three newly published high findings
  (SNYK-JS-WEBSOCKETDRIVER-23188800, -23188803 and -23188815) reached via faye-websocket
- Add a vite override to 7.3.8 to fix the newly published critical finding SNYK-JS-VITE-23188818 in
  vite 7.3.7, pulled in by @angular/build
- Re-scan the dependency trees, the UI dependency tree and the container image with Snyk: no open high or
  critical findings. The unfixed jaxb-core XXE and flat findings stay ignored until 2026-12-11

## 5.7.4

### Changed

- Upgrade the jEAP Spring Boot parent from 41.42.0 to 41.44.0
- Remove the Spring Boot 4.1.3, Spring Framework 7.0.11, Spring Security 7.1.3 and Spring Kafka 4.1.3
  overrides: the parent now manages Spring Boot 4.2.0, Spring Framework 7.1.0, Spring Security 7.2.0 and
  Spring Kafka 4.2.0
- Override commons-codec to 1.23.0 to fix SNYK-JAVA-COMMONSCODEC-22391319 (high) in commons-codec 1.22.1
- Add jackson-datatype-jsr310 to swiyu-trust-management-service: Spring Boot 4.2 defaults to Jackson 3 and no
  longer provides the Jackson 2 datatype modules used by the OpenAPI-generated client code
- Keep the postgresql 42.7.15 override: the parent still manages 42.7.14
- Re-scan the dependency trees, the UI dependency tree and the container image with Snyk after the upgrade:
  no open high or critical findings. The unfixed jaxb-core XXE finding SNYK-JAVA-ORGGLASSFISHJAXB-20883142
  and the flat finding SNYK-JS-FLAT-22148819 stay ignored until 2026-12-11

## 5.7.3

### Fixed

- Status list publication loads only the status list indices of the revoked statements instead of hydrating every
  statement of the list with its jsonb details, and looks them up through a covering index on (status_list_metadata_id,
  status)

## 5.7.2

### Changed

- Upgrade the jEAP Spring Boot parent from 41.41.0 to 41.42.0
- Override Spring Boot to 4.1.3, Spring Framework to 7.0.11, Spring Security to 7.1.3 and Spring Kafka to 4.1.3
  to fix eleven Snyk findings (three critical, eight high) in spring-boot-actuator, spring-boot-security,
  spring-beans, spring-core, spring-web, spring-kafka, spring-security-core, spring-security-web and
  spring-security-oauth2-client; the parent still manages Spring Boot 4.1.2 and pins the Spring versions
  literally
- Override postgresql to 42.7.15 to fix seven Snyk findings (four critical, three high) in
  org.postgresql:postgresql 42.7.14 (SQL injection, failing open, uncontrolled search path element)
- Override msgpackr to 2.1.4, parse5 to 8.1.1, websocket-driver to 0.8.0 and websocket-extensions to 0.2.0
  in the UI to fix four high Snyk findings
- Re-scan the dependency trees, the UI dependency tree and the container image with Snyk: no open high or
  critical findings. The unfixed jaxb-core XXE finding SNYK-JAVA-ORGGLASSFISHJAXB-20883142 and the
  SNYK-JS-FLAT-22148819 finding stay ignored

## 5.7.1

### Changed

- Re-verify the dependency tree, the UI dependency tree and the container image with Snyk: no open high or
  critical findings. The jEAP Spring Boot parent 41.37.0 is already the latest release, so no dependency
  update was required
- Drop the SNYK-JS-BRACES-19963945 ignore from the Snyk policies: the UI scan no longer reports that
  finding
- Renew the ignores for the unfixed jaxb-core XXE and flat findings until 2026-12-01: 4.0.9 is still the
  latest jaxb-ri release and webpack-merge 6.0.1 still requires flat ^5.0.2

## 5.7.0

### Added

- Approve due delete-business-partner tasks with a job and order the deletion in the core business service:
  `HardDeleteBusinessPartnerJob` runs hourly and approves every `OPENED` task whose `hardDeleteDueAt` has passed, so the
  waiting period is never cut short
- `DeleteBusinessPartnerTaskService.approve` transitions the task to `ACCEPTED`, writes the
  `BUSINESS_PARTNER_DELETE_ACCEPTED` domain event, publishes `TASK_APPROVED` and queues the
  `TiHardDeleteBusinessPartnerCommand` in the transactional outbox - all in one transaction, so a failed approval leaves
  the task open
- The command names the person who requested the deletion as its audit trigger (audit user id from the task, identity
  provider from the configured authorization server), not the job that runs it
- Before approving, the partner is checked against the local projection: if it is gone or its `hardDeleteAllowed` was
  revoked, the task stays `OPENED` and is retried on the next run instead of ordering a deletion the core business
  service would refuse
- `TaskFilterDto.hardDeleteDueUntil` lets `TaskService` select delete-business-partner tasks that are due for
  auto-approval; an instant instead of a date so tasks due later the same day are not approved early
- Devops endpoint `POST api/v2/devops/business-partners/{partnerId}/approve-deletion` approves the partner's latest
  delete request immediately, so end-to-end tests and ops do not have to wait out the configured hard-delete delay. Only
  the waiting period is skipped: a partner not cleared for deletion in the local projection is still refused
  (`400 PARTNER_NOT_CLEARED_FOR_DELETION`), the endpoint is gated by `EIDARTFE_1571` like the rest of the offboarding
  flow, and requires the existing `EDITOR` role
- Conflicting task status transitions now answer `409 Conflict` instead of `500`, for every task type: approving an
  already accepted or rejected task, or rejecting a closed one, no longer looks like a server error
  (`TaskStatusTransitionException`)

## 5.6.0

### Added

- Consume `TiBusinessPartnerHardDeletedEvent`: after the core business service has deleted a business partner, TMS
  removes all of its data across the management and the registry database. The projection is synchronised first (a 404
  removes it) and the offboarding aborts if the partner still exists, so an out-of-order event cannot delete a live
  partner's data
- Delete the partner's trust statements via `TrustStatementService.hardDeleteByPartnerId`: statements are deactivated
  (issuer revoke for V1, registry and status list for V2), their public copies are removed from the registry database,
  and the management rows become `STATEMENT_TOMBSTONE` rows without subject and details. Keeping the row preserves the
  status list position, so the next status list publication still revokes it
- Delete the partner's VC schemas, non-compliant actor rows, protected issuance and verification authorizations, tasks
  and local event log, and the business partner identity last. Every aggregate is deleted in its own transaction and
  idempotently, so a redelivered event finishes a partial run
- Publish the `VC_SCHEMA_DELETED` and `BUSINESS_PARTNER_IDENTITY_DELETED` audit records before the corresponding rows
  are removed; statements keep using `TRUST_STATEMENT_DEACTIVATED`
- Republish the non-compliance list asynchronously after the partner's actors are deleted

### Changed

- `trust_statement.details` is nullable now, because a tombstone carries no partner data
- Add indices on the partner columns used by the hard delete (`trust_statement`, `task`, `domain_event_log`,
  `vc_schema_partner_link`, `non_compliant_actor`)

## 5.5.2

### Changed

- Run the two startup jobs as delayed, ShedLock-protected scheduled jobs instead of `ApplicationReadyEvent` listeners
- Raise the scheduler pool to 4 and remove the unused `AsyncService`

## 5.5.1

### Changed

- Replace curl with local entrypoint.sh in Dockerfile

## 5.5.0

### Added

- Identify trust statements which exist in the registry database but not in the management database on startup.
  Such statements are soft deleted (protocol V2) respectively deactivated (protocol V1) in the registry

## 5.4.8

### Changed

- Upgrade the jEAP Spring Boot parent from 41.36.0 to 41.37.0
- Re-run the Snyk Maven, Node and container scans: no open high or critical findings. The jaxb-core, braces
  and flat ignores stay in place, all still match a finding and remain unfixed upstream

## 5.4.7

### Fixed

- Upgrade the DID resolver library (`ch.admin.swiyu:didresolver`) from 2.9.0 to 2.10.1 for its security fixes.
  The `swiyu-did-resolver-adapter` stays on 1.8.4: no adapter release is built against 2.10.x, and the resolver
  API it calls is unchanged

## 5.4.6

### Changed

- Re-verify the service dependency tree, the UI dependencies and the container image with Snyk: no open high or
  critical findings. The jEAP Spring Boot parent 41.36.0 is already the latest release, so no dependency update
  was required
- Drop the 11 ubi9 base-image curl and libacl Snyk ignores, which no longer match any finding in the container
  scan after the base image was refreshed
- Drop the now redundant `jsdom > undici` npm override: jsdom 30.1.2 requires undici `^8.11.2`, which already
  resolves to the fixed 8.12.4 recorded in the lock file
- Keep the braces and flat Snyk ignores in both policy files: both still match a finding and remain unfixed
  upstream
- The jaxb-core XXE finding SNYK-JAVA-ORGGLASSFISHJAXB-20883142 stays ignored until 2026-11-23: 4.0.9 is still
  the latest jaxb-ri release

## 5.4.5

### Changed

- Upgrade the jEAP Spring Boot parent from 41.34.0 to 41.36.0
- Drop the Snyk ignores that no longer match any finding: snappy-java, picomatch, uri-js and
  http-cache-semantics
- Renew the ubi9 base-image curl/libacl ignores and the flat ignore in both policy files for 14 days: no fixed
  base image and no fixed flat release are available yet

## 5.4.4

### Fixed

- The `braces` Snyk ignore renewed on 2026-11-09 only reached the root `.snyk`, but the pipeline scans the UI with
  `--file=swiyu-trust-management-ui/package.json` and then reads `swiyu-trust-management-ui/.snyk`, where the ignore was
  still on the expired date - so the uncontrolled recursion finding turned the build red again. Both policy files now
  carry identical npm entries plus a comment that says they must stay in sync, braces 3.0.3 and picomatch 4.0.7 are
  re-verified as the latest releases on npm, and the two `image-size` ignores are dropped along with the dependency they
  covered

## 5.4.3

### Changed

- Renewed the two Snyk ignores that expired on 2026-11-09 and turned the pipeline red: the XXE finding in
  `jaxb-core` and the uncontrolled recursion in `braces`. Both reasons were re-verified - 4.0.9 and 3.0.3 are still
  the latest releases, so no upgrade exists - and now say so with the date they were checked

## 5.4.2

### Fixed

- Documented why `toIsRegisteredInCommercialRegister` returns `null` and suppressed the Sonar finding on it: `null`
  carries "not communicated by this submission type" and must stay distinguishable from `false`, which is the bug
  `5.4.1` fixed. No caller unboxes the value

## 5.4.1

### Fixed

- Keep the business partner identity data that a re-verification does not carry: a renewal no longer clears
  `isRegisteredInCommercialRegister`, and only proof-of-possessions in state `VALID` become trusted identifiers
- A rejected mandatory profile change no longer deactivates the identity on the day of the decision - the organization
  keeps its trust status until the original expiry date
- An identity that expires today is deactivated today instead of on the following day: the expiry query compared a
  midnight-aligned `validUntil` against midnight of the current day, so it skipped exactly the boundary case
- The demo identities take their expiry date from the demo data instead of computing it as "activated ten days ago plus
  three years", which silently overrode it. The two partners that exist to demo a re-verification asked for an identity
  expiring in 30 days and got one with almost three years left, so the state those flows are demoed in never existed on
  any stage
- Resolved the Sonar findings: dropped the unused `toTaskType` in `DemoDataMapper`, whose last caller went away in
  `EID-6891`, and reduced two assertion lambdas to a single possibly throwing invocation

### Added

- Cover the automatic approval of a renewal while `automaticApprovalEnabled` is off - the configuration every stage
  except the integration stages runs with
- Show the submission type in the trust onboarding task details as the typed `TrustOnboardingTaskType` (`REGISTRATION`,
  `PROFILE_CHANGE`, `RENEWAL`), so a reviewer sees which flow they are deciding on - a rejection has a different effect
  per type
- Cover that a rejected voluntary profile change leaves organisation name and UID untouched (`OB_FR_12.9`), and that an
  expired identity has its trust statements revoked once the original expiry date has passed
- Cover the deactivation of an identity whose validity runs out today, and the still-working manual deactivation, on
  persisted identities with really issued trust statements instead of on a mocked service call
- Cover that a deactivation revokes the trust statements of its own identity only - a second trusted partner keeps its
  statements, which no previous test could show because only one partner existed in each of them
- Cover the consequence of a rejected mandatory profile change as one chain instead of as separate steps: reject,
  identity stays active with an unchanged `validUntil`, the original expiry date passes, the expiry mechanism
  deactivates it, its trust statements are revoked

## 5.3.11

### Changed

- Upgrade the jEAP Spring Boot parent from 41.33.0 to 41.34.0

### Fixed

- Override `undici` to 7.30.2 (build tooling) and 8.12.4 (jsdom) to fix the new undici findings
  SNYK-JS-UNDICI-22290988, SNYK-JS-UNDICI-22291066, SNYK-JS-UNDICI-22291127, SNYK-JS-UNDICI-22291102 (critical) and
  SNYK-JS-UNDICI-22370261

## 5.3.10

### Fixed

- Drop the deprecated `contactPerson.address` from the GET trust onboarding submission consumer contract: EID-7244
  turned the duplicated top-level address expectation into a `contactPerson` one, so the pact demanded a field the
  provider deprecated. The entity address stays expected at the top level

## 5.3.9

### Changed

- Upgrade the jEAP Spring Boot parent from 41.31.0 to 41.33.0

## 5.3.8

### Changed

- Upgrade the jEAP Spring Boot parent from 41.30.0 to 41.31.0

### Fixed

- Remove the obsolete npm overrides for `@angular-devkit/build-angular`, `handlebars` and `express`/`body-parser`: the
  current dependency graph resolves `@angular-devkit/build-angular` 21.2.29, `handlebars` 4.7.10 and `body-parser`
  1.20.9 on its own. The `basic-ftp` and `webpack-dev-server`/`open` overrides remain, because their transitive versions
  are still vulnerable (SNYK-JS-BASICFTP-20419408, SNYK-JS-WEBPACKDEVSERVER-21431002, SNYK-JS-OPEN-22112123)

## 5.3.7

### Changed

- Upgrade the jEAP Spring Boot parent from 41.29.1 to 41.30.0

### Fixed

- Ignore SNYK-JS-FLAT-22148819 for 14 days: no fixed `flat` release exists for the `flat ^5.0.2` range required by
  `webpack-merge` 6.0.1

## 5.3.6

### Fixed

- Show the correct off-canvas panel title: it was resolved once during bootstrap with `instant()`, before the
  translations were loaded, and only followed the task sidepanel service, so the delete business partner panel displayed
  the raw key `app.trust-onboarding-task.sidepanel.submit`; it is now resolved reactively from both panel services and
  follows a language switch
- Translate the ten German reject reasons, which still carried their enum names, and replace the French and Italian
  sidepanel strings that described their field instead of labelling it

## 5.3.5

### Changed

- Read the trust onboarding correspondence language from `contactPerson.correspondingLanguage` instead of the deprecated
  top-level field of the core business service submission; remove that field from the client API spec and no longer
  expect it in the consumer contract (prerequisite for its removal in EID-6624); tolerate a submission without a contact
  person

## 5.3.4

### Fixed

- Pin `@angular-devkit/build-angular` 21.2.29 with an npm override: it is only installed as a peer dependency of
  `@angular-builders/jest` and stayed on 21.2.25, which carried its own `@angular/build` 21.2.25 with `undici` 7.29.1
  and `vite` 7.3.6 (SNYK-JS-UNDICI-21181005/-21181009/-21181011/-21181013/-21181015/-21181017/-21181019/-21185768,
  SNYK-JS-VITE-21282024)
- Override `open` 11 and `body-parser` 1.20.9 inside `webpack-dev-server`, which still resolved the vulnerable `open`
  10.2.0 and `express` 4 > `body-parser` 1.20.8 (SNYK-JS-OPEN-22112123, SNYK-JS-BODYPARSER-21431495)

## 5.3.2

### Changed

- Upgrade the jEAP Spring Boot parent from 41.28.0 to 41.29.1 and remove the obsolete Jackson overrides: the parent now
  manages Jackson 2.22.4 / 3.2.4
- Remove the obsolete npm override for follow-redirects from the UI and keep the basic-ftp override, which is still
  required (SNYK-JS-BASICFTP-20419408)

### Fixed

- Fix the open high and critical findings in the UI development dependencies: upgrade the Angular build tooling to
  `@angular/build` / `@angular/cli` / `@angular-devkit/core` 21.2.29 and `prettier-eslint` 17, and pin `handlebars`
  4.7.10 and `webpack-dev-server` 5.2.7 (SNYK-JS-HANDLEBARS-20557395, SNYK-JS-HANDLEBARS-20574183,
  SNYK-JS-WEBPACKDEVSERVER-21431002, SNYK-JS-MINIMATCH-15309438/-15353387/-15353389)
- Ignore SNYK-JS-URIJS-19963963 and SNYK-JS-HTTPCACHESEMANTICS-19964064/-19964068 for 14 days: no fixed release exists
  (uri-js 4.4.1 is the latest; http-cache-semantics is only replaced by the Angular CLI 22 major upgrade)

## 5.3.1

### Changed

- Move the reject validation of the task sidepanel into its own method, so `validate()` stays below the cognitive
  complexity Sonar allows
- Build the request outside the `assertThatThrownBy` lambdas of `DeleteBusinessPartnerTaskServiceIT`, so only the call
  under test can throw
- Use the unnamed pattern `_` for the delete-business-partner branch of `TaskMapper.toSubmissionId`, which never reads
  its binding

## 5.3.0

### Added

- Add business partner deletion requests behind the feature toggle `FEATURES_EIDARTFE_1571_COMPLETE_BP_OFFBOARDING`,
  with a required reason, irreversibility confirmation and configurable waiting period. Creation checks the synced
  eligibility flag and rejects duplicate open requests.
- Add a deletion-task detail page showing the persistent deletion deadline and history. Open requests can be rejected
  with an internal note from the detail page or task list; manual approval is unavailable.
- Display the configured waiting period in the confirmation, translate the eligibility errors and support filtering the
  task list by deletion requests. Automatic execution is handled by the separate hard-delete job.
- Guarantee a single pending deletion request per partner with a partial unique index, so two editors requesting a
  deletion at the same time cannot both pass the duplicate check.
- Add `FeaturesProperties` for the Jira numbered feature toggles, separate from the `app.functionality` flags that are
  part of the product, and expose them to the frontend as `AppConfig.featureToggles` - the same split as in
  swiyu-core-business-service and swiyu-ecosystem-portal-scs.

### Changed

- Log every domain event written by `DomainEventService` as `log.info`, so the event history is visible without querying
  `domain_event_log`.
- Take the partner name of a deletion task from the core business service projection as a single string instead of
  looking up the localized name of the partner identity; `DeleteBusinessPartnerTask.partnerName` is a plain string now.

## 5.2.4

### Changed

- Upgrade the jEAP Spring Boot parent from 41.23.0 to 41.28.0 and remove the obsolete Tomcat, PostgreSQL, Guava and
  snappy-java overrides: the parent now manages Tomcat 11.0.27, PostgreSQL 42.7.14, Guava 33.7.2-jre and snappy-java
  1.1.10.12

### Fixed

- Override Jackson to 2.22.4 / 3.2.4 to fix the critical deserialization findings
  SNYK-JAVA-COMFASTERXMLJACKSONCORE-21761837 and SNYK-JAVA-TOOLSJACKSONCORE-21761838
- Override follow-redirects to 1.16.2 in the UI to fix Snyk high severity finding SNYK-JS-FOLLOWREDIRECTS-21762031
- Ignore Snyk high severity finding SNYK-JS-PICOMATCH-21248802 (ReDoS, CVE-2026-112366) for 14 days; no fixed picomatch
  release exists yet, the vulnerable code is still present in the latest 4.0.7

## 5.2.3

### Fixed

- Override the embedded Tomcat to 11.0.27 to fix six Snyk findings on Tomcat 11.0.25 (four critical and two high,
  including CVE-2026-101356 and CVE-2026-101296); 11.0.26 was no longer sufficient; reduce the npm overrides to
  basic-ftp, which is still reachable from production dependencies (CVE-2026-102990)

## 5.2.2

### Changed

- Optimize DB indices

## 5.2.1

### Changed

- updated demo data

## 5.2.0

### Changed

- Handle business partner identity state for `PROFILE_CHANGE_MANDATORY`, `PROFILE_CHANGE_VOLUNTARY` and `RENEWAL` trust
  onboarding submissions and approve renewals automatically

## 5.1.4

### Changed

- Upgrade the jEAP Spring Boot parent from 41.22.0 to 41.23.0

## 5.1.3

### Fixed

- Restore the `undici` override to `^7.30.1` to close two critical and six high Snyk findings (SNYK-JS-UNDICI-21181005,
  -21181009, -21181011, -21181013, -21181015, -21181017, -21181019, -21185768). 5.1.1 dropped the override as "no longer
  reported", but `@angular/build` pins undici to exactly 7.29.1 and all eight findings need 7.30.1 on the 7.x line
- Override `vite` to `^7.3.7` to fix Snyk high severity finding SNYK-JS-VITE-21282024 (arbitrary command injection),
  pulled in transitively via `@angular-devkit/build-angular` > `@angular/build`, which pins vite 7.3.6
- Override `launch-editor` to `^2.14.2` to fix Snyk high severity finding SNYK-JS-LAUNCHEDITOR-21282025 (arbitrary
  command injection), pulled in transitively via `@angular-devkit/build-angular` > `webpack-dev-server`

## 5.1.2

### Changed

- `submissionId` in task list is now used for data-cy so e2e run consistently

## 5.1.0

### Added

- Add the business partner view: a read-only join of the partner identity with the partner projection from the core
  business service, a paginated `/ui-api/v1/business-partner-view/` endpoint that searches by partner id and partner
  name, and the partner list page in the UI which keeps page, sorting and search in the browser url

## 5.1.1

### Changed

- Upgrade the jEAP Spring Boot parent to 41.22.0
- Update `@openapitools/openapi-generator-cli` to 2.42.0 and `concurrently` to 10.0.6: the newer `concurrently` manages
  `shell-quote` 1.12.0, which fixes Snyk critical severity finding SNYK-JS-SHELLQUOTE-20250993 (command injection),
  previously remediated by the removed `shell-quote` override
- Remove the obsolete npm overrides for `undici`, `compression`, `proxy-addr`, `shell-quote`, `piscina` and `qs`: their
  Snyk findings are no longer reported after the dependency updates

### Fixed

- Override snappy-java to 1.1.10.10 to fix Snyk high severity finding SNYK-JAVA-ORGXERIALSNAPPY-19778376 (out-of-bounds
  write), pulled in transitively via `org.apache.kafka:kafka-clients`

## 5.0.4

### Changed

- Upgrade the jEAP Spring Boot parent to 41.21.0
- publish audit events via the scheduled sender of the new platform version
- Enable the automatic-approval functionality in the shared configuration, required for local E2E tests

## 5.0.3

### Fixed

- Ignore Snyk high severity finding SNYK-JS-PICOMATCH-21248802 (CVE-2026-112366, regular expression denial of service)
  in `swiyu-trust-management-ui/.snyk` until 2026-11-09. There is no patched picomatch release (4.0.7 is the latest and
  is affected) and the `@angular-devkit/build-angular` 22.x upgrade Snyk suggests pins picomatch 4.0.7 as well.
  picomatch is a build-time-only transitive dependency and is not shipped to production

## 5.0.2

### Fixed

- Override undici to 7.30.1 to fix Snyk high severity finding (cross-origin redirect cache poisoning / uncaught
  exception on malicious content encodings), pulled in transitively via `@angular/build` and
  `@angular-devkit/build-angular`

## 5.0.1

### Fixed

- Override qs to 6.16.1 to fix Snyk high severity finding SNYK-JS-QS-20943482 (uncaught exception), pulled in
  transitively via `@angular-devkit/build-angular` > `webpack-dev-server` > `express`

## 5.0.0

### Removed

- Remove manual creation endpoints for statements

## 4.3.2

### Fixed

- Override PostgreSQL to 42.7.14 to fix Snyk high severity finding SNYK-JAVA-ORGPOSTGRESQL-20571163 (not failing
  securely / 'failing open')
- Override Guava to 33.7.2-jre to fix Snyk high severity finding SNYK-JAVA-COMGOOGLEGUAVA-20825054 (allocation of
  resources without limits or throttling), pulled in transitively via `io.confluent:kafka-avro-serializer`
- Override snappy-java to 1.1.10.9 to fix Snyk high severity finding SNYK-JAVA-ORGXERIALSNAPPY-20825055 (memory
  allocation with excessive size value), pulled in transitively via `org.apache.kafka:kafka-clients`
- Ignore Snyk high severity finding SNYK-JAVA-ORGGLASSFISHJAXB-20883142 (XXE injection in
  `org.glassfish.jaxb:jaxb-core`): 4.0.9 is the latest release, so there is no upgrade path

## 4.3.1

### Fixed

- Restore the transaction on the business partner identity updated event handler: without it the idempotence aspect
  rejected every such message before the handler ran, so no protected issuance, protected verification or additional-DID
  identity trust statement was issued at all
- Require every `@IdempotentMessageHandler` to be `@Transactional` via an architecture rule, so the same
  omission cannot return unnoticed

## 4.3.0

### Added

- Local business partner projection, synced from the core business service on `TiBusinessPartnerUpdatedEvent`

### Changed

- Update the internal core business service OpenAPI spec: adds `hardDeleteAllowed`, splits `PROFILE_CHANGE` into
  `PROFILE_CHANGE_MANDATORY` and `PROFILE_CHANGE_VOLUNTARY`

## 4.2.6

### Fixed

- Business partner identity "updated" events for non-active business partner identities are now processed successfully
  instead of being sent to the error service.

## 4.2.5

### Changed

- Fix incompatibilities with PROFILE_CHANGE_*

## 4.2.4

### Fixed

- Override Tomcat to 11.0.26 to fix Snyk critical severity finding SNYK-JAVA-ORGAPACHETOMCATEMBED-20552494
  (authentication bypass by alternate name)

## 4.2.3

### Changed

- Allow SetupFromOldPartnerLinks to skip tasks on errors
- add logging to SetupFromOldPartnerLinks errors

## 4.2.2

### Changed

- minor consistency update regarding jobs implementation and their config

## 4.2.1

### Changed

- Frontend dependency updates

## 4.2.0

### Added

- Statistics Module

## 4.1.0

### Added

- Add Non-Compliant UI

### Fixed

- Update Angular from 21.2.23 to 21.2.25 to fix Snyk finding on @angular/router
- Update jeap-spring-boot-parent from 41.5.0 to 41.14.0, which already provides the patched Jackson versions
  (tools.jackson.core 3.2.3, com.fasterxml.jackson.core 2.22.3); the local Jackson CVE-OVERRIDE is therefore removed

## 4.0.4

### Added

- add GitHub action for SBOM generation

## 4.0.3

### Fixed

- Pin shell-quote to 1.11.0 to fix Snyk critical severity finding SNYK-JS-SHELLQUOTE-20250993 (command injection)

## 4.0.2

### Fixed

- Pin Jackson to patched versions (tools.jackson.core 3.2.3, com.fasterxml.jackson.core 2.22.3) to fix Snyk high
  severity findings CVE-2026-89425 / CVE-2026-91777

## 4.0.1

### Changed

- Remove deprecated language 'en' from the trust onboarding task contract; EN correspondence language now maps to en-CH
- Align localized map locale keys with the core business service: LocalizedMapUtil and the non-compliance reason use
  en-CH instead of en

## 3.48.1

### Changed

- Fixes interpretation of vqpsSubmission query parameter

## 3.48.0

### Changed

- Add capability to add a whole BP as a NonCompliant actor

## 3.36.5

### Changed

- fix transaction issue for auto-renewal of trust statements
- update from status list update v1 to v2

## 3.37.1

### Changed

- Auto-Renewal: Fix transaction issue for auto-renewal of trust statements

## 3.37.0

### Changed

- Refactor AddDidSubmission - Approval to issue BPI and not statements directly
- Update jeap-spring-boot-parent -> 41.5.0

## 3.36.5

### Changed

- Remove security exceptions for frontend api client generation

## 3.36.4

### Added

- Auto-Renewal: Add trust statement refresh cronjobs

## 3.36.3

### Changed

- Update jeap-spring-boot-parent -> 40.10.0
- Update frontend dependencies

## 3.36.2

### Changed

- Demo data import now deletes stale trust statements before reloading demo data

## 3.36.1

### Changed

- Catch error case that a TiBusinessPartnerIdentityUpdatedEvent is thrown for a not activated BPI. (Use case:
  Authorization set on a deactivated BPI)
- Update frontend packages

## 3.36.0

### Changed

- Refactor TrustOnboardingSubmission - Approval to issue BPI and not statements directly
- Create BPI and authorizations from existing Trust Statements
- Update jeap-spring-boot-parent -> 40.7
- Update frontend packages

## 3.35.11

### Changed

- Align demo data with CBS

## 3.35.10

### Changed

- each task approval, reject and request more information is now audited
- task actions are now validated everywhere
- cleaned up AuditUseCase so it is according to spec

## 3.35.9

### Changed

- Remove correspondingLanguage from contactPerson requirement in PACT test
- refactorings and alignments around the "task" entities

## 3.35.8

### Changed

- Allow for TrustOnboardingSubmission.contactPerson.correspondingLanguage to be null in PACT

## 3.35.7

### Changed

- Updated jeap-spring-boot-parent -> 40.4.0

## 3.35.6

### Fixed

- Fixed migration ordering

## 3.35.5

### Changed

- Read trust onboarding correspondence language from `contactPerson.correspondingLanguage` instead of the deprecated
  submission-level field
- Override fast-uri to 3.1.6 to fix HIGH vulnerabilities pulled in transitively via @angular-devkit/build-angular

## 3.35.4

### Added

- Add approve/reject flow for protected verification request tasks, including ZAS data review

## 3.35.3

### Changed

- Update ti-trust-onboarding-information-requested-event to 5.0.0.

## 3.35.2

### Added

- Show the trust onboarding submission type (registration / profile change) as the task type in the trust onboarding
  task list column and filter (EID-6622)

## 3.35.1

### Changed

- Updated jeap-spring-boot-parent 39.4.0
- Updated fast-uri 3.1.5
- Add CVE overwrite of brace-expansion to 5.0.9
- Removed CVE overwrite of shell-quote
- Optimize OpenApi Code generator to skip during compilation if not needed

## 3.35.0

### Added

- Add Protected Issuance Authorization service
- Protected Issuance Authorization Demo data

### Changed

- Refactor Protected Issuance Entry data model
- Internal handling of BusinessPartnerIdentityStatus decoupled from event message type
- Event handlers do use their own service id now

## 3.34.5

### Added

- Add Protected Verification Authorization service

### Changed

- Rework and align demo data

## 3.34.4

### Added

- Add demo data for BusinessPartnerIdentity

## 3.34.3

### Changed

- Refactor trust statement localized fields to use plain locale strings instead of `Language` enums

## 3.34.2

### Added

- Add Kafka consumer class and configuration for Business Partner Identity Events

## 3.34.1

### Added

- Auto-renewal: add BPI sync

## 3.34.0

### Changed

- Migrate to Spring Boot 4 / Spring Security 7 / Hibernate 7 / Jackson 3 (EID-6392)
- Force Hibernate's JSON column mapper to Jackson 3 (`hibernate.type.json_format_mapper: jackson3`), since it otherwise
  defaults to Jackson 2 whenever Jackson 2 is present on the classpath at all
- Add a new Flyway migration for the `deferred_message.sampled` column added by the updated jeap-messaging-outbox
- Add `spring-boot-security-test` test dependency, required since Spring Boot 4 moved MockMvc's Spring Security test
  wiring into its own module

## 3.33.1

### Added

- Adapt classes & provide backend functionality (Identity)

## 3.33.0

### Added

- Trust onboarding task resubmission workflow
- Overdue filter and highlighting for trust onboarding tasks
- Task type filter for the trust onboarding task list

### Changed

- Trust onboarding task list filters now apply automatically and were reordered (submission date, status, task type,
  assignee)

## 3.32.2

### Changed

- Add tomcat-embed-core 10.1.56.
- Add postgresql driver 42.7.12.
- Add httpcore5-h2 5.4.3.

## 3.32.1

### Changed

- Upgrade Jackson-databind to 2.22.1 to address CVE‑2026‑59889
- Upgrade fast-uri to 3.1.4 to address CVE‑2026‑16221

## 3.32.0

### Added

- Add api definition and service for the ZAS SBN (Systematische Benutzer der AHV-Nr) for the sensitive data request

## 3.31.6

### Changed

- fix user role handling for int (preview) stages

## 3.31.5

### Changed

- enabled default oblique spinner and error interceptor

## 3.31.4

### Changed

- Update error message when update statuslist fails

## 3.31.3

### Changed

- refactored jobs into dedicated module

## 3.31.2

### Changed

- Update maven from 3.9.12 to 3.9.16
- Update org.apache.maven.plugins:maven-surefire-plugin from 3.5.5 to 3.5.6
- Update ch.qos.logback:logback-core from 1.5.36 to 1.5.38
- Update org.sonarsource.scanner.maven:sonar-maven-plugin from 5.5.0.6356 to 5.7.0.6970
- Update io.github.openfeign.querydsl:querydsl-jpa-spring from 7.1 to 7.4.0
- Update io.github.openfeign.querydsl:querydsl-apt from 7.1 to 7.4.0
- Update com.diffplug.spotless:spotless-maven-plugin from 3.2.1 to 3.8.0
- Update com.fasterxml.jackson.datatype:jackson-datatype-jsr310 from 2.21.1 to 2.22.1
- Update org.openapitools:jackson-databind-nullable from 0.2.9 to 0.2.10
- Update com.authlete:sd-jwt from 1.7 to 1.9
- Update com.nimbusds:nimbus-jose-jwt from 10.8 to 10.9.1
- Update com.tngtech.archunit:archunit-junit5 from 1.4.1 to 1.4.2
- Update ch.admin.swiyu:swiyu-did-resolver-adapter from 1.4.0 to 1.7.0
- Update ch.admin.swiyu:swiyu-jws-signature-service from 1.4.0 to 1.7.0
- Update org.bouncycastle:bcpkix-jdk18on from 1.84 to 1.85
- Update org.apache.maven.plugins:maven-resources-plugin from 3.4.0 to 3.5.0
- Update com.nimbusds:nimbus-jose-jwt from 10.8 to 10.9.1

## 3.31.1

### Changed

- Update to Angular 21 and Oblique 15

## 3.31.0

### Added

- Support for local E2E tests

## 3.30.0

### Fixed

- Remove default language mapping from TrustStatementIdentityV1

## 3.29.5

### Changed

- Update README.md file

## 3.29.4

### Changed

- Add missing translation for trust onboarding tasks org name title en-CH

## 3.29.3

### Fixed

- Update pact test for swiyu-core-business-service to use en-CH instead for the organization name

## 3.29.2

### Fixed

- Force shell-quote,fast-uri,logback versions to fix HIGH vulnerability

## 3.29.1

### Changed

- Add missing language key en-CH which is used by swiyu-core-business-service
- Add missing open api spec for swiyu-trust-management-service ui

## 3.29.0

### Changed

- Adapt new trust onboarding localization of partner name from CBS.

## 3.28.5

### Changed

- Remove all HIGH and CRITICAL vulnerabilities

## 3.28.4

### Changed

- Switch from Base64 to Base64Url for JWT decoding

## 3.28.3

### Changed

- Fixing missing authorized_fields claim in pvaTS

## 3.28.2

### Changed

- version bump ch.admin.swiyu:didresolver to 2.8.2 (security fix, no CVE)

## 3.28.1

### Changed

- version bump jeap-spring-boot-parent to 33.11.0

## 3.28.0

### Removed

- Devops operations for trust anchor rollover is removed

## 3.27.6

### Changed

- Deactivation of old identity statements on trustOnboardingSubmission approval filtered for the subject

## 3.27.5

### Changed

- version bump spring-kafka to 3.3.16 (CVE-2026-41731)
- version bump jeap-spring-boot-parent to 33.9.0

## 3.27.4

### Changed

- Add deactivation of old identity statements on trustOnboardingSubmission approval

## 3.27.3

### Changed

- On HSM health test log DID resolve issues only as warnings

## 3.27.2

### Fixed

- Authentication context in message consumers now contains `iss` claim

## 3.27.1

### Fixed

- Fixed missing subject in VQPS payload.

## 3.27.0

### Added

- Audit command for nonCompliantActorAdded
- Audit command for nonCompliantActorDeleted
- Audit command for deactivateTrustStatement
- Audit command for publishTrustStatement
- Audit command for processVcSchemaSubmissionAccepted

## 3.26.2

### Fixed

- Fix VQPS publication failure when BCP-47 locale keys (e.g. `it-CH`, `de-CH`) are used: remove obsolete CBS
  Language-enum key conversion in `TrustStatementMapper` and pass localized maps directly from the CBS internal API to
  `VerificationQueryV2RequestDto`
- Align `ValidLocalizedMapValidator` with CBS: require a `"default"` key in all localized maps; remove early null-return
  so null maps are uniformly rejected
- Add explicit localized-map validation in `VqpsSubmissionEventProcessor` so invalid CBS payloads are caught before
  trust-statement issuance

## 3.26.1

### Changed

- Fixes SQL to remove MetadataV1 from DB to also remove linked foreign keys

## 3.26.0

### Removed

- Removing MetadataV1 capabilities

## 3.25.0

### Changed

- Remodel re-issue devops operations for trust anchor rollover

## 3.24.0

### Changed

- Switch both datasource connections (management-db, registry-db) to helm database-bindings pattern (CBS reference),
  removing manual vault env-var credential injection; add BIT-required afterMigrate.sql for object ownership
  reassignment on management-db

## 3.23.4

### Changed

- Improve Swagger examples for `@ValidLocalizedMap` fields to show the required `default` key alongside BCP 47 language
  codes (`de`, `fr`, `it`)

## 3.23.3

### Changed

- Consume TiVqpsSubmissionAcceptedEvent and publish VPQS to trust registry via event-driven flow; remove REST endpoint
  POST /api/v2/trust-statement-partner-links/verification-query

## 3.23.2

### Fixed

- fix default mapping for localized trust/public statement properties

## 3.23.1

### Changed

- Added tests and security for devops operations

## 3.23.0

### Added

- Added devops operation to re-issue all statements of a given type

## 3.22.2

### Changed

- Deactivate list statements in registry DB, not only management DB
- Optimise list statements re-issuing to prevent 404 on list statements in between

## 3.22.1

### Changed

- Deactivate list statements in registry DB, not only management DB
- Optimise list statements re-issuing to prevent 404 on list statements in between

## 3.22.0

### Changed

- Replaced all localized text fields across management API request DTOs with `Map<String, String>` using
  `@ValidLocalizedMap`, requiring a `"default"` key and open-ended BCP-47 locale keys. Removed `LocalizedTextDto`,
  `LocalizedTextValueSize`, `ValidLocaleKeys` and related infrastructure. Removed redundant `defaultLanguage` field from
  `IdentityV2RequestDto`.

## 3.21.3

### Changed

- removed storing a nonCompliantActorRemoved event when a protected issuance entry was deleted

## 3.21.2

### Changed

- Creation of ncTLS now available after adding/removing entry to non-compliance list
- Creation of piTLS now available after adding/removing entry to protected issuance list

## 3.21.1

### Changed

- fixed TrustStatementValidationFailedException when updating NonComplianceList statements (missing flush)
- fixed wrong API definition for ProtectedIssuanceEntry

## 3.21.0

### Added

- Add signatories in the TrustOnboardingTaskDetail

## 3.20.18

### Changed

- AsyncConfig propagates now the trace-id from parent to child thread
- improved testing of NonComplianceList publishing

## 3.20.17

### Changed

- Fixed noisy error logging of "missing entity name for default language". This issue arises when a trust onboarding
  takes place which does not have an entity name in the language of the partner's correspondence language.

## 3.20.16

### Changed

- Replace DidUtil::getDidFromKeyId with DidKt::getDidFromAbsoluteKid for more robust DID extraction from key identifiers

## 3.20.15

### Changed

- Add jti claim to idTS and ncTLS
- Enforce max sizes on piaTS

## 3.20.14

### Changed

- AddDid Flow can now handle that multiple statements might present the identity

## 3.20.12

### Changed

- use userPin instead of keyPin for securosys HSM support

## 3.20.11

### Changed

- Aligning and clarifying various class and variable namings
- Remove status from Statement and use descriptive flags
- Set deactivation from management db in registry db
- Clarify namings and structure from JwtIssuerConfiguration/Properties
- Move magic numbers statuslist size, statuslist expiry and statement expiry into configuration
- Aligning controller interface numbering

## 3.20.10

### Added

- Add capability to issue Token Status Lists for TP2.0 Statements

## 3.20.9

### Added

- Add HSM JWT signing capability for TP2.0 Statements

## 3.20.8

### Added

- Add capability to issue TP2.0 Verification Query Public Statements

## 3.20.7

### Added

- Add capability to issue TP2.0 Protected Issuance Trust List Statement

## 3.20.6

### Added

- Add capability to add localized reason and vct_name to TP2.0 Protected Issuance Authorization Trust Statement

## 3.20.5

### Added

- Add capability to issue TP2.0 Non-Compliance Trust List Statement
- TP2.0 Non-Compliance Trust List Statement is now issued after Non-Compliance Actor creation and deletion

## 3.20.4

### Added

- Add capability to issue TP2.0 Protected Issuance Authorization Trust Statement

## 3.20.3

### Added

- Add capability to issue TP2.0 Protected Verification Authorization Trust Statement

## 3.20.2

### Added

- TP2.0 Identity Trust Statements are now issued after TrustOnboardingSubmission and AddDidSubmission approvals

## 3.20.1

### Added

- Add capability to issue TP2.0 Identity Trust Statements

## 3.20.0

### Added

- Add capability to create JWTs

## 3.19.9

### Changed

- Remove isGovActor fallback handling in trust onboarding task mapper

## 3.19.8

### Changed

- Updated setVersions script to ensure -SNAPSHOT suffix and CHANGELOG entry
- Added .git-hooks/pre-commit to block commits without entries in CHANGELOG.md

## 3.19.7

### Changed

- fixed various sonar findings
- testing: upgraded to PostgreSQLContainerInitializer to use postgres 17 instead of 15

## 3.19.6

### Changed

- version bump of basic-ftp to 5.2.0 to fix CVE-2026-27699

## 3.19.5

### Changed

- Updated to JEAP 33.6.0 which fixes broken health indicator metrics for multi db

## 3.19.4

### Added

- Added css / scss linting and formatting

## 3.19.3

### Added

- Add auditing fields to new published_statements table

## 3.19.2

### Changed

- Enable migration job to work with more than one DB

## 3.19.1

### Changed

- Utilize jEAP migration strategy resolver for DB migrations

## 3.19.0

### Added

- Adding published statement entity for trust protocol 2.0 statements

## 3.18.3

### Fixed

- Update jeap-spring-boot-parent to 31.4.0 to resolve CVE CVE-2026-22732

## 3.18.2

### Changed

- fixed NullPointerException when registryIds in trust statements have an empty value in "uid" field

## 3.18.1

### Changed

- throw exception if communication to CBS fails so the message gets into the Deadletter Queue instead of being marked as
  failed.

## 3.18.0

### Added

- Handle Trust Onboarding Add DID events

## 3.17.6

### Changed

- aligned audit-id for changes in audit metadata fields and auditing commands
- improved testability with kafka
- removed various mockings in integration tests

## 3.17.5

### Changed

- removed unused env variable

## 3.17.4

### Changed

- Move to aligned messaging error handling topic

## 3.17.3

### Fix

- Make linter work again and fix some linting issues

## 3.17.2

### Changed

- updating formatting depdendencies and jeap 30.19.0

## 3.17.1

### Changed

- Increase parent jeap-spring-boot-parent to 30.18.0 to fix CVE GHSA-72hv-8253-57qq

## 3.17.0

### Changed

- Add configurable functionality to automatically approve trust onboarding tasks for preview environment

## 3.16.0

### Changed

- updated java version from 21 to 25

## 3.15.6

### Changed

- updated jeap-spring-boot-parent to 30.15.0
- enabled support for detailed health metrics

## 3.15.5

### Changed

- removed duplicate correspondence language in view

## 3.15.4

### Added

- Added test for trust-onboarding-task-detail component

## 3.15.3

### Changed

- removed english in selection since we don't have english

## 3.15.2

### Changed

- removed self declaration in commercial register for partners other than individual
- i18n for partner type

## 3.15.1

### Added

- English is now selectable as UI language
- Removed unneeded css class sw-page-container and its usages

## 3.15.0

### Added

- Logout button & auth cleanup

## 3.14.3

### Changed

- Test: updated Pact tests GetTrustOnboardingSubmissionByIdPactConsumerTest to run with new semantic role ti_
  @trustonboardingsubmission_#read

## 3.14.2

### Changed

- renamed package of generated client apis so we can apply an arch rule on it which prevents accidentally exposing
  client apis

## 3.14.1

### Changed

- refactored generated model classes have now the Dto suffix

## 3.14.0

### Removed

- Drop PostgreSQL pg_trgm extension

## 3.13.0

### Added

- Added commercial register property to trust onboarding task detail

## 3.12.2

### Changed

- Improved TrustOnboardingSubmission Pact test
- fixed CVE-2025-66566 by updating "at.yawk.lz4:lz4-java" to "1.10.1"

## 3.12.1

### Changed

- Updated dependencies due to CVE-2025-66566

## 3.12.0

### Added

- Added EIAM IdP support

## 3.11.10

### Changed

- Fixed by CVE-2025-12183 by updating to lz4-java 1.8.1

## 3.11.9

### Added

- Added authorization-grant-type and scope to oauth2 client registration in application.yml

## 3.11.8

### Changed

- Update repo.bit.admin.ch:8444/postgres from 15.14 to 15.15
- Update au.com.dius.pact.provider:maven from 4.6.7 to 4.6.18
- Update au.com.dius.pact.consumer:junit5 from 4.6.17 to 4.6.18
- Update org.sonarsource.scanner.maven:sonar-maven-plugin from 5.2.0.4988 to 5.3.0.6276
- Update io.github.openfeign.querydsl:querydsl-jpa-spring from 7.0 to 7.1
- Update io.github.openfeign.querydsl:querydsl-apt from 7.0 to 7.1
- Update com.diffplug.spotless:spotless-maven-plugin from 3.0.0 to 3.1.0
- Update org.openapitools:openapi-generator-maven-plugin from 7.16.0 to 7.17.0
- Update com.fasterxml.jackson.datatype:jackson-datatype-jsr310 from 2.20.0 to 2.20.1
- Update org.codehaus.mojo:exec-maven-plugin from 3.6.1 to 3.6.2
- Update org.openapitools:jackson-databind-nullable from 0.2.7 to 0.2.8
- Update com.authlete:sd-jwt from 1.5 to 1.7
- Update com.nimbusds:nimbus-jose-jwt from 10.5 to 10.6
- Update ch.admin.bit.jeap:jeap-spring-boot-parent from 27.4.0 to 28.3.0

## 3.11.7

### Changed

- Update core business service API client to latest version
- Introduce new business partner types
- Expand trust onboarding submission api concerning business partner type

## 3.11.6

### Changed

- Changed submission and due dates from localDate to instant

## 3.11.5

### Changed

- Upgraded to Angular 20 / Oblique 14, aligned code structure

## 3.11.4

### Added

- Add data-cy attributes

## 3.11.3

### Changed

- Remove milliseconds from trust statement issuing validFrom & validUntil as generic issuer cannot handle them

## 3.11.2

### Changed

- Frontend now reloads if the login status changes

## 3.11.1

### Added

- the credential request itself can now be logged by enabling trace level

## 3.11.0

### Added

- Documents are now listed and downloadable in TrustOnboardingTasks

## 3.10.5

### Changed

- kafka topics are now provided by event library and not configured in application.yml

## 3.10.4

### Changed

- fixed persistence issue on non-compliance-list

## 3.10.3

### Changed

- improved mapping of submission details from core business service

## 3.10.2

### Changed

- The Link to a partner (partnerId) is now persisted when issuing Trust statements

## 3.10.1

### Added

- fixed contact card in trust onboarding task

## 3.10.0

- added proof of possession date on did section in UI

## 3.9.0

### Added

- added Non-Compliance-List

## 3.8.1

### Added

- first example of consumer pact test

## 3.8.0

### Added

- added Non-Compliant-Actor API

## 3.7.4

### Changed

- reverted back to old gov issuer

## 3.7.3

### Changed

- coverage for ui is now reported to sonar

## 3.7.2

### Changed

- Update com.diffplug.spotless:spotless-maven-plugin from 2.46.1 to 3.0.0
- Update org.openapitools:openapi-generator-maven-plugin from 7.15.0 to 7.16.0
- Update com.fasterxml.uuid:java-uuid-generator from 5.1.0 to 5.1.1
- Update org.codehaus.mojo:exec-maven-plugin from 3.5.1 to 3.6.1
- Update org.codehaus.mojo:exec-maven-plugin from 3.5.1 to 3.6.1
- Update ch.admin.bit.jeap:jeap-spring-boot-parent from 27.3.0 to 27.4.0

## 3.7.1

### Changed

- Update maven from 3.9.10 to 3.9.11
- Update repo.bit.admin.ch:8444/postgres from 15.13 to 15.14
- Update repo.bit.admin.ch:8444/postgres from 15.13 to 15.14
- Update org.apache.maven.plugins:maven-surefire-plugin from 3.5.2 to 3.5.4
- Update com.rudikershaw.gitbuildhook:git-build-hook-maven-plugin from 3.5.0 to 3.6.0
- Update org.sonarsource.scanner.maven:sonar-maven-plugin from 5.1.0.4751 to 5.2.0.4988
- Update com.diffplug.spotless:spotless-maven-plugin from 2.45.0 to 2.46.1
- Update org.openapitools:openapi-generator-maven-plugin from 7.14.0 to 7.15.0
- Update com.fasterxml.jackson.datatype:jackson-datatype-jsr310 from 2.19.1 to 2.20.0
- Update org.openapitools:jackson-databind-nullable from 0.2.6 to 0.2.7
- Update com.nimbusds:nimbus-jose-jwt from 10.3.1 to 10.5
- Update org.bouncycastle:bcpkix-jdk18on from 1.81 to 1.82
- Update org.codehaus.mojo:exec-maven-plugin from 3.0.0 to 3.5.1
- Update org.apache.maven.plugins:maven-compiler-plugin from 3.14.0 to 3.14.1
- Update ch.admin.bit.jeap:jeap-spring-boot-parent from 26.75.1 to 27.2.0
- Update com.nimbusds:nimbus-jose-jwt from 10.3.1 to 10.5

## 3.7.0

### Changed

- migrated to new (merged) generic issuer

## 3.6.3

## Changed

- Update to latest jeap in order to fix CVE-2025-41248 and CVE-2025-41249

## 3.6.2

### Changed

- allow issuance of multiple truststatements of different types of canIssue/canVerify value for same subject

## 3.6.1

### Changed

- updated core business service API spec to latest version

## 3.6.0

### Added

- adding internal notes and assign to self on trust onboarding tasks

## 3.5.2

### Changed

- improved local development setup

## 3.5.1

### Changed

- Updated to latest jeap in order to fix CVE-2025-48989

## 3.5.0

### Added

- Tasks can now be approved and rejected. Also more information can be requested.
- Each Tasks shows now its history

## 3.4.0

### Added

- Adding TrustOnboardingTask Detail view

## 3.3.1

### Changed

- Publishing a VC schema that already exists no longer triggers an error, because this is considered a regular process
  scenario

## 3.3.0

### Added

- Added consumer/processor for TiTrustOnboardingSubmissionAcceptedEvent
- Introduced task repository and model (replacing mocked service implementations)

## 3.2.2

### Changed

- Update message dependencies to latest versions

## 3.2.1

### Changed

- Remove URL limitations for canIssue/Verify for TrustStatementIssuance/Verification issuance

## 3.2.0

### Added

- UI for task list (at the moment still with mocked data)

## 3.1.1

### Fixed

- Refactored migration script name to resolve duplicate

## 3.1.0

### Changed

- Refactored TrustStatementSubmission to TrustStatementPartnerLink and aligned naming and structure based on domain
  model updates.

## 3.0.4

### Changed

- Upgrade message dependency for failed and succeeded event because topic name was wrong

## 3.0.3

### Changed

- Configure kafka related settings to handle events and retrieve data via api client

## 3.0.2

- Using a business id for event messages as key

### Changed

- Allow vc schema paths to also include slashes

## 3.0.1

### Changed

- Allow vc schema paths to also include slashes

## 3.0.0

### Changed

- Moving whole repository structure to self-contained-system approach

## 2.3.0

### Added

- VcSchemaSubmissionAcceptedEvent is consumed and vc schema are stored

## 2.2.0

### Added

- Trust Statements from Trust Protocol V1 Spec are now supported
  (see https://github.com/admin-ch-ssi/specifications-to-publish/blob/feat/EID-4989/trust-protocol-v1.0.md)

## 2.1.4

### Other

- fixed CVE-2025-49146

## 2.1.3

### Other

- fixed a bug on database initialization

## 2.1.2

### Other

- resources that could not be found do not lead anymore to a 500 error, but to a 404

## 2.1.1

### Other

- various quality improvements and fixes

## 2.1.0

### Added

- Merged swiyu-registry-trust-authoring-service into this one (so API calls to former external service are replaced by
  internal calls)

## 2.0.9

### Other

- Update Interface Summaries

## 2.0.8

### Changed

- Downgrade maven-sunfire-plugin due to archunit incompatibility

## 2.0.7

### Changed

- Update org.springframework.security:spring-security-crypto from 6.4.5 to 6.5.0
- Remove unused org.hibernate.orm:hibernate-envers
- Update com.nimbusds:nimbus-jose-jwt from 9.48 to 10.3
- Update ch.admin.bit.jeap:jeap-spring-boot-parent from 26.50.0 to 26.50.1
- Update com.nimbusds:nimbus-jose-jwt from 9.48 to 10.3

## 2.0.6

### Changed

- Update maven from 3.9.3 to 3.9.9
- Update repo.bit.admin.ch:8444/postgres from 15.8 to 15.13
- Update org.springframework.security:spring-security-crypto from 6.4.4 to 6.4.5
- Update org.hibernate.orm:hibernate-envers from 6.6.1.Final to 6.6.15.Final
- Update org.openapitools:openapi-generator-maven-plugin from 7.10.0 to 7.13.0
- Update com.fasterxml.jackson.datatype:jackson-datatype-jsr310 from 2.18.3 to 2.19.0
- Update com.nimbusds:nimbus-jose-jwt from 9.47 to 9.48
- Update com.tngtech.archunit:archunit-junit5 from 1.3.0 to 1.4.1
- Update ch.admin.bit.jeap:jeap-spring-boot-parent from 26.47.0 to 26.50.0
- Update org.apache.maven.plugins:maven-compiler-plugin from 3.10.1 to 3.14.0

## 2.0.5

### Other

- Added spotless plugin

## 2.0.4

### Fixed

- Resolve CVE-2025-22235 by increasing jeap-spring-boot-parent to 26.47.0

## 2.0.3

### Fixed

- Subject field is added to make it possible by trust-data-service to filter credentials by subjects

## 2.0.2

### Fixed

- Fixes inconsistency in validFrom/validUntil handling
- Add statuslist correctly to issuing request

## 2.0.1

### Fixed

- Allow for status setting to be fully optional in update metadataV1 request

## 2.0.0

### Changed

- Refactored from CLI replacement into proper service

## 1.1.5

### Fixed

- Add support for bearer-jwt in openApi Config

## 1.1.4

### Changed

- Updated jeap spring boot parent version to 26.41.0
- Set version of spring-security-crypto specifically to 6.4.4 to resolve vulnerability CVE-2025-22228

## 1.1.3

### Fixed

- Minor quality improvements and fixes

## 1.1.2

### Fixed

- Requests to /actuator/prometheus are not any longer invoking health indicators

## 1.1.1

### Fixed

- Set connection timeout, read timeout and max redirects for rest client.

## 1.1.0

### Added

- Extending prometheus export with metrics for build

## 1.0.0

- Initial Release
