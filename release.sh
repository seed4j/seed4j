#!/usr/bin/env bash

GIT_MAIN_BRANCH='main'
GIT_REMOTE='upstream'

show_syntax() {
  echo "You want to release a new version"
  echo "  - current version: ${currentVersion}"
  echo "  - release version: ${releaseVersion} (which is a patch)"
  echo "  - seed4j-api: ${apiSummary}"
  echo " "
  echo "Usage: $0 <patch|minor|major>" >&2
  exit 1
}

maven_value() {
  ./mvnw -q "$@" help:evaluate -DforceStdout
}

currentVersion=$(maven_value -N -Dexpression=project.version)
releaseVersion=${currentVersion//-SNAPSHOT/}

# seed4j-api has its own version and is published only when it changed, see CONTRIBUTING.md
read_api_version() {
  currentApiVersion=$(maven_value -pl seed4j-api -Dexpression=project.version)
  if [[ $currentApiVersion == *-SNAPSHOT ]]; then
    apiReleaseVersion=${currentApiVersion//-SNAPSHOT/}
    apiSummary="${currentApiVersion}, published as ${apiReleaseVersion}"
  else
    apiReleaseVersion=""
    apiSummary="${currentApiVersion}, unchanged, not published"
  fi
}

read_api_version

checkGit=$(git status --porcelain | wc -l)
if [[ $checkGit != 0 ]]; then
  echo "*** check: there are uncommitted changes..."
  echo " "
  show_syntax
fi

if [ "$#" -ne 1 ]; then
  show_syntax
fi

echo "*** git: update project..."
git switch $GIT_MAIN_BRANCH
git fetch $GIT_REMOTE
git rebase $GIT_REMOTE/$GIT_MAIN_BRANCH

echo "*** check: seed4j-api version..."
bash tests-ci/check-seed4j-api-version.sh "$GIT_REMOTE" || exit 1
read_api_version
echo "*** seed4j-api: ${apiSummary}"

echo "*** use specific settings.xml"
mv ~/.m2/settings.xml ~/.m2/settings.xml.save 2> /dev/null
cp ~/.m2/personal.settings.xml ~/.m2/settings.xml

# updateMatchingVersions=false: seed4j-api keeps its own version, even when it is the same as the project version
if [[ "$1" == "patch" ]]; then
  echo "*** version: remove SNAPSHOT and keep the version"
  ./mvnw versions:set -DremoveSnapshot -DupdateMatchingVersions=false versions:commit -q

elif [[ "$1" == "minor" ]]; then
  echo "*** version: remove SNAPSHOT and change to minor version"
  ./mvnw versions:set -DremoveSnapshot -DupdateMatchingVersions=false versions:commit -q
  ./mvnw build-helper:parse-version versions:set \
    -DnewVersion=\${parsedVersion.majorVersion}.\${parsedVersion.nextMinorVersion}.0 \
    -DupdateMatchingVersions=false versions:commit -q
elif [[ "$1" == "major" ]]; then
  echo "*** version: remove SNAPSHOT and change to major version"
  ./mvnw versions:set -DremoveSnapshot -DupdateMatchingVersions=false versions:commit -q
  ./mvnw build-helper:parse-version versions:set \
    -DnewVersion=\${parsedVersion.nextMajorVersion}.0.0 \
    -DupdateMatchingVersions=false versions:commit -q
else
  show_syntax
fi

echo "*** calculate release version..."
releaseVersion=$(maven_value -N -Dexpression=project.version)

if [[ -n $apiReleaseVersion ]]; then
  echo "*** seed4j-api version: ${apiReleaseVersion}"
  ./mvnw versions:set -DgroupId=com.seed4j -DartifactId=seed4j-api \
    -DoldVersion="${currentApiVersion}" -DnewVersion="${apiReleaseVersion}" -DgenerateBackupPoms=false -q
  ./mvnw -N versions:set-property -Dproperty=seed4j-api.version -DnewVersion="${apiReleaseVersion}" -DgenerateBackupPoms=false -q
fi

echo "*** update version in package.json"
npm version "${releaseVersion}" --no-git-tag-version --workspaces --include-workspace-root

echo "*** git: commit, tag and push tag..."
git add . && git commit -m "Release v${releaseVersion}"
git tag -a v"${releaseVersion}" -m "Release v${releaseVersion}"
git push $GIT_REMOTE v"${releaseVersion}"
if [[ -n $apiReleaseVersion ]]; then
  git tag -a seed4j-api-v"${apiReleaseVersion}" -m "Release seed4j-api v${apiReleaseVersion}"
  git push $GIT_REMOTE seed4j-api-v"${apiReleaseVersion}"
fi

echo "*** build and publish to maven central"
if [[ -n $apiReleaseVersion ]]; then
  ./mvnw deploy -DskipTests -Drelease
else
  echo "*** seed4j-api ${currentApiVersion} is already published: not deployed"
  ./mvnw deploy -DskipTests -Drelease -pl '!seed4j-api'
fi

echo "*** version: add SNAPSHOT"
./mvnw build-helper:parse-version versions:set \
  -DnewVersion=\${parsedVersion.majorVersion}.\${parsedVersion.minorVersion}.\${parsedVersion.nextIncrementalVersion}-SNAPSHOT \
  -DupdateMatchingVersions=false versions:commit -q
if [[ -n $apiReleaseVersion ]]; then
  echo "*** seed4j-api baseline: ${apiReleaseVersion}"
  ./mvnw -N versions:set-property -Dproperty=seed4j-api.baseline-version -DnewVersion="${apiReleaseVersion}" -DgenerateBackupPoms=false -q
fi

echo "*** put back old settings.xml"
rm ~/.m2/settings.xml
mv ~/.m2/settings.xml.save ~/.m2/settings.xml 2> /dev/null

echo "*** git: commit, push to $GIT_MAIN_BRANCH..."
nextVersion=$(maven_value -N -Dexpression=project.version)
npm version "${nextVersion}" --no-git-tag-version --workspaces --include-workspace-root
git add . && git commit -m "Update to next version v${nextVersion}"
git push $GIT_REMOTE $GIT_MAIN_BRANCH
