# Git and GitHub Workflow

This document defines the branch, commit and pull-request policy used for the Online Shop project.
It follows the course requirement: `main`, `develop`, a personal branch per member, and feature
branches created from the personal branch.

---

## 1. Repository

- Remote: `https://github.com/MahdiRamezankhani/online-shop`
- Visibility: private (can be changed before submission)
- Initial commit: `init: import phase 1 online shop project`
- Local `origin` is configured; `main`, `develop` and `feature/solid-refactoring` are tracked.

---

## 2. Branch model

```text
main                    stable, graded version (only merged from develop)
 └── develop            integration branch for member branches
      ├── member-1      personal branch (Mahdi Ramezankhani)
      │    ├── feature/domain-model-docs
      │    ├── feature/diagram-completeness
      │    └── feature/test-hardening
      └── member-2      personal branch (second member, if the team has one)
           └── feature/...
```

Rules:

1. `main` contains only verified, working versions. Nothing is committed directly to `main`.
2. `develop` is the integration branch. Feature branches never merge directly into `develop`.
3. Each member owns exactly one personal branch created from `develop`.
4. Each feature/task starts from its owner's personal branch and is merged back into that personal
   branch through a Pull Request.
5. When a member's work is complete, a Pull Request from the personal branch to `develop` is
   reviewed by the other member and merged.
6. After final verification, `develop` is merged into `main`.

### Solo-work adaptation

The project owner is currently working alone. The honest setup is therefore:

- `member-1` is the real personal branch of Mahdi Ramezankhani.
- A second personal branch and a real cross-review by a second person cannot be fabricated.
- If a teammate is added, create `member-2` from `develop` and assign them the review role; the
  existing history remains valid.

---

## 3. Commit policy

Format:

```text
<type>: <short summary>

[optional body: why/how]

[optional footer: issue references, notes]
```

Allowed types: `init`, `feat`, `fix`, `style`, `refactor`, `docs`, `chore`.

Rules:

- English, imperative mood, at most 72 characters in the summary.
- One logical change per commit; do not commit the whole project at once.
- Do not commit build output (`target/`), IDE files or OS metadata.
- Reference the affected layer or feature in the body when it is not obvious.

Examples used in this repository:

```text
init: import phase 1 online shop project
refactor: extract repositories and security abstractions
refactor: split product services and add specifications
docs: add class and object diagrams
test: cover refactored services and gateway abstraction
docs: add phase 2 design report and UML diagrams
```

---

## 4. Pull-request flow

1. Create the feature branch from the personal branch:

   ```bash
   git switch member-1
   git pull --ff-only origin member-1
   git switch -c feature/<short-name>
   ```

2. Implement and commit in small logical steps.
3. Push the feature branch and open a PR **into the personal branch**:

   ```bash
   git push -u origin feature/<short-name>
   gh pr create --base member-1 --head feature/<short-name> \
     --title "<type>: <summary>" --body "<what/why/testing>"
   ```

4. Review, then merge the PR (squash or merge commit, consistently).
5. When the personal branch is complete, open a PR from `member-1` into `develop`.
6. The second member reviews and approves; merge.
7. After a final green build/test run, open a PR from `develop` into `main` and merge.
8. Tag or note the final version if the course requires it.

PR description checklist:

- What changed and why.
- Which requirement/story it addresses.
- How it was verified (`mvn clean test`, CLI smoke run).
- Any known limitation or follow-up.

---

## 5. Safety rules

- Never force-push a shared branch.
- Never delete remote branches without the owner's approval.
- Never rewrite published history.
- Inspect `git status` before staging.
- Keep the two course reference PDFs in `docs/` only if the team intends to redistribute them;
  otherwise they can stay untracked. They are not project deliverables.

---

## 6. Final status

The workflow has been executed on GitHub:

| Step | Result |
| :--- | :--- |
| Personal branch | `member-1` created from `develop` and pushed |
| Feature branch | `feature/domain-model-and-qa` created from `member-1` |
| Feature → personal | PR #1 merged |
| Personal → develop | PR #2 merged |
| Develop → main | PR #3 merged |
| Final branch | `main` contains the verified release |
| Verification | `mvn clean test` 36/36; `mvn package` success; packaged JAR smoke run |

The feature branch is intentionally retained for history. The working tree is clean except for the
two untracked course reference PDFs (`docs/clean-code.pdf`, `docs/java-code-conventions.pdf`),
which are not project deliverables.

Reproduce the verification from a clean checkout:

```bash
git switch main
git pull --ff-only origin main
mvn clean test
mvn clean package
java -jar target/online-shop-1.0-SNAPSHOT.jar
```
