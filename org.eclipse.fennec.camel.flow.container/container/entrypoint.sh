#!/bin/sh
# Launches the feature at /feature/feature.json from the Maven repository at /repository. The
# framework starts empty every time: what is installed is what the feature says, the flow included
# (configuration of the flow executor). Further arguments go to the launcher, e.g. the values of the
# feature's variables (-v name=value). Secrets are files in /run/secrets, referenced in configurations
# as $[secret:name] and read by the ConfigAdmin interpolation plugin of the platform.
# Executor container: FEATURE_FILE names the base feature of the executor (executor-base.json); its
# deployer installs /feature/executor.json through the Feature Runtime and follows its changes.
set -eu
exec java -XX:MaxRAMPercentage=60 -XX:+DisableAttachMechanism \
  -cp /app/launcher.jar:/app/framework.jar \
  org.eclipse.osgi.technology.featurelauncher.launch.cli.plain.FeatureLauncherCli \
  -f "${FEATURE_FILE:-/feature/feature.json}" \
  -a "file://${FEATURE_REPOSITORY:-/repository}" \
  -l org.osgi.framework.storage=/tmp/osgi \
  -l org.osgi.framework.storage.clean=onFirstInit \
  -l felix.cm.config.plugins=org.apache.felix.configadmin.plugin.interpolation \
  -l org.apache.felix.configadmin.plugin.interpolation.secretsdir=/run/secrets \
  "$@"
