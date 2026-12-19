"""Exercise the reminder selector on small, real PR diffs without a network."""

import os
import subprocess
import tempfile
import unittest
from contextlib import chdir
from datetime import date, timedelta
from pathlib import Path
from unittest.mock import patch

from reminder_runtime import pr_platforms, select


class ReminderRuntimeTests(unittest.TestCase):
    def test_alternate_sundays_across_week_53(self):
        for week in range(6):
            sunday = date(2026, 12, 20) + timedelta(weeks=week)
            expected = {"ios", "android"} if week % 2 == 0 else set()
            self.assertEqual(select("schedule", "refs/heads/main", sunday), expected)

    def test_release_always_checks_both_platforms_even_in_off_week(self):
        for event in ("workflow_dispatch", "push"):
            ref = "refs/heads/release/oquturbo/1.0.1"
            self.assertEqual(select(event, ref, date(2026, 12, 27)), {"ios", "android"})
            with self.assertRaises(SystemExit):
                select(event, "refs/heads/main", date(2026, 12, 27))

    def test_pr_diffs(self):
        with tempfile.TemporaryDirectory() as root, chdir(root):
            def git(*args):
                subprocess.run(["git", *args], check=True, stdout=subprocess.DEVNULL)

            git("init", "-q", "-b", "main")
            git("config", "user.name", "Test")
            git("config", "user.email", "test@example.com")
            git("commit", "--allow-empty", "-m", "Base")

            def change(path, text, expected):
                file = Path(path)
                file.parent.mkdir(parents=True, exist_ok=True)
                file.write_text(text, encoding="utf-8")
                git("add", path)
                git("commit", "-m", path)
                with patch.dict(os.environ, BASE_SHA="HEAD^", HEAD_SHA="HEAD"):
                    actual = select("pull_request", "refs/pull/1/merge", date(2026, 12, 20))
                self.assertEqual(actual, expected, path)

            both = {"android", "ios"}
            change("feature/wordflowgame/src/commonMain/Game.kt", "game", set())
            change("scripts/qa-android-reminders-runner.py", "qa", {"android"})
            change("app/oquturbo/shared/src/iosMain/IosReminderRuntime.kt", "ios", {"ios"})
            self.assertEqual(pr_platforms("HEAD~2", "HEAD"), both)
            change("app/oquturbo/androidApp/src/main/AndroidManifest.xml", "manifest", {"android"})
            change("scripts/ios-host-clock.c", "clock", {"ios"})
            change("core/data/src/commonMain/repository/SettingsRepository.kt", "settings", both)
            change("feature/profile/src/commonMain/ReminderSettingsCard.kt", "card", both)
            change("app/oquturbo/shared/src/commonMain/reminders/PracticeReminderController.kt", "shared", both)
            graph = "app/oquturbo/shared/src/commonMain/shared/App.kt"
            change(graph, "gameScreen(onHistoryClick = { navigateToStatsMode() })", set())
            change(graph, "startDestination = HomeRoute", both)
            strings = "resources/src/commonMain/composeResources/values-kk/strings.xml"
            reminder = '<string name="reminder_notification_title">A</string>\n'
            game = '<string name="game_title">B</string>\n'
            change(strings, reminder, both)
            change(strings, reminder + game, set())
            change(strings, game, both)
            change(strings, game + '<string name="home_today_welcome">C</string>', both)
            git("mv", "scripts/ios-host-clock.c", "old-clock.c")
            git("commit", "-m", "Move clock helper")
            self.assertEqual(pr_platforms("HEAD^", "HEAD"), {"ios"})
