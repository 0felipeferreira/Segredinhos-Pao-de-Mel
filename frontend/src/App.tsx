import { useEffect, useState, type FormEvent } from 'react'
import { ApiError, get, post } from './api'
import { Link, Route, Routes, useLocation } from 'react-router'
import CatalogPage, { PresentationsPage } from './CatalogPage'
import AuthenticatedLayout, { HomePage } from './AuthenticatedLayout'
import { PurchasesPage, PurchasePage } from './Purchases'
import StockPage from './Stock'

type View = 'loading' | 'login' | 'home' | 'unavailable'

export default function App() {
  const location = useLocation()
  const [view, setView] = useState<View>('loading')
  const [message, setMessage] = useState('')
  const [busy, setBusy] = useState(false)
  const [changing, setChanging] = useState(false)
  const [verifiedPath, setVerifiedPath] = useState('')

  useEffect(() => {
    let active = true
    get('/api/auth/session').then(() => { if (active) { setVerifiedPath(location.pathname); setView('home') } })
      .catch((error: unknown) => {
        if (!active) return
        setView(error instanceof ApiError && error.status === 401 ? 'login' : 'unavailable')
      })
    return () => { active = false }
  }, [location.pathname])

  async function login(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = event.currentTarget
    const pin = String(new FormData(form).get('pin') ?? '')
    form.reset()
    setBusy(true); setMessage('')
    try {
      await post('/api/auth/login', { pin })
      setVerifiedPath(location.pathname)
      setView('home')
    } catch (error) { setMessage(error instanceof Error ? error.message : 'Falha de conexão. Tente novamente.') }
    finally { setBusy(false) }
  }

  async function logout() {
    setBusy(true); setMessage('')
    try { await post('/api/auth/logout'); setView('login'); setChanging(false) }
    catch (error) { handleError(error) }
    finally { setBusy(false) }
  }

  function handleError(error: unknown) {
    if (error instanceof ApiError && error.status === 401) { setView('login'); setChanging(false) }
    setMessage(error instanceof Error ? error.message : 'Falha de conexão. Tente novamente.')
  }

  async function changePin(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = event.currentTarget
    const fields = new FormData(form)
    if (fields.get('nextPin') !== fields.get('confirmation')) { setMessage('Os novos valores não coincidem.'); return }
    const body = { currentPin: String(fields.get('currentPin')), nextPin: String(fields.get('nextPin')) }
    form.reset()
    setBusy(true); setMessage('')
    try {
      await post('/api/auth/change-pin', body)
      setView('login'); setChanging(false)
      setMessage('PIN alterado. Acesse novamente em seus dispositivos.')
    } catch (error) { handleError(error) }
    finally { setBusy(false) }
  }

  const pinControls = <>
    <button className="secondary mt-5" disabled={busy} onClick={() => { setChanging(!changing); setMessage('') }}>{changing ? 'Cancelar troca' : 'Alterar PIN'}</button>
    {changing && <form className="mt-6 space-y-4 border-t border-[#e8d9c9] pt-6" onSubmit={changePin}>
      <PinField name="currentPin" label="PIN atual" autoComplete="current-password" />
      <PinField name="nextPin" label="Novo PIN" autoComplete="new-password" />
      <PinField name="confirmation" label="Confirme o novo PIN" autoComplete="new-password" />
      <p className="text-sm text-[#756257]">Use 8 dígitos, sem sequências simples. A alteração encerra o acesso em todos os dispositivos.</p>
      <button className="primary w-full" disabled={busy}>{busy ? 'Salvando…' : 'Salvar novo PIN'}</button>
    </form>}
  </>
  if (view === 'home' && verifiedPath === location.pathname) {
    const expired = () => { setView('login'); setChanging(false) }
    return <AuthenticatedLayout busy={busy} onLogout={logout}>
      <Routes>
        <Route path="/compras" element={<PurchasesPage onUnauthorized={expired} />} />
        <Route path="/compras/nova" element={<PurchasePage key="new-purchase" onUnauthorized={expired} />} />
        <Route path="/compras/:id" element={<PurchasePage key={location.pathname} onUnauthorized={expired} />} />
        <Route path="/estoque" element={<StockPage key="stock" onUnauthorized={expired} />} />
        <Route path="/estoque/:ingredientId" element={<StockPage key={location.pathname} onUnauthorized={expired} />} />
        <Route path="/" element={<HomePage>{pinControls}</HomePage>} />
        <Route path="/ingredientes" element={<CatalogPage key="ingredients" kind="ingredients" onUnauthorized={expired} />} />
        <Route path="/mercados" element={<CatalogPage key="markets" kind="markets" onUnauthorized={expired} />} />
        <Route path="/formas" element={<CatalogPage key="molds" kind="molds" onUnauthorized={expired} />} />
        <Route path="/ingredientes/:ingredientId/apresentacoes" element={<PresentationsPage key={location.pathname} onUnauthorized={expired} />} />
        <Route path="*" element={<section><h1 className="font-serif text-3xl">Página não encontrada</h1><p className="my-4">Escolha uma página no menu ou volte ao início.</p><Link to="/" className="text-link">Voltar ao início</Link></section>} />
      </Routes>
      {message && <p className="mt-5 rounded-xl bg-[#f8eee5] p-4 text-sm" role="alert">{message}</p>}
    </AuthenticatedLayout>
  }
  return <div className="min-h-dvh bg-[#fbf6ef] px-4 py-8 text-[#3f281e] sm:px-8 sm:py-14">
    <header className="mx-auto mb-8 max-w-3xl text-center">
      <span className="mb-3 inline-flex h-12 w-12 items-center justify-center rounded-2xl bg-[#633928] font-serif text-2xl text-white" aria-hidden="true">S</span>
      <p className="text-sm font-semibold tracking-[.22em] uppercase">Feito com carinho</p>
      <h1 className="mt-2 font-serif text-3xl sm:text-4xl">Segredinhos Pão de Mel</h1>
    </header>
    <main className="mx-auto max-w-lg rounded-3xl border border-[#e8d9c9] bg-white p-6 shadow-sm sm:p-10">
      {(view === 'loading' || view === 'home') && <p role="status">Verificando seu acesso…</p>}
      {view === 'unavailable' && <div>
        <h2 className="font-serif text-2xl">Não foi possível conectar</h2>
        <p className="mt-3">Tente novamente em alguns instantes.</p>
        <button className="primary mt-6" onClick={() => window.location.reload()}>Tentar novamente</button>
      </div>}
      {view === 'login' && <>
        <h2 className="font-serif text-2xl">Bem-vinda, Esther</h2>
        <p className="mt-2 text-sm text-[#756257]">Informe seu PIN para acessar.</p>
        <form onSubmit={login} className="mt-7 space-y-5">
          <PinField name="pin" label="Seu PIN" autoComplete="current-password" />
          <button className="primary w-full" disabled={busy}>{busy ? 'Acessando…' : 'Entrar'}</button>
        </form>
        <p className="mt-6 text-sm text-[#756257]">Esqueceu o PIN? Peça ao responsável pelo sistema para recuperar seu acesso.</p>
      </>}
      {message && <p className="mt-5 rounded-xl bg-[#f8eee5] p-4 text-sm" role="alert">{message}</p>}
    </main>
    <footer className="mx-auto mt-8 max-w-lg text-center text-xs text-[#756257]">Segredinhos · Um cuidado em cada detalhe</footer>
  </div>
}

function PinField({ name, label, autoComplete }: { name: string; label: string; autoComplete: string }) {
  return <div>
    <label htmlFor={name} className="mb-2 block text-sm font-semibold">{label}</label>
    <input id={name} name={name} type="password" inputMode="numeric" pattern="[0-9]{8}" minLength={8} maxLength={8} required autoComplete={autoComplete}
      className="w-full rounded-xl border border-[#cfbbab] bg-[#fffdfa] px-4 py-3 text-lg tracking-[.3em] outline-none focus:border-[#633928] focus:ring-2 focus:ring-[#e8d9c9] disabled:opacity-60" />
  </div>
}
