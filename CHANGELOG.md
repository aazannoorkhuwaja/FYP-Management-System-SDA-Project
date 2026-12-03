# Changelog

## [1.0.0] - 2026-12-03

First packaged release. See the [release notes](docs/releases/v1.0.0.md).

### Added
- Upload Document and Upload New Version actions on the Documents screen (FR-13).
- Uploaded files are copied into `data/documents/<group>/`, one file per version.
- Open and Version History actions for documents; supervisors can open a document from Progress Review.
- `build.sh` and `build.bat` to compile for Java 8, run all tests and package a runnable JAR.
- GitHub Actions workflow that tests on Java 8 and 21 and publishes a release for `v*` tags.
- `DocumentControllerTest`.
- Screenshots in `docs/screenshots/`.

### Fixed
- The upload screen could not be reached from anywhere in the app.
- Demo documents showed `null` upload dates.
- An unreadable `database.dat` was silently replaced by demo data on the next save. It is now kept aside and the backup is restored.
- The app did not compile on Java 8, despite the README saying JDK 8+.
- The Refresh button overlapped the heading on all three dashboards.
- Restoring a dashboard from maximized could hide the sidebar's Logout button.
- The login screen tagline was truncated.
- A diagram filename containing `:` broke checkouts on Windows.

### Changed
- GitHub's "Source code" downloads leave out videos and legacy folders (about 110 MB down to 3.4 MB).
