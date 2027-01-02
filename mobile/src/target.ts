// How a Goal's Target, Unit and Period are worded.
import type { Goal, TargetPeriod } from './api'
import { formatAmount } from './units'

/** Per Period: its name in the Goal form, and how it follows a Target. */
export const PERIODS: Record<TargetPeriod, { name: string; suffix: string }> = {
  NONE: { name: 'Not set', suffix: '' },
  DAY: { name: 'Day', suffix: ' a day' },
  WEEK: { name: 'Week', suffix: ' a week' },
  MONTH: { name: 'Month', suffix: ' a month' },
  YEAR: { name: 'Year', suffix: ' a year' },
  LIFETIME: { name: 'Lifetime', suffix: ' in total' },
}

/** "20 pages a week" */
export const targetText = (goal: Goal) => formatAmount(goal.target, goal.targetUnit) + PERIODS[goal.targetPeriod].suffix
