#!/usr/bin/env bash
set -euo pipefail
script_dir="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
repo_path="${1:-$HOME/medical-config-repo}"
mkdir -p -- "$repo_path"
repo_path="$(cd -- "$repo_path" && pwd)"
source_file="$script_dir/medical-config-repo/patient-service.properties"
target_file="$repo_path/patient-service.properties"

if [[ ! -e "$repo_path/.git" ]]; then
    if [[ -e "$target_file" ]]; then
        echo "An unversioned patient-service.properties exists. Choose another path." >&2
        exit 1
    fi
    git -C "$repo_path" init -b main
fi
if [[ "$(git -C "$repo_path" branch --show-current)" != main ]]; then
    echo "Repository must use main. Set CONFIG_GIT_LABEL if you use another branch." >&2
    exit 1
fi
if [[ -n "$(git -C "$repo_path" status --porcelain -- patient-service.properties)" ]]; then
    echo "Commit your existing patient-service.properties changes first." >&2
    exit 1
fi
cp -- "$source_file" "$target_file"
git -C "$repo_path" add -- patient-service.properties
if git -C "$repo_path" diff --cached --quiet; then
    :
else
    diff_status=$?
    if [[ $diff_status -ne 1 ]]; then exit "$diff_status"; fi
    git -C "$repo_path" commit -m "Move patient database configuration to Config Server" -- patient-service.properties
fi
echo "Set CONFIG_GIT_URI to this repository's file URI if needed."
echo "Repository path: $repo_path"
echo "Start Config Server, then Patient Service."
