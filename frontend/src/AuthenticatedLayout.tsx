import { useEffect, useRef, useState, type ReactNode } from 'react'
import { Link, NavLink, useLocation } from 'react-router'

const modules = [
  { path: '/', title: 'Início', detail: 'Seu espaço de trabalho', symbol: '⌂' },
  { path: '/ingredientes', title: 'Ingredientes', detail: 'Ingredientes, marcas e apresentações', symbol: '01' },
  { path: '/mercados', title: 'Mercados', detail: 'Mercados e suas filiais', symbol: '02' },
  { path: '/formas', title: 'Formas', detail: 'Códigos e rendimentos', symbol: '03' },
  { path: '/compras', title: 'Compras', detail: 'Rascunhos e histórico de compras', symbol: '04' },
  { path: '/estoque', title: 'Estoque', detail: 'Saldos, lotes e validades', symbol: '05' },
]

export default function AuthenticatedLayout({ children, busy, onLogout }: { children: ReactNode; busy: boolean; onLogout: () => void }) {
  const [open, setOpen] = useState(false)
  const location = useLocation()
  const content = useRef<HTMLElement>(null)
  useEffect(() => {
    const title = modules.find(module => module.path === location.pathname || (module.path !== '/' && location.pathname.startsWith(module.path + '/')))?.title ?? 'Página não encontrada'
    document.title = `${title} · Segredinhos Pão de Mel`
    content.current?.focus()
    window.scrollTo({ top: 0 })
  }, [location.pathname])
  return <div className="app-shell">
    <a href="#conteudo" className="skip-link">Pular para o conteúdo</a>
    <aside className="app-sidebar">
      <div className="flex items-center justify-between gap-3">
        <Link to="/" className="brand" onClick={() => setOpen(false)}>
          <span className="brand-mark" aria-hidden="true">S</span>
          <span><span className="block font-serif text-xl">Segredinhos</span><span className="text-xs tracking-[.18em] uppercase">Pão de Mel</span></span>
        </Link>
        <button type="button" className="secondary lg:hidden" aria-expanded={open} aria-controls="main-navigation" onClick={() => setOpen(!open)}>{open ? 'Fechar menu' : 'Menu'}</button>
      </div>
      <nav id="main-navigation" aria-label="Navegação principal" className={`${open ? 'block' : 'hidden'} mt-6 lg:block`}>
        <p className="eyebrow mb-3 px-3">Meu espaço</p>
        <ul className="space-y-2">{modules.map(module => <li key={module.path}><NavLink to={module.path} end={module.path === '/'} onClick={() => setOpen(false)} className={({ isActive }) => `nav-item ${isActive ? 'nav-active' : ''}`}>
          <span className="nav-symbol" aria-hidden="true">{module.symbol}</span><span>{module.title}</span>
        </NavLink></li>)}</ul>
      </nav>
      <div className="mt-6 hidden border-t border-[#e8d9c9] pt-6 lg:block"><p className="text-sm">Feito com carinho.</p><p className="mt-2 text-xs leading-relaxed text-[#756257]">Um cuidado em cada detalhe.</p></div>
    </aside>
    <div className="min-w-0">
      <header className="app-topbar"><p className="text-sm"><span className="text-[#756257]">Seu espaço, </span><strong>Esther</strong></p><button className="secondary" disabled={busy} onClick={onLogout}>Sair</button></header>
      <main id="conteudo" ref={content} tabIndex={-1} className="app-content">{children}</main>
      <footer className="px-5 pb-6 text-center text-xs text-[#756257]">Segredinhos · Um cuidado em cada detalhe</footer>
    </div>
  </div>
}

export function HomePage({ children }: { children: ReactNode }) {
  return <section>
    <p className="eyebrow">Bem-vinda ao seu espaço</p>
    <h1 className="mt-3 font-serif text-4xl sm:text-5xl">Olá, Esther</h1>
    <p className="mt-4 max-w-xl leading-relaxed text-[#756257]">Tudo começa com os detalhes. Organize os cadastros da Segredinhos e encontre o que precisa em cada página.</p>
    <div className="my-8 grid gap-4 md:grid-cols-3">{modules.slice(1).map(module => <Link key={module.path} to={module.path} className="module-card">
      <span className="mb-6 inline-flex h-10 w-10 items-center justify-center rounded-xl bg-[#f3e6d8] text-sm font-semibold" aria-hidden="true">{module.symbol}</span>
      <h2 className="font-serif text-2xl">{module.title}</h2><p className="mt-2 text-sm leading-relaxed text-[#756257]">{module.detail}</p><span className="mt-6 block text-sm font-semibold">Acessar <span aria-hidden="true">→</span></span>
    </Link>)}</div>
    <p className="mb-8 text-sm text-[#756257]">Nossos sabores: Chocolate e Doce de Leite.</p>
    <section className="max-w-lg rounded-2xl border border-[#e8d9c9] bg-white p-5"><h2 className="font-serif text-xl">Seu acesso</h2><p className="mt-2 text-sm text-[#756257]">Cuide do seu PIN por aqui sempre que precisar.</p>{children}</section>
  </section>
}
