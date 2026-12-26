ShopFlow Git Workflow & Commit Conventions

1. Purpose

This document defines the Git workflow, branch naming strategy, commit message conventions, and merging rules used in the ShopFlow Monorepo.

The goal is to maintain a clean, stable, and traceable development history across all project components.

2. Main Branch

- "main" is the primary branch.
- It must contain stable and tested code.
- Direct development on "main" should be avoided.
- Changes must be developed in separate branches and merged after validation.

3. Branch Naming Convention

Branches must use lowercase names and hyphens.

Prefix| Purpose| Example
"feature/"| New functionality| "feature/backend-api-foundation"
"fix/"| Bug fixes| "fix/backend-validation"
"refactor/"| Code restructuring| "refactor/backend-architecture"
"docs/"| Documentation changes| "docs/git-workflow"
"test/"| Test-related changes| "test/backend-product-tests"
"chore/"| Configuration and maintenance| "chore/update-dependencies"

Branch names should describe the task clearly.

4. Commit Message Convention

ShopFlow follows the Conventional Commits format:

"type(scope): short description"

Supported Types

Type| Description
"feat"| Introduces a new feature
"fix"| Fixes a bug
"docs"| Documentation changes
"refactor"| Code restructuring without changing intended behavior
"test"| Adds or updates tests
"chore"| Maintenance and configuration
"build"| Build system or dependency changes
"ci"| CI/CD configuration changes
"style"| Formatting changes without functional changes

Scope

The scope identifies the affected project component when applicable.

Examples: "backend", "frontend", "flutter", "database".

Examples

- "feat(backend): add product management"
- "fix(database): prevent negative inventory"
- "docs: add git workflow"
- "refactor(backend): organize application layers"
- "test(frontend): add login component tests"

Commit Rules

- Use clear, descriptive messages.
- Keep commits focused on one logical change.
- Use imperative wording in the description.
- Avoid vague messages such as "update", "changes", or "fix stuff".
- Do not commit unfinished or untested changes unless explicitly documented.

5. Development Workflow

1. Start from an updated "main" branch.
2. Create a branch for the task.
3. Implement the required changes.
4. Run relevant tests and validation checks.
5. Review the changes before committing.
6. Create focused commits.
7. Merge the completed branch into "main".
8. Verify that "main" remains stable.

6. Branch Creation and Synchronization

Example commands:

git switch main
git pull origin main
git switch -c feature/backend-api-foundation

Before merging, update the feature branch with the latest changes from "main" when necessary.

7. Merging Rules

- Merge only completed and validated work.
- Resolve conflicts carefully and retest affected components.
- Keep "main" stable after every merge.
- Pull Requests are optional for solo development but may be introduced when collaboration begins.

8. Repository Safety Rules

The following must not be committed:

- Passwords, API keys, tokens, and private credentials.
- Local environment files such as ".env" (except approved example files).
- Local machine-specific configuration.
- Build outputs and generated dependencies.
- IDE-specific files unless explicitly required by the project.

Use ".gitignore" to exclude generated and local files.

9. Jira Integration

- Branches and commits should reference the related Jira issue when practical.
- Use Jira issue keys in commit messages or branch names when useful.

Examples:

"feature/SFM-2-backend-api-foundation"

"feat(backend): establish API response structure"

10. Solo Development and Future Collaboration

ShopFlow currently follows a solo development workflow.

Pull Requests and mandatory code reviews are not required at this stage. Before merging, the developer must review the changes and run the relevant validation checks.

When additional developers join, Pull Requests, code reviews, and branch protection rules should be introduced.

11. Final Principle

Keep the Git history understandable, keep "main" stable, and make every commit represent a clear and traceable unit of work.