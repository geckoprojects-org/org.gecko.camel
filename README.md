# Fennec Camel - Dynamic Apache Camel Integration Platform

[![CI Build](https://github.com/geckoprojects-org/org.gecko.emf.semantic/actions/workflows/build.yml/badge.svg)](https://github.com/geckoprojects-org/org.gecko.emf.semantic/actions/workflows/build.yml)[![License](https://github.com/geckoprojects-org/org.gecko.emf.semantic/actions/workflows/license.yml/badge.svg)](https://github.com/geckoprojects-org/org.gecko.emf.semantic/actions/workflows/license.yml )[![Sonar](https://github.com/geckoprojects-org/org.gecko.emf.semantic/actions/workflows/sonar.yml/badge.svg)](https://github.com/geckoprojects-org/org.gecko.emf.semantic/actions/workflows/sonar.yml )[![Bugs](https://sonarcloud.io/api/project_badges/measure?project=geckoprojects-org_org.gecko.emf.semantic&metric=bugs)](https://sonarcloud.io/dashboard?id=geckoprojects-org_org.gecko.emf.semantic)[![Code Smells](https://sonarcloud.io/api/project_badges/measure?project=geckoprojects-org_org.gecko.emf.semantic&metric=code_smells)](https://sonarcloud.io/dashboard?id=geckoprojects-org_org.gecko.emf.semantic)[![Coverage](https://sonarcloud.io/api/project_badges/measure?project=geckoprojects-org_org.gecko.emf.semantic&metric=coverage)](https://sonarcloud.io/dashboard?id=geckoprojects-org_org.gecko.emf.semantic)[![Maintainability Rating](https://sonarcloud.io/api/project_badges/measure?project=geckoprojects-org_org.gecko.emf.semantic&metric=sqale_rating)](https://sonarcloud.io/dashboard?id=geckoprojects-org_org.gecko.emf.semantic)[![Quality Gate Status](https://sonarcloud.io/api/project_badges/measure?project=geckoprojects-org_org.gecko.emf.semantic&metric=alert_status)](https://sonarcloud.io/dashboard?id=geckoprojects-org_org.gecko.emf.semantic)[![Reliability Rating](https://sonarcloud.io/api/project_badges/measure?project=geckoprojects-org_org.gecko.emf.semantic&metric=reliability_rating)](https://sonarcloud.io/dashboard?id=geckoprojects-org_org.gecko.emf.semantic)[![Security Rating](https://sonarcloud.io/api/project_badges/measure?project=geckoprojects-org_org.gecko.emf.semantic&metric=security_rating)](https://sonarcloud.io/dashboard?id=geckoprojects-org_org.gecko.emf.semantic)[![Technical Debt](https://sonarcloud.io/api/project_badges/measure?project=geckoprojects-org_org.gecko.emf.semantic&metric=sqale_index)](https://sonarcloud.io/dashboard?id=geckoprojects-org_org.gecko.emf.semantic)[![Vulnerabilities](https://sonarcloud.io/api/project_badges/measure?project=geckoprojects-org_org.gecko.emf.semantic&metric=vulnerabilities)](https://sonarcloud.io/dashboard?id=geckoprojects-org_org.gecko.emf.semantic)

Apache Camel flows as models: a flow (EMF, XMI) says which routes run; a catalog per release
says which Camel components exist, as a digital twin of their bundles; a resolver turns a flow into
an OSGi feature that holds exactly the bundles the flow needs; the flow runner starts that feature
in a container, where the flow executor runs the flow.

## How it fits together

```
Flow (XMI)  --resolver-->  feature.json (bundles + the flow as configuration)
                 ^                         |
   catalog of the release                  v
   (scanner, from the release gate)   flow runner (Feature Launcher + Felix)
                                           |
                                      flow executor -> Camel routes
```

- **Release gate**: one bnd project per adapter (`org.eclipse.fennec.camel.adapter.<name>`). Its
  `adapter.bndrun` (platform base + the adapter's bundles) must resolve to the checked-in
  `-runbundles`, and its OSGi test must pass, before the adapter goes into the catalog.
- **Catalog**: the scanner reads the platform and every adapter.bndrun and writes the catalog (XMI)
  and its Maven repository: artifacts with capabilities and requirements, component twins
  (components, languages, data formats with their options), target platforms (linux x86-64 and
  aarch64).
- **Resolver**: a `ResolveContext` over the catalog behind any OSGi `Resolver` (Resolver Service):
  the Felix resolver in plain Java (`FelixCatalogResolver`), the runtime's resolver service in OSGi
  (`OsgiCatalogResolver`). No bndlib. A flow's components, languages and data formats are its
  requirements; optional dependencies are taken when the catalog has a provider.
  The report gives the reason for every bundle.
- **Executor features**: `Request.of(catalog, platform, id, version, flows)` resolves all flows of one
  executor in one resolve over the union of their requirements; every reason names its flow.
  `FeatureWriter.feature(resolution, Content.executor(id, digest, flows, templates))` writes one feature
  with every flow as configuration and the runtime templates of all flows (`RuntimeTemplates.of(catalog,
  flows)`), without the platform base (the launcher started it), for `FeatureRuntime.update`.
- **Executor container** (standard mode): the runner launches the base feature `executor-base.json`
  (written by the scanner from `org.eclipse.fennec.camel.platform/executor.bndrun`: platform base,
  Feature Runtime of eclipse-osgi-technology, the deployer). The deployer
  (`org.eclipse.fennec.camel.flow.deployer`) installs `/feature/executor.json` through the Feature
  Runtime, with the values of `/feature/variables.json`, and updates or removes it when the file
  changes or goes. Bundles both states share stay; a flow whose bundles and configuration stay keeps
  running (`flow.deployer.tests`, `executorDemo`). The variant `executor-atlas-base.json`
  (`executor-atlas.bndrun`) adds the Model Atlas client: the executor gets its EMF models from a
  Model Atlas at runtime (flows resolved with `Request.withRuntimeModels()`); the feature variable
  `atlas.url` (required) configures the client (`org.eclipse.fennec.model.atlas.rest.client~atlas`,
  `base.uri`).
- **DDSR service CamelFlow** (`org.eclipse.fennec.camel.flow.service`, #58): the variant
  `executor-ddsr-base.json` (`executor-ddsr.bndrun`) serves `deploy(Flow)`, `withdraw(flowId)`,
  `status(flowId)`, `flows()` and `catalogVersion()` of its executor. The Remote Service Admin of
  Eclipse Fennec Services exports the interface over REST and announces it to the DDSR broker
  `ddsr.url`; the contract is derived from the interface, its results are the model
  `http://fennec.eclipse.org/camel/flow/service/1.0`. A deploy resolves all flows of the executor
  against the catalog mounted at `/catalog` (models from the runtime) and writes
  `/feature/executor.json` with a new version (`org.geckoprojects.camel.executor:<executor.id>:1.0.<n>`)
  for the deployer; a flow the catalog cannot resolve is refused with the reason, and the feature stays.
  The state comes from the executor's `FlowStatus` services. Variables: `ddsr.url` (required),
  `executor.id`, `camelflow.port`, `camelflow.host` (`camelflowDemo`). Images: `flow-executor`
  (the runtime without components and without DDSR, 43 bundles), `camelflow-executor` on top of it
  (+ the DDSR service, 94 bundles) and the release (`camel-release`, `FROM scratch`: catalog +
  components, mounted as an image volume), see
  [the container project](org.eclipse.fennec.camel.flow.container/README.md).
- **Models**: a flow carries EMF objects with the data format `emf` (XMI or EMF binary). The
  property `nsURI` of the data format reference names the model; the model bundle is then a
  requirement of the flow like a component (capability `org.eclipse.emf.ecore.generated_package`).
  A model reaches the catalog through a release gate of its own, like an adapter. Components that
  work on models (qvto, ocl, m2t) name them with the endpoint parameter `nsURI` (comma-separated).
  A flow can also name its models directly (`Flow.models`, a `ModelRef` with `nsURI`). Beyond
  that the namespace rule of emf.osgi applies to the flow document itself
  (`FunctionalRequirement.models(EObject)`, for any flow model): the package of every object in it
  and of every object it refers to, and for a reference to a model element (`href="nsURI#//Class"`)
  the model that defines it, is a requirement on `generated_package (uri=…)`. The flow model and
  Ecore are none.
  When the runtime provides the models (e.g. dynamic EPackages from the Model Atlas),
  `Request.withRuntimeModels()` leaves them out of the resolve: the feature holds no model bundle,
  the report lists the models as `EXTERNAL`, and the executor waits until a `ResourceSetFactory`
  carries their nsURI. The emf data format then yields DynamicEObjects (`adapter.emf`,
  `DynamicModelTest`).
- **Model components** (Eclipse Fennec M2X): `qvto:<name>` transforms the body with QVT Operational,
  `ocl:<name>` validates it against a Complete OCL document (headers `CamelOclValid`,
  `CamelOclDiagnostics`), the language `ocl` evaluates OCL with `self` = body, `m2t:<name>` makes
  text from it with a MOFM2T template. Transformation, rules and template are properties of the
  flow (`source=property:<name>`, default: the property named like the endpoint) or resource URIs.
- **Persistence** (Eclipse Fennec Persistence): `emf-repo:<repositoryId>?operation=save|delete|get|all|count|find`
  works on the `Repository` service with that id. The component brings the JPA backend (EclipseLink)
  and H2; the repository itself (data source, mapping, persistence unit, repository) comes from the
  **runtime template** of the adapter (`adapter.persistence/templates/h2.json`, selected with
  `backend=h2`), which the resolver adds to the feature.
- **Runtime templates and Feature variables:** an adapter may ship templates per backend
  (`templates/<backend>.json`, tested by its gate). The scanner puts them on the twin of the component,
  the resolver (`RuntimeTemplates`) instantiates them per endpoint (`@{path}`, `@{<parameter>}`) and
  `FeatureWriter` writes their configurations, the **variables** of the feature (`${db.name}`, set by
  the launcher with `-v name=value`) and the extension `fennec-runtime` (templates, variables,
  secrets). Secrets stay references (`$[secret:db.password]`), read by the ConfigAdmin interpolation
  plugin of the platform from `/run/secrets`. `containerDemo` takes values and secrets from
  `environments/<flow>.json`, like the portal. The flow runner needs a Feature Launcher that keeps
  `${…}` which are no variables (simple expressions in the flow XMI, Feature Service 159).
- **Messaging** (OSGi Messaging, Gecko Messaging 2): `messaging:<channel>?target=<osgi.messaging.name>`
  consumes (subscription that follows the instance) and publishes; the body is the payload (bytes),
  message headers become Camel headers. The component brings the in-memory implementation; the
  instance (`org.gecko.messaging.memory~<name>`, or MQTT/AMQP) is configured by the runtime.
- **Flow lifecycle**: per flow configuration the executor waits for the requirements, runs the
  routes once all are present, stops them when one goes and runs them again when it is back. A
  changed configuration replaces only that flow. Each flow has a `FlowStatus` service (`flow.id`,
  `flow.version`, `flow.state` = WAITING/RUNNING/FAILED/STOPPED, missing requirements) and, while it
  runs, a `Condition` `org.eclipse.fennec.camel.flow~<id>`.
- **Runtime**: the platform base (Camel core, camel-core-osgi, flow model, executor, SCR,
  ConfigAdmin, slf4j) plus what the flow needs. ServiceLoader across bundles is mediated by nslm,
  a framework extension (no SPI Fly).

## Projects

| Project | Purpose |
|---|---|
| `org.eclipse.fennec.camel.flow` | Slim flow model; functional requirements of a flow; flow as XMI text |
| `org.eclipse.fennec.camel.flow.executor` | Runs a flow given as factory configuration in its own Camel context |
| `org.eclipse.fennec.camel.flow.container` | Flow runner, CamelFlow executor and release images, the container demos ([README](org.eclipse.fennec.camel.flow.container/README.md)) |
| `org.eclipse.fennec.camel.emf` | Camel data format `emf`: EObjects to XMI or EMF binary and back (Fennec EMF OSGi) |
| `org.eclipse.fennec.camel.ocl`, `.qvto`, `.m2t` | Camel components (and language `ocl`) on the M2X engines: validation, transformation, text generation |
| `org.eclipse.fennec.camel.persistence` | Camel component `emf-repo` on the repositories of Eclipse Fennec Persistence (JPA, H2) |
| `org.eclipse.fennec.camel.messaging` | Camel component `messaging` on OSGi Messaging (Gecko Messaging 2): consume and publish |
| `org.eclipse.fennec.camel.ddsr` | Camel component `ddsr` on the client of Eclipse Fennec Services (DDSR): call operations by contract, consume streams |
| `org.eclipse.fennec.camel.demo` | Demo component `demo:person`: random addressbook persons for the example flows |
| `org.eclipse.fennec.camel.platform` | Target platform: framework, execution environment, base (`base.bndrun`); executor runtime (`executor.bndrun`, with the Model Atlas client `executor-atlas.bndrun`, serving CamelFlow `executor-ddsr.bndrun`) |
| `org.eclipse.fennec.camel.flow.service` | The DDSR service CamelFlow of an executor: deploy, withdraw and the state of its flows |
| `org.eclipse.fennec.camel.flow.deployer` | Installs and updates the executor's feature through the Feature Runtime (executor container) |
| `org.eclipse.fennec.camel.flow.deployer.tests` | OSGi test of the executor runtime across updates |
| `org.eclipse.fennec.camel.adapter.*` | Release gates: timer, log, kafka, pahomqtt5, ftp, minio, jackson, emf, ocl, qvto, m2t, persistence, messaging, ddsr, demo; addressbook and contact (models) |
| `org.eclipse.fennec.camel.catalog` | Catalog model (digital twin of the components of a release) |
| `org.eclipse.fennec.camel.catalog.scanner` | Builds the catalog and its repository from the release gate |
| `org.eclipse.fennec.camel.catalog.resolver` | Resolves a flow against the catalog, writes feature and report |
| `org.eclipse.fennec.camel.workspace.library` | bnd library `fennecCamel`: the platform base for other workspaces |
| `org.apache.kafka.clients`, `org.eclipse.paho.mqttv5.client`, `io.minio`, `com.squareup.okhttp3`, `org.jetbrains.kotlin` | Wraps of third-party libraries the adapters use |
| `org.eclipse.fennec.demo.model` | Demo model (addressbook) |
| `org.eclipse.fennec.demo.contact` | Demo model (contact card), with the sources of the example flow person-vcard in `examples/` |
| `org.eclipse.fennec.kafka` | Kafka serializers for EObjects (plain Kafka clients; flows use the data format `emf`) |
| `org.gecko.minio`, `org.gecko.minio.config`, `org.eclipse.fennec.minio.*` | MinIO client for OSGi and its example |

The dependencies: `cnf/ext/central.mvn` (platform, tooling), `cnf/ext/adapters.mvn` (what the
adapters bring), `cnf/ext/models.mvn` (the M2X engines), `cnf/ext/persistence.mvn` (Fennec Persistence, JPA, H2), `cnf/ext/messaging.mvn` (Gecko Messaging), `cnf/ext/services.mvn` (DDSR client, Jakarta REST client without an HTTP server), `cnf/ext/featurelauncher.mvn` (Feature Runtime), `cnf/ext/local.mvn` (bundles published
nowhere yet, in `cnf/local`: nslm, and osgitech.rest.client/.sse 1.3.0-SNAPSHOT until 1.3.0 is released).

## Quick Start

```bash
./gradlew build                                   # all projects, the release gate included
./gradlew resolve.adapter -PupdateAdapters        # after a deliberate change of an adapter or the base
./gradlew :org.eclipse.fennec.camel.catalog.resolver:test
                                                  # catalog, flows resolved, features and reports
                                                  # in org.eclipse.fennec.camel.catalog.resolver/generated/flows
./gradlew :org.eclipse.fennec.camel.catalog.scanner:exportCatalog [-PcatalogVersion=1.0.0]
                                                  # <name>-<version>.catalog + .sha256 (the digest the
                                                  # features record) in catalog.scanner/generated/export
                                                  # reproducible: no build timestamp unless
                                                  # -PcatalogTimestamp=<ISO instant>, repository URL
                                                  # relative (../repository/)
./gradlew :org.eclipse.fennec.camel.flow.container:containerDemo
                                                  # the kafka round trip flow in the flow runner
                                                  # against Redpanda (Podman)
./gradlew :org.eclipse.fennec.camel.flow.container:containerDemo -PdemoFlow=person-roundtrip
                                                  # addressbook persons over Kafka (EMF binary)
./gradlew :org.eclipse.fennec.camel.flow.container:containerDemo -PdemoFlow=person-vcard
                                                  # random persons over Kafka -> contact card (QVT-O)
                                                  # -> rules (OCL) -> vCard (M2T) in the log
./gradlew :org.eclipse.fennec.camel.flow.container:containerDemo -PdemoFlow=person-store
                                                  # persons -> cards (QVT-O) -> repository (JPA on H2)
./gradlew :org.eclipse.fennec.camel.flow.container:containerDemo -PdemoFlow=person-messaging
# a contract read from a DDSR broker (Podman, localhost:28887)
./gradlew :org.eclipse.fennec.camel.flow.container:containerDemo -PdemoFlow=contract-lookup
# flow-executor with the release as an image volume: the executor's feature installed and updated 4 times
./gradlew :org.eclipse.fennec.camel.flow.container:executorDemo
# the images: flow-executor (vanilla), camelflow-executor (on top, DDSR service) and the release
./gradlew :org.eclipse.fennec.camel.flow.container:camelflowImage :org.eclipse.fennec.camel.flow.container:releaseImage
# camelflow-executor with the release as an image volume: deploy, status, withdraw through the broker
./gradlew :org.eclipse.fennec.camel.flow.container:camelflowDemo
                                                  # persons over OSGi Messaging (in memory) -> vCards -> next channel
```

The kafka gate and the demo start Redpanda in Podman (`fennec-redpanda-gate`, localhost:29092);
without Podman they are skipped with a message. For development, `redpanda/` has a Compose setup
(see [redpanda/readme.md](redpanda/readme.md)).

## License

**Eclipse Public License 2.0**

Copyright (c) 2012 - 2025 Data In Motion and others.

## Contributors

* **Mark Hoffmann** / [m.hoffmann@data-in-motion.biz](mailto:m.hoffmann@data-in-motion.biz) @ [Data In Motion](https://www.datainmotion.de) - *initial API and implementation*