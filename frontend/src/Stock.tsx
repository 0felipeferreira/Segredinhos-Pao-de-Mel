import { useEffect, useEffectEvent, useState } from 'react'
import { Link, useParams } from 'react-router'
import { ApiError, get } from './api'
import { dateLabel, decimal, money } from './purchasesApi'

type Balance = { id: string; name: string; brand: string; baseUnit: string; active: boolean; registered: string; usable: string; expired: string; nearExpiry: string; nextExpiry: string | null }
type Lot = { id: string; name: string; brand: string; originalQuantity: string; balance: string; baseUnit: string; packagePrice: string; total: string; expiryDate: string; expiryStatus: 'EXPIRED' | 'NEAR' | 'VALID'; purchaseId: string; purchaseDate: string; marketName: string; marketBranch: string; purchaseStatus: string }
type Movement = { id: string; lotId: string; type: 'ENTRY' | 'REVERSAL' | 'CONSUMPTION'; quantity: string; occurredAt: string }
type Detail = { id: string; name: string; brand: string; baseUnit: string; lots: Lot[]; movements: Movement[] }
export default function StockPage({ onUnauthorized }: { onUnauthorized: () => void }) {
  const { ingredientId } = useParams()
  const [balances, setBalances] = useState<Balance[]>([])
  const [detail, setDetail] = useState<Detail | null>(null)
  const [date, setDate] = useState('')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const expired = useEffectEvent(onUnauthorized)
  useEffect(() => {
    let active = true
    const request = ingredientId ? get<Detail>(`/api/stock/${ingredientId}`) : get<{ date: string; ingredients: Balance[] }>('/api/stock')
    request.then(data => { if (!active) return; if ('lots' in data) setDetail(data); else { setBalances(data.ingredients); setDate(data.date) } })
      .catch((e: unknown) => { if (active) { if (e instanceof ApiError && e.status === 401) expired(); setError(e instanceof Error ? e.message : 'Não foi possível conectar.') } })
      .finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [ingredientId])
  return <section>{ingredientId && <Link className="text-link" to="/estoque">← Estoque</Link>}<p className="eyebrow mt-4">Ingredientes da empresa</p><h1 className="mt-2 font-serif text-3xl">{ingredientId ? 'Lotes e movimentações' : 'Estoque'}</h1>
    <p className="my-4 text-sm text-[#756257]">O saldo registrado preserva todos os lotes. O utilizável exclui lotes desde o início do dia da validade, em America/Araguaina. Nenhum vencido é apagado automaticamente.</p>
    {date && <p className="text-sm">Posição em {dateLabel(date)} · Alertas até 15 dias antes do vencimento.</p>}
    {loading && <p role="status" className="my-5">Carregando estoque…</p>}{error && <p role="alert" className="my-5">{error}</p>}
    {!loading && !ingredientId && !balances.length && !error && <p className="my-5">Nenhum ingrediente cadastrado. <Link className="text-link" to="/ingredientes">Cadastrar ingredientes reais</Link></p>}
    <ul className="my-6 grid gap-4 xl:grid-cols-2">{!ingredientId && balances.map(i => <li key={i.id} className="module-card"><h2 className="font-serif text-xl">{i.name} · {i.brand}</h2>{!i.active && <p className="mt-2 text-sm">Cadastro inativo; histórico preservado.</p>}<dl className="mt-4 space-y-2"><div><dt className="inline">Registrado: </dt><dd className="inline font-semibold">{decimal(i.registered)} {i.baseUnit}</dd></div><div><dt className="inline">Utilizável: </dt><dd className="inline font-semibold">{decimal(i.usable)} {i.baseUnit}</dd></div><div><dt className="inline">Vencido ou bloqueado pela validade de hoje: </dt><dd className="inline">{decimal(i.expired)} {i.baseUnit}</dd></div></dl>
      {i.registered === '0' || /^0(?:\.0+)?$/.test(i.registered) ? <p className="mt-3 text-sm">Sem estoque.</p> : null}
      {!/^0(?:\.0+)?$/.test(i.nearExpiry) && <p className="mt-3 rounded-xl bg-amber-50 p-3 text-sm">Atenção à validade: {decimal(i.nearExpiry)} {i.baseUnit} vencem em até 15 dias.</p>}
      <Link className="text-link mt-4 inline-block" to={`/estoque/${i.id}`}>Ver lotes</Link></li>)}</ul>
    {detail && <><h2 className="font-serif text-2xl">{detail.name} · {detail.brand}</h2>{detail.lots.length === 0 && <p className="my-5">Nenhum lote para este ingrediente.</p>}<ul className="my-6 grid gap-4 xl:grid-cols-2">{detail.lots.map(l => <li key={l.id} className="module-card"><p className="eyebrow">{l.purchaseStatus === 'REVERSED' ? 'Compra estornada · lote preservado' : l.expiryStatus === 'EXPIRED' ? 'Bloqueado pela validade' : l.expiryStatus === 'NEAR' ? 'Vence em até 15 dias' : 'Dentro da validade'}</p><h3 className="mt-3 font-semibold">{l.marketName}{l.marketBranch ? ` · ${l.marketBranch}` : ''}</h3><p className="mt-2 text-sm">{l.name} · {l.brand} (registro da compra)</p><p className="mt-2">Compra: {dateLabel(l.purchaseDate)} · Validade: {dateLabel(l.expiryDate)}</p><p className="mt-2">Original: {decimal(l.originalQuantity)} {l.baseUnit} · Saldo: {decimal(l.balance)} {l.baseUnit}</p><p className="mt-2 text-sm">Preço por pacote: {money(l.packagePrice)} · Valor adquirido: {money(l.total)}</p><Link className="text-link mt-4 inline-block" to={`/compras/${l.purchaseId}`}>Ver compra de origem</Link></li>)}</ul>
      <h2 className="font-serif text-2xl">Histórico de movimentos</h2><ul className="mt-4 space-y-3">{detail.movements.map(m => <li key={m.id} className="rounded-xl border border-[#e8d9c9] p-4"><p>{m.type === 'ENTRY' ? 'Entrada de compra' : m.type === 'REVERSAL' ? 'Estorno de compra' : 'Consumo'} · {decimal(m.quantity)} {detail.baseUnit}</p><p className="mt-2 text-sm">{new Intl.DateTimeFormat('pt-BR', { timeZone: 'America/Araguaina', dateStyle: 'short', timeStyle: 'short' }).format(new Date(m.occurredAt))}</p><p className="mt-2 break-all text-xs text-[#756257]">Lote: {m.lotId}</p></li>)}</ul></>}
  </section>
}
