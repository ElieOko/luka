export type CohesionLevel = 'STRONG' | 'GROWING' | 'WEAK'

export function cohesionLevel(score: number): { level: CohesionLevel; label: string; opportunity: string } {
  if (score >= 72) {
    return {
      level: 'STRONG',
      label: 'Bonne cohésion',
      opportunity: 'Opportunité : lancer un binôme ou un projet pilote cette semaine.',
    }
  }
  if (score >= 48) {
    return {
      level: 'GROWING',
      label: 'Relation à renforcer',
      opportunity: 'Complétez un maillon (ville, métier, preuve) puis reconnectez.',
    }
  }
  return {
    level: 'WEAK',
    label: 'À structurer',
    opportunity: 'Un échange court d’abord, puis une collaboration cadrée.',
  }
}