# Project Snapshot: {project-name}

> Auto-generated: on `/esb:init` execution | Updated: on `/esb:status` execution
> This file is referenced alongside Pattern files when `/esb:feature` runs to minimize file scanning.

## Project Settings

- **Workspace name**: {workspace-name}
- **Active projects**: {admin, front} or {admin, front, api}
- **DB**: H2 / MySQL
- **Created**: {date}
- **Last updated**: {date}

---

## Domain List

| Domain | Entity | WebController | Controller | Service | Repository | File Attachment | Notes |
|--------|--------|:------------:|:----------:|:-------:|:----------:|:--------------:|-------|
| (example) exampleBoard | O | O | O | O | O | O (EXAMPLE_REP, EXAMPLE_PUBLIC) | Board |
| (example) notice | O | O | O | O | O | - | Notice |

> New domains are automatically added to this table when `/esb:feature` runs.

---

## DataInitializer Status

### Admin URI

- **Last URI ID**: `uri.admin.board.{last-domain}`
- **Last order number**: {number}

### Front URI

- **Last URI ID**: `uri.front.board.{last-domain}`
- **Last order number**: {number}

> The next order number is checked here when `/esb:feature` runs.

---

## FileUploadType Status

| Enum Value | Domain | Storage Path | Allowed Types |
|-----------|--------|-------------|---------------|
| (default) OG_IMAGE | Common | /og | IMAGE |
| (default) EDITOR_IMAGE | Common | /editor | IMAGE |
| (default) EXAMPLE_REP | exampleBoard | /example | IMAGE |
| (default) EXAMPLE_PUBLIC | exampleBoard | /example | IMAGE, EXCEL, ... |

> Enum duplication is checked here when adding new file attachment features.

---

## Custom Extensions

Record project-specific patterns that deviate from Pattern file defaults below.

(Example)
- Additional auth method: API Key authentication
- Custom Interceptor: RequestLoggingInterceptor
- Additional JS library: Chart.js (dashboard)

---

## SecurityConfig Public Paths (Front)

| Path | Description |
|------|-------------|
| `/`, `/login`, `/signup` | Default public |
| `/board/notices` | Notices (unauthenticated access) |

> Referenced by `/esb:feature` when Front public path addition is needed.
