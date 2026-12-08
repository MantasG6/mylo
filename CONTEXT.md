# Mylo

Mylo is an accountability environment: a user sets Goals, logs Progress against them day by day, and arranges what they want to see in Workspaces.

## Language

### People

**User**:
A person who signs in to Mylo. Every Workspace, Widget, Goal and Progress belongs to exactly one User, and only that User can see or change it.
_Avoid_: Account, member, owner

### Arrangement

**Workspace**:
A named board the user arranges to show the things they want to be held accountable for.
_Avoid_: Board, dashboard, page

**Widget**:
A single tile at a Position in exactly one Workspace, showing at most one piece of Widget Content.
_Avoid_: Card, tile, panel

**Widget Content**:
The domain object a Widget shows — currently always a Goal. The same Goal may be the Widget Content of several Widgets, even within one Workspace.
_Avoid_: Data, payload

**Empty Widget**:
A Widget whose Widget Content was deleted. It stays in its Workspace so the user can reuse it by giving it new Widget Content; a Widget is never created empty.
_Avoid_: Broken widget, orphan widget

**Position**:
A Widget's slot in its Workspace: a whole number above zero, unique within that Workspace.
_Avoid_: Order, index, slot

### Tracking

**Goal**:
Something the user wants to achieve, named by them and measured against a Target.
_Avoid_: Objective, habit, task

**Target**:
The amount a Goal aims for. Its unit and time span are whatever the user decides — money, hours, a weekly count, a lifetime total; Mylo does not interpret it.
_Avoid_: Annual target, quota, limit

**Progress**:
The amount logged towards one Goal on one Effective Date. A Goal has at most one Progress per Effective Date; logging again replaces the amount, and a day with nothing logged has an amount of zero.
_Avoid_: Entry, log, record, progress row

**Effective Date**:
The calendar day a Progress amount counts towards — never a future day.
_Avoid_: Date, day, timestamp
