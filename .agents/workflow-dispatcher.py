"""Launcher for a package installed at the project root or under .agents/."""

from dispatcher.cli import main


if __name__ == "__main__":
    raise SystemExit(main())
