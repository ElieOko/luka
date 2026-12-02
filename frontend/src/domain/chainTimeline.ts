import type { ChainRole } from '@/domain/valueChain'

export interface ChainTimelineEvent {
  id: string
  title: string
  detail: string
  role: ChainRole
}

const CORE: ChainTimelineEvent[] = [
  { id: 'e1', title: 'Profil prêt', detail: 'Œuf à 60 %', role: 'STEWARD' },
  { id: 'e2', title: 'Source · Kolwezi', detail: 'Géologie & HSE', role: 'SOURCE' },
  { id: 'e3', title: 'Flux · Kinshasa', detail: 'Douane & last-mile', role: 'FLOW' },
  { id: 'e4', title: 'Savoir-faire', detail: 'Atelier & SNEL', role: 'CRAFT' },
  { id: 'e5', title: 'Marché diaspora', detail: 'Export & marque', role: 'MARKET' },
  { id: 'e6', title: 'Garde juridique', detail: 'Contrats OHADA', role: 'STEWARD' },
  { id: 'e7', title: 'Orientation MIT', detail: 'Filière & premier emploi', role: 'STEWARD' },
  { id: 'e8', title: 'Pont Matadi', detail: 'Corridor portuaire', role: 'FLOW' },
]

export function infiniteTimeline(rounds = 6): ChainTimelineEvent[] {
  return Array.from({ length: rounds }, (_, round) =>
    CORE.map((event) => ({ ...event, id: `${event.id}-${round}` })),
  ).flat()
}