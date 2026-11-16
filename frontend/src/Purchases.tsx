import { useEffect, useEffectEvent, useState, type FormEvent } from 'react'
import { Link, useNavigate, useParams } from 'react-router'
import { ApiError, get } from './api'
import { businessToday, dateLabel, decimal, money, operationSender, statuses, type Ingredient, type Market, type Package, type Purchase, type PurchaseItem } from './purchasesApi'

type Props = { onUnauthorized: () => void }
function errorText(e: unknown) { return e instanceof Error ? e.message : 'Não foi possível conectar. Tente novamente.' }
export function PurchasesPage({ onUnauthorized }: Props) {
  const [rows, setRows] = useState<Purchase[] | null>(null)
  const [error, setError] = useState('')
  const expired = useEffectEvent(onUnauthorized)
  useEffect(() => {
    let active = true
    get<Purchase[]>('/api/purchases').then(data => { if (active) setRows(data) }).catch((e: unknown) => { if (active) { if (e instanceof ApiError && e.status === 401) expired(); setError(errorText(e)) } })
    return () => { active = false }
  }, [])
  return <section><p className="eyebrow">Compras da empresa</p><h1 className="mt-2 font-serif text-3xl">Compras</h1>
    <p className="my-4 text-sm text-[#756257]">Rascunhos ficam salvos aqui. O estoque só muda quando a compra é confirmada.</p>
    <Link to="/compras/nova" className="primary inline-block">Nova compra</Link>
    {error && <p role="alert" className="my-5">{error}</p>}{!rows && !error && <p role="status" className="my-5">Carregando compras…</p>}
    {rows?.length === 0 && <p className="my-5">Nenhuma compra registrada.</p>}
    <ul className="mt-6 grid gap-4 xl:grid-cols-2">{rows?.map(p => <li key={p.id} className="module-card"><p className="eyebrow">{statuses[p.status]}</p><h2 className="mt-3 font-serif text-xl">{p.marketName}{p.marketBranch ? ` · ${p.marketBranch}` : ''}</h2><p className="my-3">{dateLabel(p.date)} · {money(p.total)}</p><Link className="text-link" to={`/compras/${p.id}`}>{p.status === 'DRAFT' ? 'Continuar rascunho' : 'Ver detalhes'}</Link></li>)}</ul>
  </section>
}

export function PurchasePage({ onUnauthorized }: Props) {
  const { id } = useParams()
  const navigate = useNavigate()
  const [purchase, setPurchase] = useState<Purchase | null>(null)
  const [markets, setMarkets] = useState<Market[]>([])
  const [ingredients, setIngredients] = useState<Ingredient[]>([])
  const [packages, setPackages] = useState<Package[]>([])
  const [ingredientId, setIngredientId] = useState('')
  const [editing, setEditing] = useState<PurchaseItem | null>(null)
  const [headerEditing, setHeaderEditing] = useState(false)
  const [busy, setBusy] = useState(false)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [packageError, setPackageError] = useState('')
  const [notice, setNotice] = useState('')
  const [action, setAction] = useState<'confirm' | 'reverse' | null>(null)
  const [send] = useState(operationSender)
  const [newId] = useState(() => crypto.randomUUID())
  const [itemId, setItemId] = useState(() => crypto.randomUUID())
  const expired = useEffectEvent(onUnauthorized)
  function fail(e: unknown) { if (e instanceof ApiError && e.status === 401) onUnauthorized(); setError(errorText(e)) }
  useEffect(() => {
    let active = true
    Promise.all([get<Market[]>('/api/catalogs/markets'), get<Ingredient[]>('/api/catalogs/ingredients'), id ? get<Purchase>(`/api/purchases/${id}`) : Promise.resolve(null)])
      .then(([m, i, p]) => { if (active) { setMarkets(m); setIngredients(i); setPurchase(p) } })
      .catch((e: unknown) => { if (active) { if (e instanceof ApiError && e.status === 401) expired(); setError(errorText(e)) } })
      .finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [id])
  useEffect(() => {
    let active = true
    if (ingredientId) get<Package[]>(`/api/catalogs/ingredients/${ingredientId}/packages`).then(data => { if (active) setPackages(data) }).catch((e: unknown) => { if (active) { if (e instanceof ApiError && e.status === 401) expired(); setPackageError(errorText(e)) } })
    return () => { active = false }
  }, [ingredientId])
  const activeMarkets = markets.filter(m => m.active)
  const activeIngredients = ingredients.filter(i => i.active)
  const activePackages = packages.filter(p => p.active)
  async function refresh() { if (id) setPurchase(await get<Purchase>(`/api/purchases/${id}`)) }
  async function header(event: FormEvent<HTMLFormElement>) {
    event.preventDefault(); const form = new FormData(event.currentTarget)
    const date = String(form.get('date')); const marketId = String(form.get('marketId'))
    if (!marketId || !date || date > businessToday()) { setError('Escolha um mercado ativo e uma data de compra até hoje.'); return }
    setBusy(true); setError(''); setNotice('')
    try {
      if (!id) { const result = await send('/api/purchases', { id: newId, marketId, date }); navigate(`/compras/${result.id}`, { replace: true }) }
      else { await send(`/api/purchases/${id}`, { marketId, date, revision: purchase?.revision }, 'PUT'); await refresh(); setHeaderEditing(false); setNotice('Dados da compra salvos.') }
    } catch (e) { fail(e) } finally { setBusy(false) }
  }
  function selectIngredient(value: string) { setIngredientId(value); setPackages([]); setPackageError('') }
  function resetItem() { setEditing(null); selectIngredient(''); setItemId(crypto.randomUUID()) }
  async function saveItem(event: FormEvent<HTMLFormElement>) {
    event.preventDefault(); if (!purchase) return
    const form = new FormData(event.currentTarget)
    const count = String(form.get('packages')); const price = String(form.get('packagePrice')); const packageId = String(form.get('packageId')); const expiryDate = String(form.get('expiryDate'))
    if (!/^\d+$/.test(count) || Number(count) < 1 || Number(count) > 2147483647 || !/^\d{1,12}(\.\d{1,2})?$/.test(price) || Number(price) <= 0 || !packageId || expiryDate < purchase.date) { setError('Confira pacotes inteiros positivos, preço positivo com até 2 decimais e validade igual ou posterior à compra.'); return }
    setBusy(true); setError(''); setNotice('')
    try {
      await send(`/api/purchases/${id}/items/${editing?.id ?? itemId}`, { ingredientId, packageId, packages: count, packagePrice: price, expiryDate, revision: purchase.revision }, 'PUT')
      await refresh(); resetItem(); setNotice('Item salvo no rascunho. O estoque ainda não foi alterado.')
    } catch (e) { fail(e) } finally { setBusy(false) }
  }
  async function removeItem(item: PurchaseItem) {
    setBusy(true); setError(''); setNotice('')
    try { await send(`/api/purchases/${id}/items/${item.id}/remove`, { revision: purchase?.revision }); await refresh(); if (editing?.id === item.id) resetItem(); setNotice('Item removido do rascunho.') }
    catch (e) { fail(e) } finally { setBusy(false) }
  }
  async function executeAction() {
    if (!action || !purchase) return
    setBusy(true); setError(''); setNotice('')
    try { await send(`/api/purchases/${id}/${action}`, { revision: purchase.revision }); await refresh(); resetItem(); setNotice(action === 'confirm' ? 'Compra confirmada. Estoque atualizado.' : 'Compra estornada. Histórico preservado. Para corrigir, registre uma nova compra.'); setAction(null) }
    catch (e) { fail(e) } finally { setBusy(false) }
  }
  return <section><Link to="/compras" className="text-link">← Compras</Link><p className="eyebrow mt-5">{purchase ? statuses[purchase.status] : 'Comece pelo mercado e pela data'}</p><h1 className="mt-2 font-serif text-3xl">{id ? 'Detalhes da compra' : 'Nova compra'}</h1>
    {error && <div role="alert" className="my-4 rounded-xl bg-red-50 p-4"><p>{error}</p>{id && <button className="secondary mt-3" disabled={busy} onClick={async () => { try { await refresh(); setError(''); resetItem(); setAction(null) } catch (e) { fail(e) } }}>Atualizar compra</button>}<p className="mt-2 text-sm">Em falha de conexão, tente a mesma ação novamente para recuperar o resultado sem duplicar. Rascunhos salvos estão na página Compras.</p></div>}
    {notice && <p role="status" className="my-4 rounded-xl bg-green-50 p-4">{notice}</p>}
    {loading && <p role="status" className="my-5">Carregando compra…</p>}
    {!loading && (!id || headerEditing) && <form onSubmit={header} className="module-card my-5 max-w-xl space-y-4">
      <label className="block">Mercado e filial<select name="marketId" className="catalog-input" required defaultValue={purchase?.marketId ?? ''} disabled={busy}><option value="">Selecione o mercado</option>{activeMarkets.map(m => <option key={m.id} value={m.id}>{m.name}{m.branch ? ` · ${m.branch}` : ''}</option>)}</select></label>
      {activeMarkets.length === 0 && <p>Cadastre ou reative um mercado em <Link to="/mercados" className="text-link">Mercados</Link>.</p>}
      <label className="block">Data da compra<input name="date" type="date" required max={businessToday()} defaultValue={purchase?.date ?? businessToday()} className="catalog-input" disabled={busy} /></label>
      <div className="flex flex-wrap gap-2"><button className="primary" disabled={busy || activeMarkets.length === 0}>{busy ? 'Salvando…' : id ? 'Salvar dados da compra' : 'Salvar rascunho e adicionar itens'}</button>{id && <button type="button" className="secondary" onClick={() => setHeaderEditing(false)}>Cancelar</button>}</div>
    </form>}
    {!loading && purchase && <>
      <div className="module-card my-5"><h2 className="font-serif text-xl">{purchase.marketName}{purchase.marketBranch ? ` · ${purchase.marketBranch}` : ''}</h2><p className="mt-2">{dateLabel(purchase.date)} · {statuses[purchase.status]}</p><p className="mt-2 font-semibold">Total: {money(purchase.total)}</p>{purchase.status === 'DRAFT' && <button className="secondary mt-3" disabled={busy} onClick={() => setHeaderEditing(!headerEditing)}>Editar mercado/data</button>}</div>
      <h2 className="my-5 font-serif text-2xl">Itens da compra</h2>
      {purchase.items.length === 0 && <p>Adicione o primeiro item para poder confirmar.</p>}
      <ul className="grid gap-4 xl:grid-cols-2">{purchase.items.map(item => <li key={item.id} className="module-card"><h3 className="font-semibold">{item.name} · {item.brand}</h3><p className="mt-2 text-sm">{item.description} · {decimal(item.packageContent)} {item.packageUnit}</p><p className="mt-2">{item.packages} pacote(s) × {money(item.packagePrice)} = {money(item.total)}</p><p className="mt-2 text-sm">Quantidade: {decimal(item.quantity)} {item.baseUnit} · Validade: {dateLabel(item.expiryDate)}</p>{purchase.status === 'DRAFT' && <div className="mt-4 flex flex-wrap gap-2"><button className="secondary" disabled={busy} onClick={() => { setEditing(item); selectIngredient(item.ingredientId); setError('') }}>Editar item</button><button className="secondary" disabled={busy} onClick={() => removeItem(item)}>Remover item</button></div>}</li>)}</ul>
      {purchase.status === 'DRAFT' && <form key={editing?.id ?? itemId} onSubmit={saveItem} className="module-card my-6 max-w-xl space-y-4">
        <h2 className="font-serif text-2xl">{editing ? 'Editar item' : 'Adicionar item'}</h2>
        <label className="block">Ingrediente e marca<select name="ingredientId" className="catalog-input" required value={ingredientId} disabled={busy} onChange={e => selectIngredient(e.target.value)}><option value="">Selecione o ingrediente</option>{activeIngredients.map(i => <option key={i.id} value={i.id}>{i.name} · {i.brand}</option>)}</select></label>
        {activeIngredients.length === 0 && <p>Cadastre os dados reais em <Link to="/ingredientes" className="text-link">Ingredientes</Link>.</p>}
        <label className="block">Apresentação comercial<select key={`${ingredientId}-${packages.length}`} name="packageId" required className="catalog-input" defaultValue={editing?.packageId ?? ''} disabled={busy || !ingredientId || activePackages.length === 0}><option value="">Selecione a apresentação</option>{activePackages.map(p => <option key={p.id} value={p.id}>{p.description} · {decimal(p.content)} {p.unit} = {decimal(p.baseContent)} {p.baseUnit}</option>)}</select></label>
        {packageError && <p role="alert">{packageError}</p>}
        {ingredientId && !packageError && activePackages.length === 0 && <p className="text-sm">Carregando ou sem apresentações ativas. Você pode gerenciá-las em <Link className="text-link" to={`/ingredientes/${ingredientId}/apresentacoes`}>Apresentações</Link>. Os itens já salvos continuam no rascunho.</p>}
        <label className="block">Quantidade de pacotes<input name="packages" type="number" min="1" max="2147483647" step="1" required defaultValue={editing?.packages ?? ''} disabled={busy} className="catalog-input" /></label>
        <label className="block">Preço por pacote (R$)<input name="packagePrice" type="number" min="0.01" max="999999999999.99" step="0.01" required defaultValue={editing?.packagePrice ?? ''} disabled={busy} className="catalog-input" /></label>
        <label className="block">Validade<input name="expiryDate" type="date" min={purchase.date} required defaultValue={editing?.expiryDate ?? ''} disabled={busy} className="catalog-input" /></label>
        <div className="flex flex-wrap gap-2"><button className="primary" disabled={busy || !activePackages.length}>{busy ? 'Salvando…' : 'Salvar item'}</button>{editing && <button type="button" className="secondary" disabled={busy} onClick={resetItem}>Cancelar edição</button>}</div>
      </form>}
      <div className="my-6 flex flex-wrap gap-3">{purchase.status === 'DRAFT' && <button className="primary" disabled={busy || purchase.items.length === 0} onClick={() => setAction('confirm')}>Confirmar compra</button>}{purchase.status === 'CONFIRMED' && <button className="secondary" disabled={busy} onClick={() => setAction('reverse')}>Estornar compra</button>}{purchase.status === 'REVERSED' && <Link className="primary" to="/compras/nova">Registrar nova compra</Link>}</div>
      {action && <div role="region" aria-label="Revisar operação" className="module-card my-5"><p>{action === 'confirm' ? 'Confirmar todos os itens e atualizar o estoque?' : 'Estornar toda a compra? O histórico será preservado. Lotes já consumidos não permitem estorno.'}</p><div className="mt-4 flex flex-wrap gap-3"><button className="primary" disabled={busy} onClick={executeAction}>{busy ? 'Processando…' : action === 'confirm' ? 'Sim, confirmar' : 'Sim, estornar'}</button><button className="secondary" disabled={busy} onClick={() => setAction(null)}>Cancelar</button></div></div>}
    </>}
  </section>
}
