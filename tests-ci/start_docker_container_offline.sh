#!/usr/bin/env bash

# Checks that the Docker image starts without network from the module sources of its local repository, and that a module
# source missing from it fails quickly with a clear error.

show_syntax() {
  echo "Usage: $0 <docker-image>" >&2
  exit 1
}

if [ "$#" -ne 1 ]; then
  show_syntax
fi

DOCKER_IMAGE=$1
# the version of seed4j-core-modules shipped in the local repository of the image
SEED4J_VERSION=$(docker run --rm --network none --entrypoint ls "${DOCKER_IMAGE}" /code/repository/com/seed4j/seed4j-core-modules | head -1)

fail() {
  echo "*** [$(date)] $1"
  echo "*** Container logs:"
  docker logs "$2"
  docker rm -f "$2" > /dev/null
  exit 1
}

echo "*** Starting ${DOCKER_IMAGE} without network..."
container=$(docker run -d --network none "${DOCKER_IMAGE}")
for _ in $(seq 1 30); do
  if docker logs "$container" 2>&1 | grep -q "Started Seed4JApp"; then
    break
  fi
  if [ "$(docker inspect -f '{{.State.Running}}' "$container")" != "true" ]; then
    fail "Container stopped before starting" "$container"
  fi
  sleep 2
done
docker logs "$container" 2>&1 | grep -q "Started Seed4JApp" || fail "Not started after 60 seconds" "$container"
docker exec "$container" test -f /home/seed4j/.cache/seed4j/sources-resolution.json || fail "Sources resolution not cached" "$container"
docker rm -f "$container" > /dev/null
echo "*** Started without network"

echo "*** Starting ${DOCKER_IMAGE} without network, with an unknown module source..."
container=$(docker run -d --network none \
  -e SEED4J_SOURCES_0_COORDINATE="com.seed4j:seed4j-core-modules:${SEED4J_VERSION}" \
  -e SEED4J_SOURCES_1_COORDINATE=com.example:unknown:1.0.0 \
  "${DOCKER_IMAGE}")
if ! timeout 30 docker wait "$container" > /dev/null; then
  fail "Still running after 30 seconds" "$container"
fi
docker logs "$container" 2>&1 | grep -q "com.example:unknown:1.0.0" || fail "No error naming the unknown source" "$container"
docker rm -f "$container" > /dev/null
echo "*** Failed quickly on the unknown source"
