// How a Goal's Target, Unit and Period are worded.
import type { Goal, TargetPeriod } from './api'

/** Per Period: its name in the Goal form, how it follows a Target, and what a tile calls the amount so far. */
export const PERIODS: Record<TargetPeriod, { name: string; suffix: string; soFar: string }> = {
  NONE: { name: 'Not set', suffix: '', soFar: 'Today' },
  DAY: { name: 'Day', suffix: ' a day', soFar: 'Today' },
  WEEK: { name: 'Week', suffix: ' a week', soFar: 'This week' },
  MONTH: { name: 'Month', suffix: ' a month', soFar: 'This month' },
  YEAR: { name: 'Year', suffix: ' a year', soFar: 'This year' },
  LIFETIME: { name: 'Lifetime', suffix: ' in total', soFar: 'So far' },
}

/** "20 pages" */
export const targetAmount = (goal: Goal) => goal.targetUnit ? `${goal.target} ${goal.targetUnit}` : String(goal.target)

/** "20 pages a week" */
export const targetText = (goal: Goal) => targetAmount(goal) + PERIODS[goal.targetPeriod].suffix
