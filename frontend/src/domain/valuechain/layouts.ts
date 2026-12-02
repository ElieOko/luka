const CY = 0.47

const ring = (i: number, n: number, W: number, H: number, rx: number, ry: number) => {
  const a = -Math.PI / 2 + (2 * Math.PI * i) / n
  return { x: W / 2 + W * rx * Math.cos(a), y: H * CY + H * ry * Math.sin(a) }
}

const lineX = (i: number, n: number, W: number) => W * (0.11 + (0.78 * i) / Math.max(n - 1, 1))

export const SHAPES = {
  circle: {
    label: 'Cercle',
    caption: "Tout le monde à égalité autour de l'activité.",
    hub: false,
    position: (i: number, n: number, W: number, H: number) => ring(i, n, W, H, 0.34, 0.28),
  },
  chain: {
    label: 'Chaîne',
    caption: "Le flux, de l'amont à l'aval.",
    hub: false,
    position: (i: number, n: number, W: number, H: number) => ({
      x: lineX(i, n, W),
      y: H * CY + (i % 2 === 0 ? -1 : 1) * H * 0.12,
    }),
  },
  star: {
    label: 'Étoile',
    caption: "L'activité au centre, chacun relié à elle.",
    hub: true,
    position: (i: number, n: number, W: number, H: number) => ring(i, n, W, H, 0.25, 0.26),
  },
  cluster: {
    label: 'Grappe',
    caption: 'Les affinités se regroupent naturellement.',
    hub: false,
    position: (i: number, n: number, W: number, H: number, t = 0) => {
      const anchors = [
        [250, 95],
        [430, 80],
        [535, 170],
        [450, 245],
        [255, 235],
        [145, 160],
      ]
      if (n === 6 && i < 6) {
        const sx = W / 680
        const sy = H / 340
        return {
          x: anchors[i]![0]! * sx + 6 * Math.sin(t * 1.3 + i * 2),
          y: anchors[i]![1]! * sy + 6 * Math.cos(t * 1.1 + i),
        }
      }
      const r = Math.sqrt((i + 0.5) / n)
      const a = i * 2.399
      return {
        x: W / 2 + W * 0.34 * r * Math.cos(a) + 6 * Math.sin(t * 1.3 + i * 2),
        y: H * CY + H * 0.3 * r * Math.sin(a) + 6 * Math.cos(t * 1.1 + i),
      }
    },
  },
  wave: {
    label: 'Vague',
    caption: 'Le rythme de la chaîne, maillon après maillon.',
    hub: false,
    position: (i: number, n: number, W: number, H: number) => ({
      x: lineX(i, n, W),
      y: H * CY + H * 0.2 * Math.sin(i * 1.1),
    }),
  },
} as const

export type ShapeKey = keyof typeof SHAPES