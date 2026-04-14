# ESB Plugin Usage Guide

> This file is auto-generated when `/esb:init` is executed.

## Frequently Used Commands

| Command | Description | Example |
|---------|-------------|---------|
| `/esb:status` | Check workspace status | `/esb:status` |
| `/esb:switch` | Switch active project | `/esb:switch front` |
| `/esb:feature` | Implement feature | `/esb:feature "Add FAQ feature"` |
| `/esb:run` | Run server | `/esb:run admin` |
| `/esb:design` | Apply UX design | `/esb:design "PR Center list"` |
| `/esb:compose` | Page composition | `/esb:compose home "공지 3건, 배너"` |
| `/esb:menu` | Register menus | `/esb:menu "COMPANY > About, PR CENTER > Notice"` |
| `/esb:todo` | Manage service stubs | `/esb:todo list`, `/esb:todo resolve captcha` |
| `/esb:ui` | Load UI skill | `/esb:ui front` |

## Feature Implementation Flow

```
1. Create task branch
   /esb:task "Implement Q&A board"

2. (Optional) Register all menus at once
   /esb:menu "COMPANY > About, COMPANY > History, PR CENTER > Notice, CONTACT US"

3. Implement feature (generated with minimal HTML)
   /esb:feature "Create Q&A board"
   or
   /esb:feature docs/features/feature-qna.md

4. (Optional) Check/resolve external service stubs
   /esb:todo list                   # View stub services status
   /esb:todo resolve captcha        # When ready to connect real service

5. Run server and test
   /esb:run admin

6. (After UX source sharing) Apply UX design
   /esb:design --git=<url>         # First time: Connect UX source
   /esb:design layout              # First time: Apply common layout
   /esb:design "Q&A list"          # Per-page UX application

6.5 (Optional) Compose feature data into pages
   /esb:compose home "공지 3건, 배너 슬라이드, 갤러리 4건 카드"

7. Commit & Push
   /esb:commit
   /esb:push
   /esb:pr
```

## Project Switching

```bash
/esb:switch admin    # Admin project (8081)
/esb:switch front    # User project (8082)
/esb:switch api      # API project (8080)
```

## UI Work

```bash
# Admin (Bootstrap)
/esb:ui admin "Modify dashboard"

# Front (Company UX Guide)
/esb:ui front "Modify Home page"
```

## UX Design Application

Flow for applying UX team's static HTML shared via Git to the Front project:

```bash
# 1. Connect UX source (first time only)
/esb:design --git=https://code.etribe.co.kr/.../front

# 2. Apply common layout (first time only)
#    header, footer, CSS/JS -> layout.html + assets/
/esb:design layout

# 3. Convert individual pages
/esb:design "PR Center list"
/esb:design "Company introduction"

# 4. Update UX source (after UX modifications)
/esb:design pull
```

## Command Details

### /esb:feature
Implement features from MD files or natural language

```bash
# Natural language request
/esb:feature "Create event board"
/esb:feature "Add FAQ feature (with file attachment)"

# MD file based
/esb:feature docs/features/feature-qna.md
/esb:feature docs/features/feature-qna.md --dry-run  # Preview
/esb:feature docs/features/feature-qna.md --admin    # Admin only
```

### /esb:entity-gen
Auto-generate CRUD from Entity

```bash
/esb:entity-gen Notice           # Notice Entity + basic CRUD
/esb:entity-gen --from-db        # Generate from DB schema
```

### /esb:commit
Commit in Conventional Commits format

```bash
/esb:commit                      # Interactive mode
/esb:commit "feat(admin): Implement FAQ"
/esb:commit --scope=shared       # When modifying multiple projects
```

**Scope rules**:
- `admin`: Only recycle-admin modified
- `front`: Only recycle-front modified
- `shared`: 2+ projects modified

### /esb:run
Run project

```bash
/esb:run admin    # http://localhost:8081
/esb:run front    # http://localhost:8080
/esb:run --all    # Run all
```

## Folder Structure

```
{workspace}/
├── docs/
│   ├── references/          # Implementation pattern references
│   │   ├── patterns/        # board-crud, file-upload, etc.
│   │   └── domains/         # Per-domain rules (manually written)
│   └── features/            # Feature request documents (manually written)
├── recycle-admin/           # Admin project
├── recycle-front/           # User project
└── recycle-api/             # API project
```

## Feature Request Document (MD Format)

Defining features in MD files enables more accurate implementation.

### Writing Example

```markdown
# Feature: FAQ

## Target
- [x] Admin
- [x] User pages

## Data Fields

| Field | Type | Required | Description |
|-------|------|:--------:|-------------|
| Question | Text 500 chars | O | |
| Answer | Long text | O | |
| Category | Text 50 chars | | |
| Order | Number | | For sorting |
| Visible | Yes/No | | |

## Additional Options

- User page access: Everyone
- User page format: Accordion
```

### Type Reference

| Expression | Meaning |
|-----------|---------|
| Text 100 chars | Short text (title, etc.) |
| Long text | Long content (body, etc.) |
| Number | Integer |
| Yes/No | Checkbox |
| Date | Date picker |
| DateTime | Date + time |
| Select(A,B,C) | Dropdown |

### Usage

```bash
/esb:feature docs/features/feature-faq.md
```

## Troubleshooting

### Command Not Recognized
```bash
# Check plugin status
/esb:status

# Re-register plugin (from plugin folder)
.\scripts\setup.ps1
```

### Server Won't Start
```bash
# Check Java version
java -version  # 17+ required

# Check port conflicts
netstat -ano | findstr :8081
```

## Reference Links

- Full commands: Plugin `docs/COMMANDS-REFERENCE.md`
- Scenario guides: Plugin `docs/SCENARIO-GUIDES.md`
- Customization: Plugin `docs/CUSTOMIZATION.md`
