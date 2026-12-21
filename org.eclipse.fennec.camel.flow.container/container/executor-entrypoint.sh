#!/bin/sh
# The executor images: checks that what the image needs from outside is there (EXECUTOR_NEEDS, e.g.
# /repository and /catalog of the release), then hands over to the flow runner with the image's own
# launcher arguments (EXECUTOR_ARGS) and the given ones, e.g. -v name=value for feature variables.
set -eu
for needed in ${EXECUTOR_NEEDS:-/repository}; do
	if [ -z "$(ls -A "$needed" 2>/dev/null)" ]; then
		echo "Nothing at $needed: mount the release (the subpaths repository and catalog of the release image volume at /repository and /catalog)" >&2
		exit 2
	fi
done
# EXECUTOR_ARGS is split into words on purpose
# shellcheck disable=SC2086
exec /app/entrypoint.sh ${EXECUTOR_ARGS:-} "$@"
