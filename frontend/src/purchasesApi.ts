import { mutate } from './api'

// Reutilizar a identificação para o mesmo conteúdo permite recuperar resposta perdida.
// Nenhum PIN, token de sessão ou dado de compra é persistido no navegador.
export function operationSender() {
  let pending: { signature: string; key: string } | undefined
  return async (url: string, body: unknown, method: 'POST' | 'PUT' = 'POST') => {
    const signature = JSON.stringify([url, method, body])
    if (pending?.signature !== signature) pending = { signature, key: crypto.randomUUID() }
    const result = await mutate<{ id: string }>(url, body, method, pending.key)
    pending = undefined
    return result
  }
}

export type PurchaseItem = { id: string; ingredientId: string; packageId: string; name: string; brand: string; description: string; packageContent: string; packageUnit: string; baseContent: string; baseUnit: string; packages: number; packagePrice: string; expiryDate: string; total: string; quantity: string }
export type Purchase = { id: string; marketId: string; marketName: string; marketBranch: string; date: string; status: 'DRAFT' | 'CONFIRMED' | 'REVERSED'; revision: number; total: string; items: PurchaseItem[] }
export type Ingredient = { id: string; name: string; brand: string; baseUnit: string; active: boolean }
export type Market = { id: string; name: string; branch: string; active: boolean }
export type Package = { id: string; description: string; content: string; unit: string; baseContent: string; baseUnit: string; active: boolean }
export const statuses = { DRAFT: 'Rascunho', CONFIRMED: 'Confirmada', REVERSED: 'Estornada' }
export const dateLabel = (value: string) => value.split('-').reverse().join('/')
export function decimal(value: string) {
  const [integer, fraction] = value.split('.')
  const decimals = fraction?.replace(/0+$/, '')
  return integer.replace(/\B(?=(\d{3})+(?!\d))/g, '.') + (decimals ? ',' + decimals : '')
}
export function money(value: string) {
  const [integer, fraction = ''] = value.split('.')
  return `R$ ${integer.replace(/\B(?=(\d{3})+(?!\d))/g, '.')},${fraction.padEnd(2, '0')}`
}
export const businessToday = () => new Intl.DateTimeFormat('sv-SE', { timeZone: 'America/Araguaina', year: 'numeric', month: '2-digit', day: '2-digit' }).format(new Date())
