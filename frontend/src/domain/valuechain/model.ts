export const FIELDS = [
  ['tiktok', 'TikTok'],
  ['whatsapp', 'WhatsApp'],
  ['email', 'E-mail'],
] as const

export type FieldKey = (typeof FIELDS)[number][0]

export const VIEWERS = {
  owner: 'Mon profil',
  same: 'Membre de ma zone',
  other: "Membre d'une autre zone",
} as const

export type ViewerKey = keyof typeof VIEWERS

export type LinkStatus = 'suggested' | 'requested' | 'confirmed'

export interface VcPerson {
  id: string
  name: string
  zone: string
  contacts: Partial<Record<FieldKey, string>>
  shared: FieldKey[]
  roleHint?: string
  knowsHow?: string
}

export interface ChainLink {
  id: string
  label: string
  personId: string | null
  status: LinkStatus
}

export interface StackedChain {
  id: string
  name: string
  links: ChainLink[]
}

export const initials = (name: string) => name.slice(0, 2).toUpperCase()

export const relationKey = (a: string, b: string) => [a, b].sort().join('|')

export const isCovered = (link: ChainLink) => !!link.personId && link.status === 'confirmed'

export function coverage(chains: StackedChain[]) {
  const all = chains.flatMap((c) => c.links)
  return all.length ? all.filter(isCovered).length / all.length : 0
}

const patchLink = (chains: StackedChain[], chainId: string, linkId: string, patch: Partial<ChainLink>) =>
  chains.map((c) =>
    c.id !== chainId ? c : { ...c, links: c.links.map((l) => (l.id === linkId ? { ...l, ...patch } : l)) },
  )

export const join = (chains: StackedChain[], chainId: string, linkId: string, personId: string) =>
  patchLink(chains, chainId, linkId, { personId, status: 'confirmed' })

export const leave = (chains: StackedChain[], chainId: string, linkId: string) =>
  patchLink(chains, chainId, linkId, { personId: null, status: 'suggested' })

export function members(chains: StackedChain[]) {
  const seen = new Set<string>()
  const out: { personId: string; label: string }[] = []
  for (const c of chains)
    for (const l of c.links)
      if (isCovered(l) && l.personId && !seen.has(l.personId)) {
        seen.add(l.personId)
        out.push({ personId: l.personId, label: l.label })
      }
  return out
}

export function visibleFields(person: VcPerson, viewer: ViewerKey) {
  if (viewer === 'owner') return { ...person.contacts }
  if (viewer === 'other') return {}
  return Object.fromEntries(Object.entries(person.contacts).filter(([k]) => person.shared.includes(k as FieldKey)))
}