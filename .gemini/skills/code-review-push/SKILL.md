---
name: code-review-push
description: >-
  Review pending code changes, segregate modified and untracked files into logical
  groups, and commit them with meaningful messages to the local Git repository only
  (without pushing to any remote). Use when the user asks to review changes and
  commit locally or "push to local repo".
---

# Code Review & Local Commit Workflow

Review all pending workspace changes, verify code quality and build health, segregate files by logical concern, and commit them strictly to the **local Git repository**.

> **Important — Local Repository Only:** Do **NOT** run `git push` to any remote repository (such as `origin` or GitHub). All changes must only be committed to the local branch (`git commit`), unless the user explicitly asks to push to a remote.

---

## Steps

### 1. Inspect Pending Changes
1. Run `git status` and `git diff` to inspect all modified, deleted, and untracked files.
2. Check for files that must **never** be committed:
   - Secrets or local config (`.env`, `.env.*`, `application-local.*`)
   - Build outputs, logs, or crash dumps (`target/`, `*.log`, `hs_err_pid*`, `replay_pid*`)
   - Unrelated IDE noise (`.idea/`, `.vscode/`) unless explicitly requested.

### 2. Review Code & Verify Build
1. Review every changed and newly added file for:
   - Correctness, edge cases, and null/input validation
   - Clean layering and package alignment (e.g., `com.bookstore.catalog` structure in `.gemini/GEMINI.md`)
   - Database safety (`ddl-auto: validate` requires Flyway migrations for any schema change)
   - Up-to-date repository context (update `.gemini/GEMINI.md` if architecture, endpoints, packages, or conventions changed).
2. Fix any defects, dead code, or formatting issues before committing.
3. Run verification checks matching the project rules:
   - Always verify formatting and compilation:
     ```powershell
     .\mvnw.cmd -B spotless:check test-compile -pl catalog-service -am
     ```
   - Run relevant unit/slice tests (or full `.\mvnw.cmd -B verify -pl catalog-service -am` when Docker is running for Testcontainers).

### 3. Segregate Files by Logical Concern
Do **not** lump unrelated changes into a single `git add .` commit. Group files cleanly into separate commits such as:
- **Refactors / package moves** (e.g., moving classes between packages)
- **Database migrations** (`src/main/resources/db/migration/*.sql`)
- **Domain & service layer** (`entity`, `dto`, `repository`, `service`)
- **Web / API layer** (`controllers`, exception handlers)
- **Tests** (unit, `@WebMvcTest`, and integration tests)
- **Build / CI / deployment** (`pom.xml`, `.github/workflows/`, `deployment/`)
- **Docs & AI context** (`README.md`, `.gemini/GEMINI.md`, `.gemini/skills/`)

### 4. Commit Each Group with Meaningful Messages
For each logical group:
1. Stage only the files belonging to that group:
   ```powershell
   git add -- <file1> <file2> ...
   ```
   (For renames/deletes, stage both the deleted path and the new path together so Git records the rename cleanly.)
2. Inspect the staged diff before committing:
   ```powershell
   git diff --cached --stat
   ```
3. Commit with a clear, meaningful, imperative message describing **what** changed and **why** (e.g., `feat(catalog): add paginated GET /api/products endpoint`, `refactor(catalog): align package structure under com.bookstore.catalog`, `docs(gemini): update repository context and add code-review-push skill`):
   ```powershell
   git commit -m "<type>(<scope>): <concise summary>"
   ```

### 5. Final Verification (Local Only)
1. Run `git status` to confirm no unintended modified files remain unstaged.
2. Run `git log -n 10 --stat` to verify commit segregation, clean file groupings, and meaningful messages on the local branch.
3. Confirm again that **no remote `git push`** was executed.
