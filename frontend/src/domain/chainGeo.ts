export const CHAIN_BOUNDS = {
  minLat: -14,
  maxLat: 6,
  minLng: 12,
  maxLng: 32,
}

const CITY_COORDS: Record<string, [number, number]> = {
  Kolwezi: [-10.7167, 25.4667],
  Kinshasa: [-4.3217, 15.3125],
  Lubumbashi: [-11.6647, 27.4794],
  Goma: [-1.678, 29.221],
  Kisangani: [0.5153, 25.191],
  Matadi: [-5.8167, 13.45],
  Bruxelles: [50.8503, 4.3517],
  Paris: [48.8566, 2.3522],
  Johannesburg: [-26.2041, 28.0473],
}

export function cityCoordinates(city: string, diaspora: boolean): { lat: number; lng: number } {
  const hit = CITY_COORDS[city]
  if (hit) return { lat: hit[0], lng: hit[1] }
  return diaspora ? { lat: 50, lng: 5 } : { lat: -4.3217, lng: 15.3125 }
}

export function projectNorm(lat: number, lng: number): { x: number; y: number } {
  const clampedLat = Math.min(CHAIN_BOUNDS.maxLat, Math.max(CHAIN_BOUNDS.minLat, lat))
  const clampedLng = Math.min(CHAIN_BOUNDS.maxLng, Math.max(CHAIN_BOUNDS.minLng, lng))
  const x = (clampedLng - CHAIN_BOUNDS.minLng) / (CHAIN_BOUNDS.maxLng - CHAIN_BOUNDS.minLng)
  const y = 1 - (clampedLat - CHAIN_BOUNDS.minLat) / (CHAIN_BOUNDS.maxLat - CHAIN_BOUNDS.minLat)
  return { x, y }
}
