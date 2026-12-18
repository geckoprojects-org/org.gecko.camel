# Workspace setup

This workspace follows the **fennec-gradle** template fragment, set up after
geckoprojects-org/org.gecko.messaging, on Gradle 9 and bnd 7.4.0.

## Project coordinates (one place)

All project-specific values live in **`gradle.properties`** at the workspace root: `github_org`,
`github_repository`, `maven_group_id`. Gradle reads them natively; bnd imports the same file via
`-include: ${workspace}/gradle.properties` in `cnf/ext/fennec.bnd`.

`base-version` (1.0.0), the Java level (21) and the Central repository are set in
`cnf/ext/fennec.bnd`. The fennec library owns `Bundle-Version` (`${base-version}.SNAPSHOT`, a
`${tstamp}-SNAPSHOT` qualifier on snapshot builds); only the third-party wraps (`io.minio`,
`com.squareup.okhttp3`, `org.jetbrains.kotlin`, `org.apache.kafka.clients`) carry their own.

## Libraries

`cnf/ext/fennec.bnd` enables `-library: fennec, fennecTest, fennecJacoco, fennecEMF`, resolved
from Maven Central via `cnf/ext/central.mvn`:

- `fennec`, `fennecTest`, `fennecJacoco` — Eclipse Fennec bnd libraries 0.0.10
- `fennecEMF` — Eclipse Fennec emf.osgi 1.1.0-SNAPSHOT (Central snapshot repository). Projects enable EMF with `-library: enableEMF` and
  generate code with `-generate: ...;generate=fennecEMF`. The API lives in
  `org.eclipse.fennec.emf.osgi.*` (formerly `org.gecko.emf.osgi.*`).

## Dependencies

Apache Camel is on the 4.18 LTS line (`org.apache.camel.karaf`). Kafka clients, MinIO, OkHttp and
Jackson follow the versions of `camel-parent` 4.18.4. Notes:

- `lz4-java` moved to `at.yawk.lz4`; that jar exports no packages, so `org.apache.kafka.clients`
  embeds and exports `net.jpountz.*`.
- `okhttp-jvm` 5.x from Central has the same BSN as the `com.squareup.okhttp3` wrap but a mandatory
  GraalVM import; `-runblacklist.okhttp` in `cnf/ext/fennec.bnd` keeps the resolver on the wrap.

## Release

`cnf/ext/release.bnd` and the `Jenkinsfile`: the `snapshot` branch publishes snapshots to the DIM
Nexus and the Sonatype Central snapshots, `main` publishes releases to the DIM Nexus and Maven
Central (via `dist/bundles` and `.github/scripts/sonatype-upload.sh`). Jenkins waits for the
GitHub Actions check `verify` (`ci/wait-for-github.sh`) before it builds.
