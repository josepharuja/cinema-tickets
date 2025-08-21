DWP Cinema Tickets — Submission Guide

This project implements the TicketService according to the DWP cinema-tickets exercise with full validations, unit tests, and coverage setup. Follow the steps below to publish this code to your public GitHub repository and send your submission email.

Prerequisites
- Git installed and configured with your GitHub account
- A public GitHub repository URL: https://github.com/josepharuja/cinema-tickets
  - If it does not exist yet, create it in GitHub first (Public, no template required).
- Java 11+ installed (project is configured for Java 21, which satisfies “Java 11 or later”).
- Maven installed (or use Maven wrapper if you add one).

Build and Test Locally
1. From the project root, run:
   mvn -q -DskipTests=false clean test

2. Optional: Generate coverage report:
   mvn -q test
   # Report: target/site/jacoco/index.html

Git: Initialize, Commit, and Push
Running these commands from the project root will publish your code to the specified repo.

Option A — Using SSH remote
- Ensure you have an SSH key added to GitHub.

  git init
  git add .
  git commit -m "DWP cinema-tickets: complete implementation with tests"
  git branch -M main
  git remote add origin git@github.com:josepharuja/cinema-tickets.git
  git push -u origin main
  git tag v1.0.0
  git push origin v1.0.0

Option B — Using HTTPS remote
- Use a Personal Access Token when prompted if your account requires it.

  git init
  git add .
  git commit -m "DWP cinema-tickets: complete implementation with tests"
  git branch -M main
  git remote add origin https://github.com/josepharuja/cinema-tickets.git
  git push -u origin main
  git tag v1.0.0
  git push origin v1.0.0

Verification After Push
- Visit https://github.com/josepharuja/cinema-tickets to verify files are present.
- Check Actions/CI if any workflow is configured (none required for this exercise).

Submission Email Template
Send email within 5 working days to Digital.EngineeringRecruitment@dwp.gov.uk
Subject: Candidate <Your Candidate Number> — Campaign <Your Campaign Number>
Body:
Hello,

Please find my submission for the cinema-tickets exercise at the following public GitHub link:
https://github.com/josepharuja/cinema-tickets

- Java version: 21 (meets “Java 11 or later”)
- Build: mvn clean test
- Notes: Implementation includes validation per business rules, unit tests, and coverage via JaCoCo (excluding thirdparty providers).

Kind regards,
<Your Name>

Notes About This Implementation
- TicketServiceImpl orchestrates validation, payment, and seat reservation.
- TicketValidator enforces:
  - Account ID > 0
  - Non-null, non-empty requests; no null elements
  - Total tickets > 0 and ≤ 25
  - Child/Infant require at least one Adult
  - No duplicate ticket types per purchase
  - Aggregates business-rule errors; short-circuits on structural errors
- TicketTypeRequest is immutable and validates constructor args (type non-null, quantity ≥ 0).
- Tests: src/test/java/uk/gov/dwp/uc/pairtest

If you need to change the version tag
- Edit <version> in pom.xml and push another tag (e.g., v1.0.1).

Troubleshooting
- If push is rejected due to existing history, either:
  - Pull and merge if appropriate; or
  - Force push (only if you intend to replace history): git push -u origin main --force-with-lease
- Ensure the remote URL matches exactly the target repo.



Fix: "src refspec main does not match any"
This error means Git can’t find a local branch named `main` to push, usually because there have been no commits yet, or your current branch is named something else (e.g., `master`). Use the steps below from the project root.

Case A — No commits yet (most common)
1) Initialize repository and make the first commit
   git init
   git add .
   git commit -m "Initial commit: DWP cinema-tickets solution"

2) Rename current branch to main and push
   git branch -M main
   git remote add origin https://github.com/josepharuja/cinema-tickets.git
   git push -u origin main

Case B — You already have commits, but the branch isn’t named main
1) Check current branch
   git branch --show-current

2) Rename it to main and push
   git branch -M main
   git remote add origin https://github.com/josepharuja/cinema-tickets.git  # if not set yet
   git push -u origin main

Case C — Remote already set but still failing
- Verify the remote URL:
   git remote -v
- Ensure it exactly matches:
   https://github.com/josepharuja/cinema-tickets.git
- Then push:
   git push -u origin main

Case D — Repo already exists remotely with different history
- If you intend to replace remote history (be cautious):
   git push -u origin main --force-with-lease

Quick sanity checks
- Confirm you’re in the correct folder (should contain pom.xml and src/):
   ls
- Confirm there’s at least one commit:
   git log --oneline
- If not a git repo, you’ll see an error. Run `git init` then follow Case A.

Clean up tracked build/IDE files (if already added)
If you previously added build artifacts or IDE files to Git, untrack them before pushing for a clean repository history.

Run from the project root:
  git rm -r --cached target .idea
  git rm -r --cached target/site target/surefire-reports || true
  git commit -m "Clean: untrack build artifacts and IDE files"

Then proceed with the push steps below (SSH or HTTPS options). If you see “pathspec did not match any files,” it just means those paths weren’t tracked — you can ignore the message.
