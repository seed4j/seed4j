#!/usr/bin/env bash

# Loads a generated extension in seed4j-server by its Maven coordinate, next to seed4j-core-modules, and applies its
# sample module: the extension must be usable as a module source, not only pass its own tests.

set -euo pipefail

if [ "$#" -ne 3 ]; then
  echo "Usage: $0 <seed4j-server jar> <extension folder> <seed4j version>" >&2
  exit 1
fi

server_jar=$(realpath "$1")
extension_folder=$(realpath "$2")
seed4j_version=$3
port=1340
url="http://localhost:$port"

work_folder=$(mktemp -d)
project_folder="$work_folder/project"
mkdir -p "$project_folder"

server_pid=''
stop_server() {
  if [[ -n $server_pid ]]; then
    kill "$server_pid" 2> /dev/null || true
    wait "$server_pid" 2> /dev/null || true
  fi
  rm -rf "$work_folder"
}
trap stop_server EXIT

echo "*** Installing the extension in the local Maven repository"
(cd "$extension_folder" && ./mvnw -B -q clean install -Dmaven.test.skip=true -Djacoco.skip=true)

evaluate() {
  (cd "$extension_folder" && ./mvnw -B -q help:evaluate -Dexpression="$1" -DforceStdout)
}
coordinate="$(evaluate project.groupId):$(evaluate project.artifactId):$(evaluate project.version)"
sample_slug="$(evaluate project.artifactId)-sample"
echo "*** Extension: $coordinate, sample module: $sample_slug"

echo "*** Starting seed4j-server with the sources seed4j-core-modules and $coordinate"
java -jar "$server_jar" \
  --server.port=$port \
  --logging.level.ROOT=OFF \
  --seed4j.sources-from-classpath=false \
  --seed4j.sources[0].coordinate="com.seed4j:seed4j-core-modules:$seed4j_version" \
  --seed4j.sources[1].coordinate="$coordinate" \
  --seed4j.sources-resolution.offline=true \
  --seed4j.sources-resolution.cache-folder="$work_folder/cache" &
server_pid=$!

for attempt in $(seq 1 60); do
  if curl -sf "$url/management/health" > /dev/null; then
    break
  fi
  if ! kill -0 "$server_pid" 2> /dev/null || [[ $attempt -eq 60 ]]; then
    echo "*** seed4j-server did not start" >&2
    exit 1
  fi
  sleep 2
done

# not piped into grep -q: with pipefail, curl fails writing the rest of the response once grep has matched
curl -sf "$url/api/modules" -o "$work_folder/modules.json"
if ! grep -q "\"slug\":\"$sample_slug\"" "$work_folder/modules.json"; then
  echo "*** $sample_slug is not listed by seed4j-server" >&2
  exit 1
fi
echo "*** $sample_slug is listed by seed4j-server"

apply_module() {
  local payload
  payload=$(
    cat << EOF
{
  "projectFolder": "$project_folder",
  "commit": false,
  "parameters": {
    "projectName": "Extension sample",
    "baseName": "extensionsample",
    "packageName": "com.seed4j.extensionsample"
  }
}
EOF
  )

  local status_code
  status_code=$(curl -s -o /dev/null -w "%{http_code}" -X POST -H "Content-Type: application/json" -d "$payload" \
    "$url/api/modules/$1/apply-patch")
  if [[ $status_code != 2* ]]; then
    echo "*** Applying $1 failed: HTTP $status_code" >&2
    exit 1
  fi
  echo "*** Applied $1"
}

apply_module init
apply_module maven-java
apply_module "$sample_slug"

if [[ ! -f "$project_folder/src/main/resources/banner.txt" ]]; then
  echo "*** banner.txt, from the resources of the extension, was not generated" >&2
  exit 1
fi
if ! grep -q "<artifactId>spring-boot-startup-report</artifactId>" "$project_folder/pom.xml" \
  || ! grep -q "<spring-boot-startup-report.version>" "$project_folder/pom.xml"; then
  echo "*** spring-boot-startup-report, with the version of the extension, was not added to the pom.xml" >&2
  exit 1
fi

echo "*** The extension $coordinate is loaded and applied by seed4j-server"
