# Flow container: runner, CamelFlow executor and release

Three images, built locally with Podman:

| Image | Content | Built by |
|---|---|---|
| `localhost/fennec-camel/flow-runner` | Feature Launcher (all.lite) + Felix on `eclipse-temurin:21-jre`, nothing else | `runnerImage` |
| `localhost/fennec-camel/camelflow-executor:<project version>` | the runner + the runtime of an executor serving the DDSR service CamelFlow: the bundles of `executor-ddsr-base` (OSGi, Camel core, executor, deployer, Feature Runtime, CamelFlow service, RSA) in `/base/repository`. No Camel components | `executorImage` |
| `localhost/fennec-camel/camel-release:<catalog>-<catalog version>` | `FROM scratch`, data only, different from customer to customer: `/catalog` (exactly one `*.catalog`) and `/repository` (the Camel components of the catalog and their dependencies, Maven layout) | `releaseImage` |

Both also get the tag `latest`. At runtime the executor's bundles change with its flows. Every
deploy or withdraw writes a new version of the executor's feature: the union of what all deployed
flows need, made from the release. The Feature Runtime installs what is new and removes what is no
longer needed. Running flows are not restarted.

```bash
./gradlew :org.eclipse.fennec.camel.flow.container:executorImage :org.eclipse.fennec.camel.flow.container:releaseImage
./gradlew :org.eclipse.fennec.camel.flow.container:camelflowDemo   # both images against the broker of the ddsr gate
```

### Where the contents come from

```
osgi-feature-launcher (all.lite) ─┐
Felix framework (scanner repo) ───┴─> flow-runner ─┐
                                                   ├─> camelflow-executor
platform/executor-ddsr.bndrun ──scan──> executor-ddsr-base.json + its bundles ─┘

platform/base.bndrun + adapter.*/adapter.bndrun ──scan──> camel-4.18.4.catalog + repository ──> camel-release
```

| Content | Source | Build step |
|---|---|---|
| Feature Launcher | `all.lite` of the local checkout `/opt/git/osgi-feature-launcher` (branch `fix/retain-undefined-variables`), or `-PfeatureLauncher=<jar>` | `runnerImage` copies it as `/app/launcher.jar` |
| Felix framework | `org.apache.felix.framework` 7.0.5 from the scanner repository | `runnerImage` (`/app/framework.jar`) and `executorImage` (`/base/repository`, named by the feature's `launch-framework` extension) |
| Executor runtime | `org.eclipse.fennec.camel.platform/executor-ddsr.bndrun` (base + Feature Runtime + deployer + CamelFlow service + RSA, checked by `resolve.executor-ddsr`) | `scan` writes `generated/catalog/executor-ddsr-base.json` and puts its bundles into `generated/repository`; `executorImage` copies the bundles of the feature into `/base/repository` and the feature into `/base` |
| Catalog | the platform (`base.bndrun`) and every adapter gate (`org.eclipse.fennec.camel.adapter.*/adapter.bndrun`), name `camel-4.18.4`, version `-PcatalogVersion` (default 1.0.0) | `scan` writes `generated/catalog/camel-4.18.4.catalog`; `releaseImage` copies it into `/catalog` |
| Components and their dependencies | the artifacts of the catalog with an origin other than `platform` (bundle, wrapped), from `generated/repository` | `releaseImage` copies them into `/repository` |

The scanner's `generated/repository` also holds files of older scans. The images take only what the
feature and the catalog name. `releaseImage` fails when one of these files is missing.

The platform of the catalog and the runtime of the executor image come from the same `base.bndrun`.
The CamelFlow service resolves flows against the platform of its catalog and leaves those bundles out
of the executor's feature, so a release only fits an executor image whose runtime holds that platform.

### Another release

A release is a catalog and the repository its features are made of. Every place that takes one
accepts another:

- **Other adapters** (a customer's set): add or remove `org.eclipse.fennec.camel.adapter.<name>`
  gates, then run `./gradlew :org.eclipse.fennec.camel.flow.container:releaseImage -PcatalogVersion=<version>`.
  The tag carries the catalog's name and version.
- **A release image built elsewhere:** with `container/Containerfile.release`, a directory
  `repository/` (Maven layout, every artifact of the catalog outside the platform) and a directory
  `catalog/` (exactly one `*.catalog`):
  ```bash
  podman build -f Containerfile.release -t <registry>/camel-release:<catalog>-<version> <context dir>
  ```
- **Another release image at runtime:** create the volume from it with
  `--opt image=<registry>/camel-release:<tag>`. The executor container itself stays the same.
- **Plain directories:** mount them at `/repository` and `/catalog` (see below), without an image.

The images are not pushed anywhere yet. To hand them to a tester without a registry, use
`podman save -o camelflow.tar <executor image> <release image>`; the tester loads them with
`podman load -i camelflow.tar`.

## For testers: CamelFlow without a build of org.gecko.camel

You need Podman 5, the executor image, the release image and the DDSR broker image.

### 1. Network, broker, release

```bash
podman network create camelflow
podman run -d --name ddsr-broker --network camelflow -p 28887:8887 -e DDSR_AUTH_MODE=none \
  docker.io/eclipsefennec/emf.services:broker-snapshot

# the release as an image volume (read-only, no copy)
podman volume create --driver image \
  --opt image=localhost/fennec-camel/camel-release:camel-4.18.4-1.0.0 camel-release
```

### 2. Executor

```bash
podman run -d --name camelflow-executor --network camelflow -p 9096:9096 \
  --mount type=volume,src=camel-release,dst=/repository,subpath=repository,ro \
  --mount type=volume,src=camel-release,dst=/catalog,subpath=catalog,ro \
  localhost/fennec-camel/camelflow-executor:1.0.0-SNAPSHOT \
  -v ddsr.url=http://ddsr-broker:8887/ddsr/rest \
  -v executor.id=demo \
  -v camelflow.host=<address of this machine>
```

| Variable | Default | Meaning |
|---|---|---|
| `ddsr.url` | (required) | REST API of the DDSR broker, as the executor reaches it |
| `executor.id` | `executor` | name of the executor: provider `camelflow-<id>`, feature `org.geckoprojects.camel.executor:<id>:1.0.<n>` |
| `camelflow.port` | `9096` | port CamelFlow is served on; publish it 1:1 (`-p 9096:9096`) |
| `camelflow.host` | `localhost` | host name in the address announced to the broker; clients call CamelFlow there |

The announced address is `http://<camelflow.host>:<camelflow.port>/services/camelflow-<executor.id>/camelflow`.
It must be reachable by whoever calls CamelFlow, not only by the broker. Without a host network, set
`camelflow.host` to an address of the machine that clients reach, such as its LAN address (on Linux
`hostname -I`). A container name only works for clients in the same Podman network.

With `--network host` (Linux), the network and the port mappings are not needed. The broker is
`http://localhost:28887/ddsr/rest`, and `camelflow.host` may stay `localhost` for clients on the
same machine.

`/feature` (the executor's feature and the deployed flows) belongs to the container user. Add
`-v camelflow-feature:/feature` to keep the flows across a new container.

### 3. Is CamelFlow announced?

```bash
curl -s 'http://localhost:28887/ddsr/rest/references?interface=CamelFlow'
```

The answer holds a `RestFlavor` with `host` and `basePath`; together they are the service URL, e.g.
`http://192.168.1.10:9096/services/camelflow-demo/camelflow`.

### 4. Deploy, status, withdraw

`ticker.xmi` is in `camelflow/` of this project: a timer every second, a body, a log line.

```bash
S=http://<camelflow.host>:9096/services/camelflow-demo/camelflow

# deploy: the flow XMI as body; accepted="true", featureId, featureVersion
curl -s -X POST -H 'Content-Type: application/xml' --data-binary @ticker.xmi $S/deploy

# status: state="RUNNING" once its bundles are installed and its routes started
curl -s -X POST "$S/status?flowId=ticker"
podman logs camelflow-executor | grep 'hello from camelflow'

# all flows of the executor (204 without flows), the catalog it resolves against
curl -s -X POST $S/flows
curl -s -X POST $S/catalogVersion

# withdraw: the flow stops, its bundles are removed
curl -s -X POST "$S/withdraw?flowId=ticker"
```

A flow that the release cannot serve is refused with `accepted="false"` and the missing
requirement, e.g. `camel.component(scheme=nosuch)`.

### 5. Clean up

```bash
podman rm -f camelflow-executor ddsr-broker
podman volume rm camel-release
podman network rm camelflow
```

## Own directories instead of a release image

The executor image runs with a release from the workspace instead of the release image as well:

```bash
podman run ... \
  -v <workspace>/org.eclipse.fennec.camel.catalog.scanner/generated/repository:/repository:ro \
  -v <a directory with exactly one *.catalog>:/catalog:ro \
  localhost/fennec-camel/camelflow-executor:latest -v ddsr.url=...
```

`-e FEATURE_FILE=...` launches another base feature, and `-e FEATURE_REPOSITORY=...` gives the
launcher another repository. A mounted `/feature` must be writable by the container user (uid 999),
or the container runs with `--userns=keep-id --user $(id -u):$(id -g)`. Without `/repository` and
`/catalog` the executor stops at once with a message.
