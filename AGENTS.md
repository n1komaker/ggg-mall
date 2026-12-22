# ggg-mall Workspace Guidelines

## Git Commit & Push Policy
- **Do NOT commit and push to GitHub on every small edit.**
- Keep local changes uncommitted in the working tree until the **cumulative diff size (insertions + deletions across uncommitted changes) exceeds 200 lines**, or the user explicitly asks to commit/push.
- Check cumulative diff size with `git diff --shortstat` (plus any untracked files' line counts) before deciding whether to commit and push.
- When pushing to GitHub (`origin/main`), use proxy `http://127.0.0.1:10081` (`git -c http.proxy=http://127.0.0.1:10081 push origin main`) and never commit `**/application-local.yml` secrets.

## Communication & Style
- Whenever modifying code, briefly list the modified files and explain how/why the change works (for learning).
- Preserve the distributed microservices architecture and the classic g商城 `#e1251b` modern e-commerce aesthetic.
