#!/usr/bin/env bash
set -euo pipefail
script_dir="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
repo_path="${1:-$HOME/medical-config-repo}"
names=(patient-service.properties patient-service-dev.properties patient-service-prod.properties)
mkdir -p -- "$repo_path"
repo_path="$(cd -- "$repo_path" && pwd)"

if [[ ! -e "$repo_path/.git" ]]; then
    for name in "${names[@]}"; do
        if [[ -e "$repo_path/$name" ]]; then
            echo "Existing unversioned config file. Choose another path." >&2
            exit 1
        fi
    done
    git -C "$repo_path" init -b main
fi
if [[ "$(git -C "$repo_path" branch --show-current)" != main ]]; then
    echo "This setup script expects branch main." >&2
    exit 1
fi
if [[ -n "$(git -C "$repo_path" status --porcelain -- "${names[@]}")" ]]; then
    echo "Commit your existing config changes before running this script." >&2
    exit 1
fi
for name in "${names[@]}"; do
    [[ -f "$script_dir/medical-config-repo/$name" ]]
done
for name in "${names[@]}"; do
    cp -- "$script_dir/medical-config-repo/$name" "$repo_path/$name"
done
git -C "$repo_path" add -- "${names[@]}"
if git -C "$repo_path" diff --cached --quiet -- "${names[@]}"; then
    :
else
    diff_status=$?
    if [[ $diff_status -ne 1 ]]; then exit "$diff_status"; fi
    git -C "$repo_path" commit -m "Update patient service configuration" -- "${names[@]}"
fi
echo "Repository path: $repo_path"
echo "Start Config Server, then Patient Service with --spring.profiles.active=dev or prod."
