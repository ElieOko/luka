import { bootstrapStackedChains, nodesToPeople } from '@/domain/valuechain/lukaSeed'
import { members, relationKey, type VcPerson } from '@/domain/valuechain/model'
import { CHAIN_ROLE_META, seedNetwork } from '@/domain/valueChain'

const DEMO_IDS = ['amina', 'jeanluc', 'patrick', 'grace', 'mireille', 'nadia'] as const

export function demoPeople(): Record<string, VcPerson> {
  const all = nodesToPeople()
  const out: Record<string, VcPerson> = {}
  for (const id of DEMO_IDS) if (all[id]) out[id] = all[id]!
  return out
}

export function demoNetworkPeople(): VcPerson[] {
  const map = demoPeople()
  return DEMO_IDS.map((id) => map[id]).filter(Boolean) as VcPerson[]
}

export function demoRoles(): Record<string, string> {
  const chains = bootstrapStackedChains()
  const m = members(chains)
  const roles = Object.fromEntries(m.map((x) => [x.personId, x.label]))
  for (const id of DEMO_IDS) {
    if (!roles[id]) {
      const node = seedNetwork().find((n) => n.id === id)
      if (node) roles[id] = CHAIN_ROLE_META[node.chainRole].title
    }
  }
  return roles
}

export function demoRecommendedRelations(): Set<string> {
  const ids = [...DEMO_IDS]
  const out = new Set<string>()
  for (let i = 0; i < ids.length - 1; i++) out.add(relationKey(ids[i]!, ids[i + 1]!))
  out.add(relationKey('amina', 'grace'))
  out.add(relationKey('jeanluc', 'mireille'))
  out.add(relationKey('patrick', 'nadia'))
  return out
}

export function demoActiveRelations(): Set<string> {
  const out = new Set<string>()
  for (let i = 0; i < 5; i++) out.add(relationKey(DEMO_IDS[i]!, DEMO_IDS[i + 1]!))
  return out
}