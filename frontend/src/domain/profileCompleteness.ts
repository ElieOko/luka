import type { UserProfile } from '@/domain/models'

export const HATCH_THRESHOLD = 60

export function profileChecks(profile: UserProfile | null | undefined): { label: string; done: boolean }[] {
  const learner = profile?.accountKind === 'learner'
  const checks = [
    { label: 'Nom', done: Boolean(profile?.displayName) },
    { label: 'Ville', done: Boolean(profile?.cityName) },
    { label: 'Métier', done: Boolean(profile?.profession || profile?.tradeTitle) },
    { label: 'E-mail', done: Boolean(profile?.email.includes('@')) },
  ]
  if (!learner) checks.push({ label: 'CV', done: Boolean(profile?.cvFileName) })
  return checks
}

export function profilePercent(profile: UserProfile | null | undefined): number {
  if (profile?.profileCompleted) return 100
  const checks = profileChecks(profile)
  if (!checks.length) return 0
  return Math.round((checks.filter((item) => item.done).length / checks.length) * 100)
}

export function canHatchPercent(percent: number): boolean {
  return percent >= HATCH_THRESHOLD
}

export function canHatchProfile(profile: UserProfile | null | undefined): boolean {
  return canHatchPercent(profilePercent(profile))
}
