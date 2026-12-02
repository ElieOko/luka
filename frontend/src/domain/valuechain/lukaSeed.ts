import type { UserProfile } from '@/domain/models'
import { CHAIN_ROLE_META, isHatchable, seedNetwork, type ChainRole } from '@/domain/valueChain'
import { canHatchPercent } from '@/domain/profileCompleteness'
import type { ChainLink, StackedChain, VcPerson } from '@/domain/valuechain/model'

const LINKS: { role: ChainRole; label: string }[] = [
  { role: 'SOURCE', label: 'Matières & ressources' },
  { role: 'CRAFT', label: 'Savoir-faire' },
  { role: 'FLOW', label: 'Flux & logistique' },
  { role: 'MARKET', label: 'Marché & demande' },
  { role: 'STEWARD', label: 'Gouvernance' },
  { role: 'CRAFT', label: 'Outils numériques' },
]

export function bootstrapStackedChains() {
  const nodes = seedNetwork()
  const byRole = nodes.reduce<Partial<Record<ChainRole, typeof nodes>>>((acc, n) => {
    ;(acc[n.chainRole] ??= []).push(n)
    return acc
  }, {})
  const craftPool = (byRole.CRAFT ?? []).filter(isHatchable)
  const links: ChainLink[] = LINKS.map((item, i) => {
    let holder = byRole[item.role]?.find(isHatchable)
    if (item.role === 'CRAFT' && item.label.includes('numérique')) holder = craftPool[1] ?? craftPool[0]
    return {
      id: `l${i}`,
      label: item.label,
      personId: holder?.id ?? null,
      status: holder ? 'confirmed' : 'suggested',
    }
  })
  return [{ id: 'rdc', name: 'Chaîne de valeur RDC', links }] satisfies StackedChain[]
}

export function nodesToPeople() {
  const nodes = seedNetwork()
  const out: Record<string, VcPerson> = {}
  for (const node of nodes) {
    const fn = node.displayName.split(' ')[0]?.toLowerCase() ?? 'profil'
    out[node.id] = {
      id: node.id,
      name: node.displayName,
      zone: node.city,
      contacts: { email: `${fn}@luka.cd` },
      shared: isHatchable(node) ? ['email'] : [],
      roleHint: CHAIN_ROLE_META[node.chainRole].title,
      knowsHow: node.knowsHow,
    }
  }
  return out
}

export function meFromProfile(profile: UserProfile | null) {
  const email = profile?.email?.trim()
  return {
    id: 'me',
    name: profile?.displayName?.trim() || 'Moi',
    zone: profile?.cityName?.trim() || 'RDC',
    contacts: email ? { email } : {},
    shared: email ? (['email'] as const) : [],
    roleHint: profile?.profession?.title ?? 'Profil',
    knowsHow: 'Complète ton profil pour rejoindre un maillon de la chaîne.',
  } satisfies VcPerson
}

export function viewerFor(profile: UserProfile | null, person: VcPerson) {
  if (person.id === 'me') return 'owner' as const
  const myCity = profile?.cityName?.trim().toLowerCase()
  const theirCity = person.zone.trim().toLowerCase()
  return myCity && myCity === theirCity ? ('same' as const) : ('other' as const)
}

export async function discoverExtra(already: string[]): Promise<StackedChain | null> {
  if (already.includes('diaspora')) return null
  const diaspora = seedNetwork().filter((n) => n.diaspora && isHatchable(n))
  const labels = ['Repérage diaspora', 'Mentorat', 'Contrat', 'Transfert', 'Suivi terrain', 'Impact']
  return {
    id: 'diaspora',
    name: 'Pont diaspora ↔ RDC',
    links: labels.map((label, i) => {
      const holder = diaspora[i]
      return {
        id: `d${i}`,
        label,
        personId: holder?.id ?? null,
        status: holder ? 'confirmed' : 'suggested',
      }
    }),
  }
}

export const HATCH_THRESHOLD_CHAIN = 0.6

export function canJoinChain(ownPercent: number) {
  return canHatchPercent(ownPercent)
}