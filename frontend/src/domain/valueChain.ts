import { professionById } from '@/data/professions'
import type { Profession, UserProfile } from '@/domain/models'
import { cityCoordinates } from '@/domain/chainGeo'
import { canHatchPercent } from '@/domain/profileCompleteness'

export type ChainRole = 'SOURCE' | 'CRAFT' | 'FLOW' | 'MARKET' | 'STEWARD'
export type EggTone = 'CREAM' | 'BLUSH' | 'GOLD' | 'WINE' | 'IVORY' | 'SPECKLED'

export const CHAIN_ROLE_META: Record<ChainRole, { title: string; verb: string }> = {
  SOURCE: { title: 'Source', verb: 'produit la matière' },
  CRAFT: { title: 'Savoir-faire', verb: 'transforme' },
  FLOW: { title: 'Flux', verb: 'fait circuler' },
  MARKET: { title: 'Marché', verb: 'ouvre la demande' },
  STEWARD: { title: 'Garde', verb: 'sécurise la chaîne' },
}

const ROLE_ORDER: ChainRole[] = ['SOURCE', 'CRAFT', 'FLOW', 'MARKET', 'STEWARD']

export interface NetworkNode {
  id: string
  displayName: string
  city: string
  placeLabel: string
  diaspora: boolean
  profession: Profession
  skills: string[]
  knowsHow: string
  completenessPercent: number
  chainRole: ChainRole
  eggTone: EggTone
  x: number
  y: number
  latitude: number
  longitude: number
}

export interface NetworkMatch {
  node: NetworkNode
  score: number
  reason: string
}

export function firstNameOf(name: string): string {
  return name.split(' ')[0] || name
}

export function isHatchable(node: NetworkNode): boolean {
  return canHatchPercent(node.completenessPercent)
}

export function roleFor(profession: Profession): ChainRole {
  switch (profession.id) {
    case 'mining':
    case 'agriculture':
    case 'energy':
    case 'environment':
      return 'SOURCE'
    case 'mechanics':
    case 'electricity':
    case 'software':
    case 'civil':
    case 'plumbing':
    case 'design':
    case 'security':
    case 'data':
      return 'CRAFT'
    case 'logistics':
    case 'transport':
    case 'telecom':
      return 'FLOW'
    case 'sales':
    case 'marketing':
    case 'hospitality':
    case 'fashion':
    case 'journalism':
      return 'MARKET'
    default:
      return 'STEWARD'
  }
}

export function complementary(a: ChainRole, b: ChainRole): boolean {
  if (a === b) return false
  const delta = Math.abs(ROLE_ORDER.indexOf(a) - ROLE_ORDER.indexOf(b))
  return delta === 1 || delta === ROLE_ORDER.length - 1
}

export function similarity(
  node: NetworkNode,
  viewerProfession: Profession | null | undefined,
  viewerCity: string | null | undefined,
  viewerDiaspora = false,
): { score: number; reason: string } {
  const viewerRole = viewerProfession ? roleFor(viewerProfession) : null
  let score = 12
  const reasons: string[] = []

  if (viewerProfession && node.profession.id === viewerProfession.id) {
    score += 40
    reasons.push('Même métier — vous pouvez vous entraider.')
  } else if (viewerProfession && node.profession.family === viewerProfession.family) {
    score += 24
    reasons.push(`Même famille professionnelle (${node.profession.family}).`)
  }

  if (viewerRole && complementary(viewerRole, node.chainRole)) {
    score += 32
    reasons.push(
      `Chaîne de valeur : ${CHAIN_ROLE_META[viewerRole].title.toLowerCase()} → ${CHAIN_ROLE_META[node.chainRole].title.toLowerCase()}.`,
    )
  }

  if (viewerCity && node.city.toLowerCase() === viewerCity.toLowerCase()) {
    score += 16
    reasons.push(`Même ville : ${node.city}.`)
  }

  if (node.diaspora && !viewerDiaspora) {
    score += 14
    reasons.push('Pont diaspora ↔ RDC.')
  } else if (!node.diaspora && viewerDiaspora) {
    score += 14
    reasons.push('Ancrage local pour un profil diaspora.')
  }

  if (!reasons.length) reasons.push('Profil proche dans la chaîne humaine Luka.')
  return { score: Math.min(100, score), reason: reasons[0]! }
}

export function seedNetwork(): NetworkNode[] {
  return [
    node('amina', 'Amina Kalala', 'Kolwezi', 'Kolwezi · Lualaba', false, 'mining', ['Géologie', 'HSE', 'Process minerai'], 'Lit un gisement, sécurise un site et relie l’extraction aux acheteurs.', 92, 'SOURCE', 'GOLD', 16, 22),
    node('patrick', 'Patrick Mwamba', 'Kinshasa', 'Kinshasa · Gombe', false, 'logistics', ['Last-mile', 'Entrepôts', 'Douane'], 'Fait circuler les lots entre mines, ports et villes, sans rupture.', 78, 'FLOW', 'CREAM', 48, 14),
    node('grace', 'Grace Tshibanda', 'Kinshasa', 'Kinshasa · Limete', false, 'finance', ['Trésorerie', 'Audit', 'Fintech'], 'Structure les paiements et rend une chaîne de valeur bancable.', 88, 'STEWARD', 'BLUSH', 78, 26),
    node('jeanluc', 'Jean-Luc Nsimba', 'Bruxelles', 'Diaspora · Bruxelles', true, 'software', ['APIs', 'Mobile', 'Paiements'], 'Construit les outils numériques qui relient un métier local au marché.', 95, 'CRAFT', 'WINE', 28, 52),
    node('sarah', 'Sarah Ilunga', 'Lubumbashi', 'Lubumbashi · Haut-Katanga', false, 'hr', ['Recrutement', 'Formation', 'Paie'], 'Place les bons profils sur les chantiers et dans les bureaux.', 48, 'STEWARD', 'IVORY', 62, 48),
    node('david', 'David Kasongo', 'Goma', 'Goma · Nord-Kivu', false, 'electricity', ['SNEL', 'Solaire', 'Bâtiments'], 'Alimente un site, un atelier ou un entrepôt — le courant de la chaîne.', 71, 'CRAFT', 'SPECKLED', 12, 78),
    node('mireille', 'Mireille Banza', 'Paris', 'Diaspora · Paris', true, 'marketing', ['Marque', 'Export', 'Contenu'], 'Rend un savoir-faire congolais lisible pour un acheteur à l’étranger.', 83, 'MARKET', 'GOLD', 46, 74),
    node('olivier', 'Olivier Katanga', 'Kisangani', 'Kisangani · Tshopo', false, 'agriculture', ['Cacao', 'Coopérative', 'Qualité'], 'Organise la production agricole pour qu’elle tienne le marché.', 36, 'SOURCE', 'CREAM', 82, 68),
    node('nadia', 'Nadia Mbuyi', 'Johannesburg', 'Diaspora · Johannesburg', true, 'legal', ['Contrats', 'OHADA', 'Compliance'], 'Sécurise les accords entre opérateurs, bailleurs et État.', 90, 'STEWARD', 'WINE', 70, 88),
    node('herve', 'Hervé Lumbala', 'Matadi', 'Matadi · Kongo-Central', false, 'transport', ['Port', 'Transit', 'Flotte'], 'Ouvre le corridor Matadi–Kinshasa : le geste qui fait sortir la valeur.', 66, 'FLOW', 'BLUSH', 34, 92),
  ]
}

export function matchesFor(viewer: UserProfile | null | undefined, nodes = seedNetwork()): NetworkMatch[] {
  const diaspora = Boolean(viewer?.countryCode && viewer.countryCode !== 'CD')
  return nodes
    .map((item) => {
      const result = similarity(item, viewer?.profession, viewer?.cityName, diaspora)
      return { node: item, score: result.score, reason: result.reason }
    })
    .sort((a, b) => Number(isHatchable(b.node)) - Number(isHatchable(a.node)) || b.score - a.score)
}

export function relatedTo(target: NetworkNode, others = seedNetwork()): NetworkMatch[] {
  return others
    .filter((item) => item.id !== target.id)
    .map((item) => {
      const result = similarity(item, target.profession, target.city, target.diaspora)
      return { node: item, score: result.score, reason: result.reason }
    })
    .sort((a, b) => b.score - a.score)
    .slice(0, 3)
}

function node(
  id: string,
  displayName: string,
  city: string,
  placeLabel: string,
  diaspora: boolean,
  professionId: string,
  skills: string[],
  knowsHow: string,
  completenessPercent: number,
  chainRole: ChainRole,
  eggTone: EggTone,
  x: number,
  y: number,
): NetworkNode {
  const { lat, lng } = cityCoordinates(city, diaspora)
  return {
    id,
    displayName,
    city,
    placeLabel,
    diaspora,
    profession: professionById(professionId),
    skills,
    knowsHow,
    completenessPercent,
    chainRole,
    eggTone,
    x,
    y,
    latitude: lat,
    longitude: lng,
  }
}
