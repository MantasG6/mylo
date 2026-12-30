# The agent team

Six Claude Code agents that take GitHub issues from idea to pull request. They work through the backlog in cloud sessions on a schedule, and you merge the results.

| Agent | Does | Effort |
| --- | --- | --- |
| `planner` | Picks issues, plans, brings you questions, opens pull requests | high |
| `designer` | Decides how it is built and answers the other agents | high |
| `backend-developer` | Writes and pushes the backend | medium |
| `frontend-developer` | Writes and pushes the frontend | medium |
| `backend-reviewer` | Reviews the backend and sends findings back | high |
| `frontend-reviewer` | Reviews the frontend and sends findings back | high |

## How the backlog runs work

A [scheduled task](https://claude.ai/code/routines) starts a fresh cloud session. Each run works through the backlog in this order: fix team pull requests that need work, continue an issue that was cut off, then take new issues one after another. It ends when every remaining issue needs you. The rules are in [`.claude/backlog-run.md`](../.claude/backlog-run.md).

- **Which issues:** open issues written by you. Bugs come first, then the oldest. Issues from other people are left alone, because the repository is public and an issue could carry instructions for the agents.
- **Usage limits:** if your Claude usage limit is reached, runs fail or are rejected until it resets, and a later run continues from what was pushed. If you have [usage credits](https://claude.ai/settings/usage) turned on, runs can carry on using paid credits instead.
- **Merging:** always yours. `.claude/settings.json` blocks merging, force-pushing and pushing to `main`, for every Claude Code session that uses the repository's settings.

## What you do

1. **Merge** pull requests from branches named `claude/issue-*`. If one builds on another, its description starts by naming the one to merge first. "Decisions to check" in the description lists choices the team made for you. To ask for a change, comment on the pull request and the next run handles it.
2. **Answer questions**, which should be rare: the Designer decides everything except the direction of the project and things only you can supply. They are on issues labelled [`needs-decision`](https://github.com/MantasG6/mylo/labels/needs-decision). The Planner comments with numbered questions and a recommended answer for each. Reply on the issue; "go with your recommendations" is enough. The team keeps working on everything else meanwhile.

To be grilled on a bigger idea instead, start a [cloud session](https://claude.ai/code) on this repository and say: `Read .claude/agents/planner.md and act as the Planner. I want to plan ...`

## Watch it

Each run opens its own thread in the Mylo project on [claude.ai/code](https://claude.ai/code), where you can follow its checklist and write to the Planner. A run that finds nothing to do closes its thread by itself. You can pause the runs, or look up old ones, in your [scheduled tasks](https://claude.ai/code/routines).

## Run it on your own computer

With [Claude Code](https://code.claude.com/docs/en/setup), Java 25 and Docker:

```bash
CLAUDE_CODE_EXPERIMENTAL_AGENT_TEAMS=1 claude --agent planner
```

This uses [agent teams](https://code.claude.com/docs/en/agent-teams), which are experimental. The agents message each other directly and are listed below the prompt, where Up, Down and Enter open one to watch. In the cloud, where that isn't available, the Planner carries messages between them.

The Planner needs the `mattpocock-skills` plugin for its grilling. If `claude plugin list` does not show it, run `claude plugin install mattpocock-skills`.

## Change it

Each agent is a file in [`.claude/agents/`](../.claude/agents), and the rules they share are in [`.claude/team.md`](../.claude/team.md). To add an agent, add a file there, then say in `team.md` who it talks to and which files it owns, and in `planner.md` when to start it.
