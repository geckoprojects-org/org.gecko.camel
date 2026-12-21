#!/bin/sh
# The CamelFlow executor: the flow runner with the default HTTP service of the platform off, because
# the RSA provider role starts its own on camelflow.port. Further arguments go to the launcher, e.g.
# -v ddsr.url=... -v executor.id=... -v camelflow.port=... -v camelflow.host=...
set -eu
if [ ! -d /repository/ ] || [ ! -e /catalog ]; then
	echo "No release: mount the components at /repository and the catalog at /catalog (the subpaths repository and catalog of the release image volume)" >&2
	exit 2
fi
exec /app/entrypoint.sh -l org.osgi.service.http.port=-1 "$@"
