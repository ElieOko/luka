import { CHAIN_ROLE_META, isHatchable, seedNetwork, type ChainRole, type NetworkNode } from '@/domain/valueChain'

export function initials(name: string): string {
  const parts = name.trim().split(/\s+/)
  if (parts.length >= 2) return (parts[0]![0]! + parts[1]![0]!).toUpperCase()
  return name.slice(0, 2).toUpperCase()
}

export type NetworkCluster = {
  id: string
  title: string
  description: string
  tag: string
  members: NetworkNode[]
}

const clusterDefs: { id: string; title: string; description: string; tag: string; ids: string[] }[] = [
  {
    id: 'mining',
    title: 'Chaîne minière · Lualaba',
    description: 'Source, flux portuaire et gouvernance autour de l’extraction.',
    tag: 'Terrain',
    ids: ['amina', 'patrick', 'herve', 'grace'],
  },
  {
    id: 'kin',
    title: 'Réseau métropole Kinshasa',
    description: 'Finance, logistique et recrutement — le cœur administratif et économique.',
    tag: 'Populaire',
    ids: ['grace', 'patrick', 'sarah', 'david'],
  },
  {
    id: 'diaspora',
    title: 'Pont diaspora ↔ RDC',
    description: 'Logiciel, marketing et droit pour exporter la valeur congolaise.',
    tag: 'Diaspora',
    ids: ['jeanluc', 'mireille', 'nadia', 'amina'],
  },
  {
    id: 'agri',
    title: 'Agriculture & marché',
    description: 'De la source agricole à la demande — maillons en formation.',
    tag: 'Émergent',
    ids: ['olivier', 'mireille', 'herve', 'sarah'],
  },
]

export function networkClusters(): NetworkCluster[] {
  const all = seedNetwork()
  const byId = Object.fromEntries(all.map((n) => [n.id, n]))
  return clusterDefs.map((c) => ({
    id: c.id,
    title: c.title,
    description: c.description,
    tag: c.tag,
    members: c.ids.map((id) => byId[id]!).filter(Boolean),
  }))
}

export function showcaseNodes(limit = 9): NetworkNode[] {
  return seedNetwork()
    .slice()
    .sort((a, b) => Number(isHatchable(b)) - Number(isHatchable(a)) || b.completenessPercent - a.completenessPercent)
    .slice(0, limit)
}

export function nodesByRole(): Record<ChainRole, NetworkNode[]> {
  const out = {} as Record<ChainRole, NetworkNode[]>
  for (const node of seedNetwork()) {
    ;(out[node.chainRole] ??= []).push(node)
  }
  return out
}

export function roleLabel(role: ChainRole): string {
  return CHAIN_ROLE_META[role].title
}