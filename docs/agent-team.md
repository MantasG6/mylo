# The agent team

Six Claude Code agents that take a GitHub issue from idea to pull request. You talk to the Planner, and the others work behind it.

| Agent | Does | Effort |
| --- | --- | --- |
| `planner` | Asks you about the main decisions, plans, files issues, opens the pull request | high |
| `designer` | Decides how it is built and answers the other agents | high |
| `backend-developer` | Writes and pushes the backend | medium |
| `frontend-developer` | Writes and pushes the frontend | medium |
| `backend-reviewer` | Reviews the backend and sends findings back | high |
| `frontend-reviewer` | Reviews the frontend and sends findings back | high |

## Set up once

1. Install or update [Claude Code](https://code.claude.com/docs/en/setup), and sign in to the GitHub CLI with `gh auth login`.
2. Check that `claude plugin list` shows `mattpocock-skills`, which has the grilling skills. If not, run `claude plugin install mattpocock-skills`.
3. For backend work, have Java 25 installed and Docker running.

## Run it

From the root of the repository:

```bash
claude --agent planner
```

Accept the prompt to trust the folder the first time. Then name an issue, such as `Work on issue 10`, or describe an idea. The Planner asks its questions, shows you the plan, and either files an issue or has the team build it.

Agents work in `.claude/worktrees/`, so your own checkout stays as it is. You merge the pull request.

## Watch it

The agents are listed below the prompt.

- **Up and Down, then Enter:** open an agent to see its work live. You can type to it there too.
- **Escape:** while you are viewing an agent, this interrupts what it is doing.
- **`x`:** stop the selected agent.
- **Ctrl+T:** show the shared task list, if your model has one.

Rows hide when every agent is idle and come back when one starts again.

To see all agents side by side, run `claude --agent planner --teammate-mode auto` inside tmux or iTerm2. Claude Code documents the effort levels only for the single-terminal view, so they may not apply there.

## Good to know

- Agent teams are [experimental](https://code.claude.com/docs/en/agent-teams), and use far more tokens than one session. Small fixes are cheaper in a normal `claude` session.
- The team lives as long as the Planner's session. If you exit, the agents stop, but pushed work is safe. Start again and tell the Planner to continue the issue.
- `.claude/settings.json` lets agents test, commit and push `issue-*` branches without asking. Merging, force-pushing and pushing to `main` always ask you. Other permission prompts, from any agent, appear in the Planner's terminal.
- Those settings apply to every Claude Code session in this repository. They also turn on agent teams, so a normal session may start teammates too.

## Change it

Each agent is a file in [`.claude/agents/`](../.claude/agents), and the rules they share are in [`.claude/team.md`](../.claude/team.md). To add an agent, add a file there, then say in `team.md` who it talks to and which files it owns, and in `planner.md` when to start it.
