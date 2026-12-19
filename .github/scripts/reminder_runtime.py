"""Select expensive reminder suites for OquTurbo PRs, schedules and releases."""

import os
import re
import subprocess
from datetime import date, datetime, timezone
from fnmatch import fnmatchcase


BOTH = frozenset({"ios", "android"})
FIRST_SUNDAY = date(2026, 12, 20)

# fnmatch's * spans directories. Keep platform-specific inputs out of the shared list.
SHARED = (
    "app/oquturbo/shared/src/commonMain/*",
    "app/oquturbo/shared/src/*Test/*Reminder*",
    "app/oquturbo/shared/build.gradle.kts",
    "feature/main/src/commonMain/*",
    "feature/home/src/commonMain/*",
    "feature/profile/src/commonMain/*",
    "core/data/*Reminder*",
    "core/data/*/reminders/*",
    "core/data/*/SettingsRepository.kt",
    "core/data/*/AppLanguage.kt",
    "core/data/*/DataModule.kt",
    "core/storage/common/src/commonMain/*",
    "core/storage/datastore/src/commonMain/*",
    "resources/build.gradle.kts",
    "resources/*[Rr]eminder*",
    "build.gradle.kts", "settings.gradle.kts", "gradle.properties", "gradle/*", "gradlew*",
    ".github/scripts/reminder_runtime.py",
    ".github/workflows/reminder-runtime.yml",
    ".github/workflows/release-oquturbo.yml",
)
PLATFORM = {
    "ios": (
        "app/oquturbo/iosApp/*",
        "app/oquturbo/shared/src/ios*",
        "core/storage/datastore/src/ios*",
        "scripts/*ios-*",
        ".github/workflows/pr-reminders-ios-runtime.yml",
    ),
    "android": (
        "app/oquturbo/androidApp/*",
        "app/oquturbo/shared/src/android*",
        "core/storage/datastore/src/android*",
        "scripts/*android*reminders*.py",
        "scripts/fixtures/reminders-api33-*",
        ".github/workflows/pr-reminders-android-runtime.yml",
    ),
}
RESOURCE_KEY = re.compile(r"^[+-].*\b(reminder_|profile_|home_|stats_today|oquturbo_navigation_)", re.M)
APP_NAVIGATION = re.compile(
    r"^[+-].*(reminder|home|profile|settings|startDestination|mainScreen|topLevelDestination|"
    r"navigationBar|bottomBar|currentTab|navController\s*=|modules|appState\s*\()", re.M | re.I
)


def pr_platforms(base, head):
    # Compare against the merge base. Include both sides of renames and all files on large PRs.
    diff = ["git", "diff", "--no-renames"]
    revision = f"{base}...{head}"
    paths = subprocess.check_output([*diff, "--name-only", "-z", revision, "--"])
    selected = set()
    for path in os.fsdecode(paths).split("\0"):
        platforms = {name for name, patterns in PLATFORM.items()
                     if any(fnmatchcase(path, pattern) for pattern in patterns)}
        if platforms:
            selected.update(platforms)
            continue

        # Games share the navigation graph and resource files with the tested screens.
        if fnmatchcase(path, "app/oquturbo/shared/src/commonMain/*/App.kt"):
            relevant = APP_NAVIGATION
        elif path.startswith("resources/src/commonMain/") and path.endswith((".xml", "/AppResource.kt")):
            relevant = RESOURCE_KEY
        elif any(fnmatchcase(path, pattern) for pattern in SHARED):
            return BOTH
        else:
            continue
        patch = subprocess.check_output([*diff, "-U0", revision, "--", path], encoding="utf-8")
        if relevant.search(patch):
            return BOTH
    return selected


def select(event, ref, today):
    if event == "pull_request":
        return pr_platforms(os.environ["BASE_SHA"], os.environ["HEAD_SHA"])
    if event == "schedule":
        # Count weeks continuously, including years with ISO week 53.
        weeks = (today - FIRST_SUNDAY).days // 7
        return BOTH if weeks % 2 == 0 else set()
    if event in ("push", "workflow_dispatch") and ref.startswith("refs/heads/release/oquturbo/"):
        return BOTH
    raise SystemExit("Expected a PR, schedule or OquTurbo release branch")


if __name__ == "__main__":
    platforms = select(os.environ["GITHUB_EVENT_NAME"], os.environ["GITHUB_REF"],
                       datetime.now(timezone.utc).date())
    for name in sorted(BOTH):
        print(f"{name}={str(name in platforms).lower()}")
