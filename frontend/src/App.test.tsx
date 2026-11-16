import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, describe, expect, it, vi } from 'vitest'
import App from './App'

function reply(body: unknown, status = 200) {
  return new Response(status === 204 ? null : JSON.stringify(body), { status })
}

afterEach(() => vi.unstubAllGlobals())

describe('acesso por PIN', () => {
  it('informa indisponibilidade sem simular acesso bem-sucedido', async () => {
    vi.stubGlobal('fetch', vi.fn().mockRejectedValue(new TypeError('offline')))
    render(<App />)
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
    render(<App />)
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
      return Promise.resolve(reply({}, signedIn ? 200 : 401))
    }))
    render(<App />)
    await userEvent.type(await screen.findByLabelText('Seu PIN'), '73918462')
    await userEvent.click(screen.getByRole('button', { name: 'Entrar' }))
    expect(await screen.findByRole('heading', { name: 'Olá, Esther' })).toBeInTheDocument()
    await userEvent.click(screen.getByRole('button', { name: 'Sair' }))
    expect(await screen.findByRole('heading', { name: 'Bem-vinda, Esther' })).toBeInTheDocument()
  })
})
