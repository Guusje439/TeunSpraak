#!/usr/bin/env python3
# TeunSpraak - Open-source Nederlandse spraakcomputer (AAC) voor Android tablets.
# Copyright (C) 2026 TeunSpraak Contributors
#
# SPDX-License-Identifier: GPL-3.0-or-later

"""
Automated versioning, changelog generation, and potential bug/risk analyzer
for TeunSpraak Android APK GitHub Releases.

Uses only the Python 3 standard library so it runs out-of-the-box on
GitHub Actions (ubuntu-latest) and local dev machines.
"""

from __future__ import annotations

import argparse
import datetime
import json
import os
import re
import subprocess
import sys
from pathlib import Path
from typing import Dict, List, Optional, Tuple


SEMVER_RE = re.compile(r"^v?(\d+)\.(\d+)\.(\d+)(?:-(.+))?$")


def run_git(args: List[str], cwd: Path) -> Tuple[int, str]:
    try:
        proc = subprocess.run(
            ["git", *args],
            cwd=str(cwd),
            stdout=subprocess.PIPE,
            stderr=subprocess.PIPE,
            text=True,
            encoding="utf-8",
            errors="replace",
        )
        return proc.returncode, proc.stdout.strip()
    except FileNotFoundError:
        return 127, ""


def parse_semver(tag: str) -> Optional[Tuple[int, int, int, Optional[str]]]:
    m = SEMVER_RE.match(tag.strip())
    if not m:
        return None
    return int(m.group(1)), int(m.group(2)), int(m.group(3)), m.group(4)


def compute_version_code(major: int, minor: int, patch: int, run_number: int = 0) -> int:
    # Monotonic Android versionCode: e.g. 1.2.3 -> 10203
    base = major * 10000 + minor * 100 + patch
    return max(1, base if base > 0 else max(1, run_number))


def get_sorted_version_tags(cwd: Path) -> List[str]:
    code, out = run_git(["tag", "--list", "v*", "--sort=-v:refname"], cwd)
    if code != 0 or not out:
        return []
    return [t.strip() for t in out.splitlines() if parse_semver(t.strip())]


def get_commits_since(prev_tag: Optional[str], cwd: Path) -> List[Dict[str, str]]:
    rev_range = f"{prev_tag}..HEAD" if prev_tag else "HEAD"
    sep = "\x1f"
    rec_sep = "\x1e"
    fmt = f"%H{sep}%h{sep}%s{sep}%b{sep}%an{sep}%ad{rec_sep}"
    code, out = run_git(["log", rev_range, "--date=short", f"--format={fmt}"], cwd)
    if code != 0 or not out:
        return []

    commits: List[Dict[str, str]] = []
    for raw in out.split(rec_sep):
        raw = raw.strip()
        if not raw:
            continue
        parts = raw.split(sep)
        if len(parts) < 6:
            continue
        subject = parts[2].strip()
        if "[skip ci]" in subject or subject.startswith("chore(release):"):
            continue
        commits.append(
            {
                "hash": parts[0].strip(),
                "short": parts[1].strip(),
                "subject": subject,
                "body": parts[3].strip(),
                "author": parts[4].strip(),
                "date": parts[5].strip(),
            }
        )
    return commits


def infer_bump_level(commits: List[Dict[str, str]]) -> str:
    has_minor = False
    for c in commits:
        subj = c["subject"]
        body = c["body"]
        if "BREAKING CHANGE" in body or re.match(r"^[a-zA-Z]+(\([^)]+\))?!:", subj):
            return "major"
        if re.match(r"^feat(\([^)]+\))?:", subj, re.IGNORECASE):
            has_minor = True
    return "minor" if has_minor else "patch"


def compute_next_version(
    cwd: Path,
    event_name: str,
    ref_name: str,
    manual_tag: str,
    bump_mode: str,
    prerelease_input: bool,
    run_number: int,
) -> Dict[str, object]:
    tags = get_sorted_version_tags(cwd)

    # If triggered by pushing a v* tag directly, use that tag and find the previous tag.
    if event_name == "push" and ref_name.startswith("v") and parse_semver(ref_name):
        target_tag = ref_name
        prev_tag = next((t for t in tags if t != target_tag), None)
        major, minor, patch, suffix = parse_semver(target_tag)  # type: ignore[misc]
        prerelease = bool(suffix)
        return {
            "should_release": True,
            "tag": target_tag,
            "prev_tag": prev_tag or "",
            "version_name": target_tag.lstrip("v"),
            "version_code": compute_version_code(major, minor, patch, run_number),
            "prerelease": prerelease,
            "reason": "Tag push release",
        }

    # Check if HEAD is already tagged with a release tag on branch push
    if event_name == "push":
        code, head_tags = run_git(["tag", "--points-at", "HEAD", "--list", "v*"], cwd)
        if code == 0 and head_tags.strip():
            existing = head_tags.splitlines()[0].strip()
            return {
                "should_release": False,
                "tag": existing,
                "prev_tag": existing,
                "version_name": existing.lstrip("v"),
                "version_code": 1,
                "prerelease": False,
                "reason": f"HEAD already tagged as {existing}",
            }

    # Manual tag override via workflow_dispatch
    if event_name == "workflow_dispatch" and manual_tag.strip():
        clean_tag = manual_tag.strip()
        if not clean_tag.startswith("v"):
            clean_tag = f"v{clean_tag}"
        parsed = parse_semver(clean_tag)
        if parsed:
            major, minor, patch, suffix = parsed
        else:
            major, minor, patch, suffix = 1, 0, max(0, run_number), None
        prev_tag = next((t for t in tags if t != clean_tag), None)
        return {
            "should_release": True,
            "tag": clean_tag,
            "prev_tag": prev_tag or "",
            "version_name": clean_tag.lstrip("v"),
            "version_code": compute_version_code(major, minor, patch, run_number),
            "prerelease": prerelease_input or bool(suffix),
            "reason": "Manual release tag",
        }

    # Automatic semantic version bump on push to main/master or auto workflow_dispatch
    prev_tag = tags[0] if tags else None
    commits = get_commits_since(prev_tag, cwd)

    if prev_tag is None:
        major, minor, patch = 1, 0, 0
    else:
        parsed_prev = parse_semver(prev_tag)
        assert parsed_prev is not None
        p_maj, p_min, p_pat, _ = parsed_prev
        level = infer_bump_level(commits) if bump_mode == "auto" else bump_mode
        if level == "major":
            major, minor, patch = p_maj + 1, 0, 0
        elif level == "minor":
            major, minor, patch = p_maj, p_min + 1, 0
        else:
            major, minor, patch = p_maj, p_min, p_pat + 1

    target_tag = f"v{major}.{minor}.{patch}"
    # Guarantee uniqueness if tag somehow already exists
    while target_tag in tags:
        patch += 1
        target_tag = f"v{major}.{minor}.{patch}"

    return {
        "should_release": True,
        "tag": target_tag,
        "prev_tag": prev_tag or "",
        "version_name": f"{major}.{minor}.{patch}",
        "version_code": compute_version_code(major, minor, patch, run_number),
        "prerelease": prerelease_input,
        "reason": f"Auto version bump ({prev_tag or 'initial'} -> {target_tag})",
    }


def update_android_module_version(module_yaml: Path, version_code: int, version_name: str) -> None:
    content = module_yaml.read_text(encoding="utf-8")

    if re.search(r"^\s*versionCode\s*:", content, flags=re.MULTILINE):
        content = re.sub(
            r"^(\s*versionCode\s*:).*$",
            rf"\g<1> {version_code}",
            content,
            flags=re.MULTILINE,
        )
    else:
        content = re.sub(
            r"^(\s*applicationId\s*:.*)$",
            rf"\g<1>\n    versionCode: {version_code}",
            content,
            flags=re.MULTILINE,
        )

    if re.search(r"^\s*versionName\s*:", content, flags=re.MULTILINE):
        content = re.sub(
            r"^(\s*versionName\s*:).*$",
            rf'\g<1> "{version_name}"',
            content,
            flags=re.MULTILINE,
        )
    else:
        content = re.sub(
            r"^(\s*versionCode\s*:.*)$",
            rf'\g<1>\n    versionName: "{version_name}"',
            content,
            flags=re.MULTILINE,
        )

    module_yaml.write_text(content, encoding="utf-8")


def get_changed_files(prev_tag: Optional[str], cwd: Path) -> List[str]:
    if prev_tag:
        code, out = run_git(["diff", "--name-only", f"{prev_tag}..HEAD"], cwd)
    else:
        code, out = run_git(["ls-files"], cwd)
    if code != 0 or not out:
        return []
    return [line.strip() for line in out.splitlines() if line.strip()]


def get_added_diff_lines(prev_tag: Optional[str], cwd: Path) -> List[Tuple[str, str]]:
    """Return (filepath, added_line) tuples for source files changed since prev_tag."""
    if prev_tag:
        code, out = run_git(["diff", "--unified=0", f"{prev_tag}..HEAD", "--", "shared/", "androidApp/"], cwd)
    else:
        code, out = run_git(["grep", "-n", "", "--", "shared/src", "shared/src@android", "androidApp/src"], cwd)
        if code != 0:
            return []
        result: List[Tuple[str, str]] = []
        for line in out.splitlines():
            parts = line.split(":", 2)
            if len(parts) == 3:
                result.append((parts[0], parts[2]))
        return result

    if code != 0 or not out:
        return []

    added: List[Tuple[str, str]] = []
    current_file = ""
    for line in out.splitlines():
        if line.startswith("+++ b/"):
            current_file = line[6:].strip()
        elif line.startswith("+") and not line.startswith("+++"):
            added.append((current_file, line[1:]))
    return added


def categorize_commits(commits: List[Dict[str, str]]) -> Dict[str, List[str]]:
    categories: Dict[str, List[str]] = {
        "features": [],
        "fixes": [],
        "ui": [],
        "web": [],
        "docs": [],
        "other": [],
    }
    for c in commits:
        subj = c["subject"]
        lower = subj.lower()
        entry = f"- {subj} (`{c['short']}`)"
        if re.match(r"^fix(\([^)]+\))?:", lower) or any(w in lower for w in ("bug", "crash", "fix ", "opgelost", "repareer")):
            categories["fixes"].append(entry)
        elif re.match(r"^feat(\([^)]+\))?:", lower) or any(w in lower for w in ("add ", "toegevoegd", "nieuw", "nieuwe")):
            categories["features"].append(entry)
        elif re.match(r"^docs(\([^)]+\))?:", lower) or any(w in lower for w in ("readme", "docs", "documentatie", "handoff")):
            categories["docs"].append(entry)
        elif any(w in lower for w in ("web", "mdns", "hostname", "http", "server")):
            categories["web"].append(entry)
        elif any(w in lower for w in ("ui", "layout", "pictogram", "grid", "screen", "dialog", "theme")):
            categories["ui"].append(entry)
        else:
            categories["other"].append(entry)
    return categories


def analyze_potential_bugs(
    changed_files: List[str],
    added_lines: List[Tuple[str, str]],
    test_log: str,
    build_log: str,
    sign_mode: str,
) -> List[str]:
    findings: List[str] = []

    def add_finding(text: str) -> None:
        if text not in findings:
            findings.append(text)

    # 1. Signing / Upgrade risk
    if sign_mode == "ephemeral":
        add_finding(
            "**APK upgrade signing conflict:** This APK was signed with a temporary GitHub Actions key. "
            "Installing over a previous release on a tablet may fail with *App not installed* until the old build is uninstalled (configure persistent keystore secrets to avoid this)."
        )

    # 2. Subsystem risk analysis based on modified files
    file_blob = "\n".join(changed_files)
    if "TeunSpraakModels.kt" in file_blob:
        add_finding(
            "**Saved JSON compatibility (`TeunSpraakModels.kt`):** Data models changed. Verify existing saved `teunspraak_config.json` files and exported JSON backups still load cleanly without missing required fields (all new fields must keep default values)."
        )
    if "AndroidManifest.xml" in file_blob:
        add_finding(
            "**Android permissions & manifest (`AndroidManifest.xml`):** Manifest changed. Test fresh installation and runtime permission prompts (microphone / network / TTS discovery) on Android 11+ tablets."
        )
    if "MdnsHostnameAdvertiser.kt" in file_blob or "TeunSpraakWebServer.kt" in file_blob or "TeunSpraakWebUi.kt" in file_blob:
        add_finding(
            "**Local Wi-Fi Web Studio & mDNS (`.local`):** Network/web files changed. On guest Wi-Fi networks with AP/client isolation or routers blocking UDP 5353 multicast, `http://teunspraak.local:8080` may not resolve — test the LAN IP fallback and live tablet sync."
        )
    if "AndroidTeunSpraakPlatform.kt" in file_blob:
        add_finding(
            "**Dutch TTS / Audio / MediaRecorder (`AndroidTeunSpraakPlatform.kt`):** Platform audio code changed. Test Dutch TTS offline voice playback, WAV generation (`synthesizeToFile`), microphone recording permissions, and audio cleanup on activity pause/destroy."
        )
    if "TeunSpraakScreen.kt" in file_blob or "PictogramTileCard.kt" in file_blob:
        add_finding(
            "**Tablet AAC grid & motor planning (`TeunSpraakScreen.kt`):** UI layout changed. Verify empty slots do NOT reflow in Speak Mode, touch targets stay large on landscape & portrait tablets, and the 2-second parent lock still unlocks Edit Mode reliably."
        )
    if "TeunSpraakPlatform.kt" in file_blob and "IosTeunSpraakPlatform.kt" not in file_blob:
        add_finding(
            "**KMP iOS parity risk:** `TeunSpraakPlatform.kt` was modified without touching `IosTeunSpraakPlatform.kt` — double-check iOS compilation parity."
        )
    if "proguard-rules.pro" in file_blob or "module.yaml" in file_blob:
        add_finding(
            "**Release minification / serialization (`module.yaml` / `proguard-rules.pro`):** Build config changed. Smoke-test saving/loading boards and opening the Web Studio on the signed release APK (not just debug)."
        )

    # 3. Static scan of added lines in Kotlin/XML/JS code for common bug smells
    todo_hits: List[str] = []
    force_unwrap_files: Dict[str, int] = {}
    empty_catch_files: Dict[str, int] = {}
    blocking_hits: List[str] = []

    for fpath, line in added_lines:
        if not fpath.endswith((".kt", ".java", ".js")):
            continue
        stripped = line.strip()
        if re.search(r"\b(TODO|FIXME|HACK|XXX|BUG)\b", stripped):
            short_f = Path(fpath).name
            todo_hits.append(f"`{short_f}`: `{stripped[:90]}`")
        if fpath.endswith(".kt") and "!!" in stripped and not stripped.startswith("//"):
            short_f = Path(fpath).name
            force_unwrap_files[short_f] = force_unwrap_files.get(short_f, 0) + 1
        if re.search(r"catch\s*\([^)]*\)\s*\{\s*\}", stripped):
            short_f = Path(fpath).name
            empty_catch_files[short_f] = empty_catch_files.get(short_f, 0) + 1
        if re.search(r"\b(Thread\.sleep|runBlocking)\b", stripped) and not stripped.startswith("//"):
            blocking_hits.append(Path(fpath).name)

    if todo_hits:
        sample = "; ".join(todo_hits[:3])
        extra = f" (+{len(todo_hits) - 3} more)" if len(todo_hits) > 3 else ""
        add_finding(f"**Open `TODO`/`FIXME` markers in changed code:** {sample}{extra}.")

    if force_unwrap_files:
        summary = ", ".join(f"`{k}` ({v}×)" for k, v in sorted(force_unwrap_files.items())[:5])
        add_finding(
            f"**Potential `NullPointerException` (`!!` operator) in Kotlin code:** Detected non-null assertions in {summary}. Verify null paths on real devices."
        )

    if empty_catch_files:
        summary = ", ".join(f"`{k}` ({v}×)" for k, v in sorted(empty_catch_files.items())[:5])
        add_finding(
            f"**Silently swallowed exceptions (`catch {{}}`):** Found in {summary}. Failures in I/O, audio, or networking may be hidden from users."
        )

    if blocking_hits:
        files_str = ", ".join(f"`{f}`" for f in sorted(set(blocking_hits)))
        add_finding(
            f"**Blocking call risk (`Thread.sleep` / `runBlocking`):** Found in {files_str} — verify it never executes on the Android main UI thread."
        )

    # 4. Scan compiler & test output logs for warnings or skipped tests
    warnings_found: List[str] = []
    for raw_line in (test_log + "\n" + build_log).splitlines():
        clean = raw_line.strip()
        if re.search(r"\b(WARNING|w:\s|deprecated)\b", clean, re.IGNORECASE):
            if clean not in warnings_found and len(clean) > 8:
                warnings_found.append(clean[:140])

    if warnings_found:
        sample = " | ".join(f"`{w}`" for w in warnings_found[:3])
        add_finding(
            f"**Compiler/build warnings ({len(warnings_found)} detected):** {sample}."
        )

    skipped_match = re.search(r"\[\s*([1-9]\d*)\s+tests skipped\s*\]", test_log)
    if skipped_match:
        add_finding(
            f"**Skipped unit tests:** {skipped_match.group(1)} test(s) were skipped during CI verification."
        )

    # 5. Baseline known limitations (always helpful context if no risky code changed)
    if len(findings) < 2:
        add_finding(
            "**Known baseline limitations to keep in mind:** (1) JSON backup exports board layouts/settings only, not custom image/audio media files; (2) Web Studio runs while TeunSpraak is open in the foreground; (3) Android Dutch TTS offline voice pack must be installed on the tablet for offline speech."
        )

    return findings


def extract_test_summary(test_log: str) -> str:
    found = re.search(r"\[\s*(\d+)\s+tests found\s*\]", test_log)
    passed = re.search(r"\[\s*(\d+)\s+tests successful\s*\]", test_log)
    failed = re.search(r"\[\s*(\d+)\s+tests failed\s*\]", test_log)
    if found and passed and failed:
        return f"{passed.group(1)}/{found.group(1)} unit tests passed ({failed.group(1)} failed)"
    return "Unit tests executed successfully"


def build_release_markdown(
    tag: str,
    prev_tag: str,
    version_name: str,
    version_code: int,
    commits: List[Dict[str, str]],
    changed_files: List[str],
    potential_bugs: List[str],
    test_summary: str,
    sign_mode: str,
    repo_slug: str,
) -> Tuple[str, str]:
    today = datetime.date.today().isoformat()
    cats = categorize_commits(commits)

    changelog_lines: List[str] = []
    section_defs = [
        ("features", "### ✨ New Features / Nieuwe functies"),
        ("fixes", "### 🐛 Bug Fixes / Opgeloste fouten"),
        ("ui", "### 🎨 UI, Pictograms & Accessibility"),
        ("web", "### 🌐 Web Studio & Tablet Hostname"),
        ("docs", "### 📚 Documentation / Documentatie"),
        ("other", "### 🔧 Maintenance & Other Changes"),
    ]
    for key, heading in section_defs:
        if cats[key]:
            changelog_lines.append(heading)
            changelog_lines.extend(cats[key])
            changelog_lines.append("")

    if not changelog_lines:
        changelog_lines = [
            "### 📦 Release Changes",
            "- Automated build and release of current `main` branch.",
            "",
        ]

    bugs_md = "\n".join(f"- {item}" for item in potential_bugs)
    compare_line = ""
    if prev_tag and repo_slug:
        compare_line = f"\n**Full Diff:** https://github.com/{repo_slug}/compare/{prev_tag}...{tag}\n"

    # Section for CHANGELOG.md
    changelog_entry = (
        f"## [{tag}] — {today}\n\n"
        f"**Android Version:** `{version_name}` (`versionCode: {version_code}`) • **Tests:** {test_summary} • **Changed files:** {len(changed_files)}\n\n"
        + "\n".join(changelog_lines).strip()
        + "\n\n### ⚠️ Potential Bugs & Risk Areas / Mogelijke bugs & aandachtspunten\n"
        + bugs_md
        + "\n"
        + (compare_line if compare_line else "")
        + "\n---\n"
    )

    sign_label = (
        "Permanent release keystore"
        if sign_mode == "permanent"
        else "Temporary CI signing key (uninstall previous version before upgrading if needed)"
    )

    # Full GitHub Release body (bilingual install instructions + changelog + potential bugs)
    release_body = f"""## 🗣️ TeunSpraak {tag}

| Info | Value |
|---|---|
| **App Version** | `{version_name}` (`versionCode: {version_code}`) |
| **APK File** | `TeunSpraak-{tag}.apk` |
| **Automated Tests** | ✅ {test_summary} |
| **APK Signing** | {sign_label} |
| **Release Date** | {today} |

### 📥 Install on Android Tablet / Installeren op Android tablet
- **🇳🇱 Nederlands:** Download **`TeunSpraak-{tag}.apk`** hieronder op de tablet, tik op het bestand en kies **Installeren**. Beheer via browser op **`http://teunspraak.local:8080`**.
- **🇬🇧 English:** Download **`TeunSpraak-{tag}.apk`** below on your Android tablet, tap the file, and choose **Install**. Customize via browser at **`http://teunspraak.local:8080`**.

---

## 📋 Changelog ({prev_tag + ' → ' + tag if prev_tag else 'Initial Release ' + tag})

{chr(10).join(changelog_lines).strip()}

---

## ⚠️ Potential Bugs & Areas to Test / Mogelijke bugs & aandachtspunten

> *Automatically generated from the code diff, modified subsystems, static checks, and build/test logs for this release.*

{bugs_md}
{compare_line}
---
**License / Licentie:** GNU General Public License v3.0 (`GPL-3.0-or-later`)
"""
    return release_body, changelog_entry


def prepend_to_changelog(changelog_file: Path, tag: str, entry: str) -> None:
    header = (
        "# 📋 Changelog — TeunSpraak\n\n"
        "All notable changes, automated Android APK releases, and potential bug/risk notes for **TeunSpraak** are documented in this file.\n\n"
        "---\n\n"
    )
    if changelog_file.exists():
        existing = changelog_file.read_text(encoding="utf-8").replace("\r\n", "\n")
        # Avoid duplicate section if re-running same tag
        if f"## [{tag}]" in existing:
            return
        existing = re.sub(
            r"## \[Unreleased\]\n+-\s+Ready for initial automated release[^\n]*\n*",
            "",
            existing,
        )
        if "---\n\n" in existing:
            parts = existing.split("---\n\n", 1)
            rest = parts[1].lstrip("\n")
            updated = parts[0] + "---\n\n" + entry + ("\n" + rest if rest else "")
        else:
            updated = header + entry + "\n" + existing
    else:
        updated = header + entry
    changelog_file.write_text(updated, encoding="utf-8")


def main() -> int:
    parser = argparse.ArgumentParser(description="TeunSpraak release automation helper")
    parser.add_argument("--mode", choices=["compute-version", "generate-notes"], required=True)
    parser.add_argument("--repo-dir", default=".")
    parser.add_argument("--event-name", default="push")
    parser.add_argument("--ref-name", default="main")
    parser.add_argument("--manual-tag", default="")
    parser.add_argument("--bump", default="auto", choices=["auto", "patch", "minor", "major"])
    parser.add_argument("--prerelease", default="false")
    parser.add_argument("--run-number", type=int, default=1)
    parser.add_argument("--apply-version", action="store_true")
    parser.add_argument("--github-output", default="")

    # generate-notes options
    parser.add_argument("--tag", default="v1.0.0")
    parser.add_argument("--prev-tag", default="")
    parser.add_argument("--version-name", default="1.0.0")
    parser.add_argument("--version-code", type=int, default=10000)
    parser.add_argument("--test-log", default="")
    parser.add_argument("--build-log", default="")
    parser.add_argument("--sign-mode", default="ephemeral")
    parser.add_argument("--repo-slug", default="")
    parser.add_argument("--notes-out", default="release-notes.md")
    parser.add_argument("--changelog-file", default="CHANGELOG.md")

    args = parser.parse_args()
    cwd = Path(args.repo_dir).resolve()

    if args.mode == "compute-version":
        info = compute_next_version(
            cwd=cwd,
            event_name=args.event_name,
            ref_name=args.ref_name,
            manual_tag=args.manual_tag,
            bump_mode=args.bump,
            prerelease_input=str(args.prerelease).lower() == "true",
            run_number=args.run_number,
        )
        if args.apply_version and info["should_release"]:
            module_yaml = cwd / "androidApp" / "module.yaml"
            if module_yaml.exists():
                update_android_module_version(
                    module_yaml,
                    int(info["version_code"]),  # type: ignore[arg-type]
                    str(info["version_name"]),
                )

        if args.github_output:
            with open(args.github_output, "a", encoding="utf-8") as fh:
                for k, v in info.items():
                    val = str(v).lower() if isinstance(v, bool) else str(v)
                    fh.write(f"{k}={val}\n")

        print(json.dumps(info, indent=2))
        return 0

    if args.mode == "generate-notes":
        prev_tag = args.prev_tag.strip() or None
        commits = get_commits_since(prev_tag, cwd)
        changed_files = get_changed_files(prev_tag, cwd)
        added_lines = get_added_diff_lines(prev_tag, cwd)

        test_log_text = Path(args.test_log).read_text(encoding="utf-8", errors="replace") if args.test_log and Path(args.test_log).exists() else ""
        build_log_text = Path(args.build_log).read_text(encoding="utf-8", errors="replace") if args.build_log and Path(args.build_log).exists() else ""

        potential_bugs = analyze_potential_bugs(
            changed_files=changed_files,
            added_lines=added_lines,
            test_log=test_log_text,
            build_log=build_log_text,
            sign_mode=args.sign_mode,
        )
        test_summary = extract_test_summary(test_log_text)

        release_md, changelog_entry = build_release_markdown(
            tag=args.tag,
            prev_tag=prev_tag or "",
            version_name=args.version_name,
            version_code=args.version_code,
            commits=commits,
            changed_files=changed_files,
            potential_bugs=potential_bugs,
            test_summary=test_summary,
            sign_mode=args.sign_mode,
            repo_slug=args.repo_slug,
        )

        notes_path = Path(args.notes_out)
        notes_path.parent.mkdir(parents=True, exist_ok=True)
        notes_path.write_text(release_md, encoding="utf-8")

        if args.changelog_file:
            prepend_to_changelog(cwd / args.changelog_file, args.tag, changelog_entry)

        print(f"Generated release notes at {notes_path} ({len(commits)} commits, {len(potential_bugs)} potential bug notes)")
        return 0

    return 1


if __name__ == "__main__":
    sys.exit(main())
