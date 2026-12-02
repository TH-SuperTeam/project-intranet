import type { Program } from "../school/Program.ts"
import type { ScheduleOverride } from "./ScheduleOverride.ts"
import type { SchoolClass } from "../school/SchoolClass.ts"
import type { WeeklySchedule } from "./WeeklySchedule.ts"

export type ScheduleView = "day" | "week" | "list"

export type DisplayLesson = {
  schedule: WeeklySchedule
  classroomId: number
  classroomName: string
  startTime: string
  endTime: string
  overrideType?: ScheduleOverride["overrideType"]
}

export type EducationScheduleGroup = {
  program: Program
  classes: {
    schoolClass: SchoolClass
    schedules: WeeklySchedule[]
  }[]
}
