import { useEffect, useEffectEvent, useState, type FormEvent } from 'react'
import { Link } from 'react-router'
import { ApiError, get, mutate } from './api'

export type Kind = 'ingredients' | 'markets' | 'molds' | 'packages'
export type Row = { id: string; name?: string; brand?: string; baseUnit?: string; branch?: string; code?: string; description?: string; yieldUnits?: number; content?: string; unit?: string; baseContent?: string; active: boolean }
type Field = { key: string; label: string; max?: number; numeric?: boolean; options?: string[]; optional?: boolean; immutable?: boolean }
const fields: Record<Kind, Field[]> = {
  ingredients: [{ key: 'name', label: 'Nome do ingrediente', max: 120 }, { key: 'brand', label: 'Marca', max: 120 }, { key: 'baseUnit', label: 'Unidade-base', options: ['g', 'ml', 'un'], immutable: true }],
  markets: [{ key: 'name', label: 'Nome do mercado', max: 120 }, { key: 'branch', label: 'Filial (opcional)', max: 120, optional: true }],
  molds: [{ key: 'code', label: 'Código da forma', max: 60 }, { key: 'description', label: 'Descrição (opcional)', max: 160, optional: true }, { key: 'yieldUnits', label: 'Rendimento em unidades', numeric: true }],
  packages: [{ key: 'description', label: 'Descrição da apresentação', max: 160 }, { key: 'content', label: 'Conteúdo do pacote', numeric: true, immutable: true }, { key: 'unit', label: 'Unidade do pacote', options: [], immutable: true }],
}
const titles: Record<Kind, string> = { ingredients: 'Ingredientes', markets: 'Mercados', molds: 'Formas', packages: 'Apresentações comerciais' }

export default function Catalogs({ kind, parent = null, onUnauthorized }: { kind: Kind; parent?: Row | null; onUnauthorized: () => void }) {
  const [rows, setRows] = useState<Row[]>([])
  const [editing, setEditing] = useState<Row | null>(null)
  const [formOpen, setFormOpen] = useState(false)
  const [loading, setLoading] = useState(true)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const path = kind === 'packages' ? `/api/catalogs/ingredients/${parent?.id}/packages` : `/api/catalogs/${kind}`
  const sessionExpired = useEffectEvent(onUnauthorized)

  function fail(error: unknown) {
    if (error instanceof ApiError && error.status === 401) onUnauthorized()
    setError(error instanceof Error ? error.message : 'Não foi possível conectar. Tente novamente.')
  }
  useEffect(() => {
    let active = true
    get<Row[]>(path).then(data => { if (active) setRows(data) }).catch((e: unknown) => {
      if (active) {
        if (e instanceof ApiError && e.status === 401) sessionExpired()
        setError(e instanceof Error ? e.message : 'Não foi possível conectar.')
      }
    }).finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [path])

  async function save(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const values = new FormData(event.currentTarget)
    const body: Record<string, unknown> = { active: values.get('active') === 'on' }
    for (const field of fields[kind]) {
      const value = String(values.get(field.key) ?? '').trim()
      if (!field.optional && !value) { setError('Preencha os campos obrigatórios.'); return }
      if (field.numeric) {
        if (!Number.isFinite(Number(value)) || Number(value) <= 0 || (field.key === 'yieldUnits' && (!Number.isInteger(Number(value)) || Number(value) > 2147483647))) {
          setError('Informe um rendimento inteiro positivo ou um conteúdo positivo válido.'); return
        }
        if (field.key === 'content' && !/^\d{1,12}(\.\d{1,6})?$/.test(value)) { setError('Use até 12 dígitos inteiros e 6 casas decimais no conteúdo.'); return }
        body[field.key] = field.key === 'content' ? value : Number(value)
      } else body[field.key] = value
    }
    setBusy(true); setError(''); setNotice('')
    try {
      await mutate(editing ? `${path}/${editing.id}` : path, body, editing ? 'PUT' : 'POST')
      setFormOpen(false); setEditing(null); setNotice('Cadastro salvo com sucesso.')
      setRows(await get<Row[]>(path))
    } catch (e) { fail(e) }
    finally { setBusy(false) }
  }

  async function toggle(row: Row) {
    setBusy(true); setError(''); setNotice('')
    try {
      await mutate(`${path}/${row.id}`, { ...row, active: !row.active }, 'PUT')
      setRows(await get<Row[]>(path)); setNotice(row.active ? 'Cadastro inativado. Seus vínculos foram preservados.' : 'Cadastro reativado.')
    } catch (e) { fail(e) }
    finally { setBusy(false) }
  }

  return <section aria-labelledby="catalog-title">
    {kind === 'packages' && <Link className="text-link mb-5 inline-block" to="/ingredientes">← Ingredientes</Link>}
    <p className="eyebrow">Cadastros da empresa</p>
    <h2 id="catalog-title" className="mt-2 font-serif text-3xl sm:text-4xl">{titles[kind]}</h2>
    {parent && <p className="mt-3 break-words text-lg">{parent.name} <span className="text-[#756257]">· {parent.brand}</span></p>}
    {kind === 'packages' && <p className="mt-2 text-sm">Unidade-base: {parent?.baseUnit}. Conversões: 1 kg = 1.000 g; 1 L = 1.000 ml. Preços serão informados nas compras.</p>}
    <p className="my-3 text-sm">Cadastros inativos permanecem visíveis. Nenhum registro é excluído.</p>
    {!loading && !formOpen && <button className="primary" disabled={busy || !!error} onClick={() => { setEditing(null); setFormOpen(true); setNotice('') }}>Novo cadastro</button>}
    {loading && <p role="status">Carregando cadastros…</p>}
    {error && <div role="alert" className="my-4 rounded-xl bg-red-50 p-3">{error}<button className="secondary ml-2" onClick={async () => { setError(''); try { setRows(await get<Row[]>(path)) } catch (e) { fail(e) } }}>Atualizar lista</button></div>}
    {notice && <p role="status" className="my-4 rounded-xl bg-green-50 p-3">{notice}</p>}
    {formOpen && <form key={`${kind}-${editing?.id ?? 'new'}`} onSubmit={save} className="my-5 space-y-4 rounded-xl border border-[#e8d9c9] p-4">
      <h4 className="font-semibold">{editing ? 'Editar cadastro' : 'Novo cadastro'}</h4>
      {fields[kind].map(field => {
        const options = field.key === 'unit' ? parent?.baseUnit === 'g' ? ['g', 'kg'] : parent?.baseUnit === 'ml' ? ['ml', 'L'] : ['un'] : field.options
        const locked = !!editing && field.immutable
        return <label className="block text-sm font-semibold" key={field.key}>{field.label}
          {options ? <select name={field.key} required defaultValue={String(editing?.[field.key as keyof Row] ?? options[0])} className="catalog-input" disabled={busy} onChange={e => { if (locked) e.target.value = String(editing?.[field.key as keyof Row]) }} aria-readonly={locked}>
            {options.map(option => <option key={option}>{option}</option>)}
          </select> : <input className="catalog-input" name={field.key} required={!field.optional} maxLength={field.max} type={field.numeric ? 'number' : 'text'} min={field.numeric ? field.key === 'yieldUnits' ? '1' : '0.000001' : undefined} max={field.key === 'yieldUnits' ? '2147483647' : field.key === 'content' ? '999999999999.999999' : undefined} step={field.key === 'content' ? '0.000001' : field.numeric ? '1' : undefined} defaultValue={String(editing?.[field.key as keyof Row] ?? '')} readOnly={locked} disabled={busy} />}
          {locked && <span className="block text-xs font-normal">Para mudar essa medida, inative e cadastre uma nova apresentação ou ingrediente.</span>}
        </label>
      })}
      <label className="flex items-center gap-2"><input type="checkbox" name="active" defaultChecked={editing?.active ?? true} disabled={busy} /> Ativo</label>
      <div className="flex flex-wrap gap-3"><button className="primary" disabled={busy}>{busy ? 'Salvando…' : 'Salvar cadastro'}</button><button type="button" className="secondary" disabled={busy} onClick={() => { setFormOpen(false); setError('') }}>Cancelar</button></div>
    </form>}
    {!loading && !error && rows.length === 0 && <p className="mt-5">Nenhum cadastro. Adicione somente os dados reais da empresa.</p>}
    <ul className="mt-6 grid gap-4 xl:grid-cols-2">{rows.map(row => <li key={row.id} className="min-w-0 rounded-2xl border border-[#e8d9c9] bg-[#fffdfa] p-5">
      <p className="break-words font-semibold">{row.name ?? row.code ?? row.description}{row.brand ? ` — ${row.brand}` : ''}{row.branch ? ` — ${row.branch}` : ''}</p>
      <p className="mt-1 text-sm">{row.active ? 'Ativo' : 'Inativo'}{kind === 'ingredients' ? ` · ${row.baseUnit}` : kind === 'molds' ? ` · Rendimento: ${row.yieldUnits} un` : kind === 'packages' ? ` · ${row.content} ${row.unit} = ${row.baseContent} ${row.baseUnit}` : ''}</p>
      {kind === 'molds' && row.description && <p className="text-sm">{row.description}</p>}
      <div className="mt-3 flex flex-wrap gap-2"><button className="secondary" disabled={busy} onClick={() => { setEditing(row); setFormOpen(true); setError(''); setNotice('') }}>Editar</button><button className="secondary" disabled={busy} onClick={() => toggle(row)}>{row.active ? 'Inativar' : 'Reativar'}</button>
        {kind === 'ingredients' && <Link className="secondary" to={`/ingredientes/${row.id}/apresentacoes`}>Apresentações</Link>}</div>
    </li>)}</ul>
  </section>
}
