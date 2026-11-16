import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { MemoryRouter, useNavigate } from 'react-router'
import App from './App'

function reply(body: unknown, status = 200) {
  return new Response(status === 204 ? null : JSON.stringify(body), { status })
}

afterEach(() => vi.unstubAllGlobals())
beforeEach(() => vi.spyOn(window, 'scrollTo').mockImplementation(() => {}))
function renderApp(path = '/') {
  return render(<MemoryRouter initialEntries={[path]}><App /></MemoryRouter>)
}

describe('acesso por PIN', () => {
  it('informa indisponibilidade sem simular acesso bem-sucedido', async () => {
    vi.stubGlobal('fetch', vi.fn().mockRejectedValue(new TypeError('offline')))
    renderApp()
    expect(await screen.findByRole('heading', { name: 'Não foi possível conectar' })).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Sair' })).not.toBeInTheDocument()
  })

  it('envia CSRF, limpa o campo e não persiste o PIN após falha', async () => {
    const fetchMock = vi.fn().mockImplementation((path: string) => {
      if (path === '/api/auth/session') return Promise.resolve(reply({}, 401))
      if (path === '/api/auth/csrf') return Promise.resolve(reply({ token: 'synthetic-csrf', headerName: 'X-CSRF-TOKEN' }))
      return Promise.resolve(reply({ message: 'Confira o PIN.' }, 401))
    })
    vi.stubGlobal('fetch', fetchMock)
    renderApp()
    const input = await screen.findByLabelText('Seu PIN')
    // Fixture sintética exclusiva de teste. Não é credencial da aplicação.
    await userEvent.type(input, '73918462')
    await userEvent.click(screen.getByRole('button', { name: 'Entrar' }))
    expect(await screen.findByRole('alert')).toHaveTextContent('Confira o PIN.')
    expect(input).toHaveValue('')
    expect(fetchMock).toHaveBeenCalledWith('/api/auth/login', expect.objectContaining({
      method: 'POST', headers: expect.objectContaining({ 'X-CSRF-TOKEN': 'synthetic-csrf' }),
    }))
    expect(localStorage.length).toBe(0)
    expect(sessionStorage.length).toBe(0)
  })

  it('só apresenta área protegida depois de confirmação do backend', async () => {
    let signedIn = false
    vi.stubGlobal('fetch', vi.fn().mockImplementation((path: string) => {
      if (path === '/api/auth/csrf') return Promise.resolve(reply({ token: 'synthetic-csrf', headerName: 'X-CSRF-TOKEN' }))
      if (path === '/api/auth/login') { signedIn = true; return Promise.resolve(reply({ name: 'Esther' })) }
      if (path === '/api/auth/logout') { signedIn = false; return Promise.resolve(reply(null, 204)) }
      if (path.startsWith('/api/catalogs/')) return Promise.resolve(reply([], signedIn ? 200 : 401))
      return Promise.resolve(reply({}, signedIn ? 200 : 401))
    }))
    renderApp()
    await userEvent.type(await screen.findByLabelText('Seu PIN'), '73918462')
    await userEvent.click(screen.getByRole('button', { name: 'Entrar' }))
    expect(await screen.findByRole('heading', { name: 'Olá, Esther' })).toBeInTheDocument()
    await userEvent.click(screen.getByRole('button', { name: 'Sair' }))
    expect(await screen.findByRole('heading', { name: 'Bem-vinda, Esther' })).toBeInTheDocument()
  })
})

function HistoryButtons() {
  const navigate = useNavigate()
  return <><button onClick={() => navigate(-1)}>Voltar no histórico</button><button onClick={() => navigate(1)}>Avançar no histórico</button></>
}

describe('páginas e navegação autenticada', () => {
  function authenticated() {
    const fetchMock = vi.fn().mockImplementation((path: string) => Promise.resolve(reply(path.startsWith('/api/catalogs/') ? [] : { name: 'Esther' })))
    vi.stubGlobal('fetch', fetchMock)
    return fetchMock
  }

  it('navega por links, destaca a página e respeita voltar e avançar', async () => {
    authenticated()
    render(<MemoryRouter initialEntries={['/']}><HistoryButtons /><App /></MemoryRouter>)
    expect(await screen.findByRole('heading', { name: 'Olá, Esther' })).toBeInTheDocument()
    await userEvent.click(screen.getByRole('link', { name: 'Mercados' }))
    expect(await screen.findByRole('heading', { name: 'Mercados' })).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'Mercados' })).toHaveAttribute('aria-current', 'page')
    await userEvent.click(screen.getByRole('link', { name: 'Formas' }))
    expect(await screen.findByRole('heading', { name: 'Formas' })).toBeInTheDocument()
    await userEvent.click(screen.getByRole('button', { name: 'Voltar no histórico' }))
    expect(await screen.findByRole('heading', { name: 'Mercados' })).toBeInTheDocument()
    await userEvent.click(screen.getByRole('button', { name: 'Avançar no histórico' }))
    expect(await screen.findByRole('heading', { name: 'Formas' })).toBeInTheDocument()
  })

  it.each([['/ingredientes', 'Ingredientes'], ['/mercados', 'Mercados'], ['/formas', 'Formas']])('abre diretamente %s com sessão', async (path, title) => {
    authenticated(); renderApp(path)
    expect(await screen.findByRole('heading', { name: title })).toBeInTheDocument()
    expect(await screen.findByText('Nenhum cadastro. Adicione somente os dados reais da empresa.')).toBeInTheDocument()
  })

  it.each(['/ingredientes', '/mercados', '/formas', '/ingredientes/test-id/apresentacoes', '/compras', '/compras/nova', '/compras/test-id', '/estoque', '/estoque/test-id'])('protege a URL %s sem PIN válido', async path => {
    const mock = vi.fn().mockResolvedValue(reply({}, 401))
    vi.stubGlobal('fetch', mock); renderApp(path)
    expect(await screen.findByLabelText('Seu PIN')).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Novo cadastro' })).not.toBeInTheDocument()
    expect(mock).toHaveBeenCalledTimes(1)
    expect(mock).toHaveBeenCalledWith('/api/auth/session', expect.anything())
  })

  it('revalida a sessão ao navegar e oculta a página quando ela expirou', async () => {
    let valid = true
    vi.stubGlobal('fetch', vi.fn().mockImplementation(() => Promise.resolve(reply({}, valid ? 200 : 401))))
    renderApp()
    await screen.findByRole('heading', { name: 'Olá, Esther' })
    valid = false
    await userEvent.click(screen.getByRole('link', { name: 'Ingredientes' }))
    expect(await screen.findByLabelText('Seu PIN')).toBeInTheDocument()
    expect(screen.queryByRole('heading', { name: 'Ingredientes' })).not.toBeInTheDocument()
  })

  it('abre apresentações por URL e preserva o ingrediente vinculado', async () => {
    vi.stubGlobal('fetch', vi.fn().mockImplementation((path: string) => Promise.resolve(reply(path === '/api/catalogs/ingredients' ? [{ id: 'test-id', name: 'Ingrediente teste', brand: 'Marca teste', baseUnit: 'g', active: true }] : path.endsWith('/packages') ? [] : {}))))
    renderApp('/ingredientes/test-id/apresentacoes')
    expect(await screen.findByRole('heading', { name: 'Apresentações comerciais' })).toBeInTheDocument()
    expect(screen.getByText('Ingrediente teste')).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'Ingredientes' })).toHaveAttribute('aria-current', 'page')
  })

  it('informa ingrediente inexistente sem oferecer formulário e trata rota desconhecida', async () => {
    authenticated(); renderApp('/ingredientes/inexistente/apresentacoes')
    expect(await screen.findByRole('alert')).toHaveTextContent('Ingrediente não encontrado.')
    expect(screen.queryByRole('button', { name: 'Novo cadastro' })).not.toBeInTheDocument()
  })

  it('abre e recolhe o menu compacto ao escolher uma página', async () => {
    authenticated(); renderApp()
    const menu = await screen.findByRole('button', { name: 'Menu' })
    expect(menu).toHaveAttribute('aria-expanded', 'false')
    await userEvent.click(menu)
    expect(screen.getByRole('button', { name: 'Fechar menu' })).toHaveAttribute('aria-expanded', 'true')
    await userEvent.click(screen.getByRole('link', { name: 'Mercados' }))
    await screen.findByRole('heading', { name: 'Mercados' })
    expect(screen.getByRole('button', { name: 'Menu' })).toHaveAttribute('aria-expanded', 'false')
  })
})
