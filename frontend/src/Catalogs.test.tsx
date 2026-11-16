import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, expect, it, vi } from 'vitest'
import Catalogs from './Catalogs'
import { MemoryRouter, Route, Routes } from 'react-router'
import { PresentationsPage } from './CatalogPage'

afterEach(() => vi.unstubAllGlobals())
const response = (body: unknown, status = 200) => new Response(JSON.stringify(body), { status })
function renderCatalog(onUnauthorized = vi.fn()) {
  return render(<MemoryRouter initialEntries={['/ingredientes']}><Routes>
    <Route path="/ingredientes" element={<Catalogs kind="ingredients" onUnauthorized={onUnauthorized} />} />
    <Route path="/ingredientes/:ingredientId/apresentacoes" element={<PresentationsPage onUnauthorized={onUnauthorized} />} />
  </Routes></MemoryRouter>)
}

it('preserva formulário após conflito e envia edição protegida por CSRF', async () => {
  // Fixtures sintéticas apenas em memória deste teste.
  const rows = [{ id: 'test-id', name: 'Teste', brand: 'Marca teste', baseUnit: 'g', active: true }]
  let conflict = true
  const mock = vi.fn().mockImplementation((path: string, init?: RequestInit) => {
    if (path.endsWith('/csrf')) return Promise.resolve(response({ token: 'test-csrf', headerName: 'X-CSRF-TOKEN' }))
    if (init?.method === 'PUT') return Promise.resolve(response(conflict ? { message: 'Cadastro duplicado.' } : { id: 'test-id' }, conflict ? 409 : 200))
    return Promise.resolve(response(rows))
  })
  vi.stubGlobal('fetch', mock)
  renderCatalog()
  await userEvent.click(await screen.findByRole('button', { name: 'Editar' }))
  const name = screen.getByLabelText('Nome do ingrediente')
  await userEvent.clear(name); await userEvent.type(name, 'Novo nome')
  await userEvent.click(screen.getByRole('button', { name: 'Salvar cadastro' }))
  expect(await screen.findByRole('alert')).toHaveTextContent('Cadastro duplicado.')
  expect(name).toHaveValue('Novo nome')
  conflict = false
  await userEvent.click(screen.getByRole('button', { name: 'Salvar cadastro' }))
  expect(await screen.findByText('Cadastro salvo com sucesso.')).toBeInTheDocument()
  expect(mock).toHaveBeenCalledWith('/api/catalogs/ingredients/test-id', expect.objectContaining({ method: 'PUT', headers: expect.objectContaining({ 'X-CSRF-TOKEN': 'test-csrf' }) }))
})

it('oferece unidades compatíveis e envia conteúdo decimal sem perda de precisão', async () => {
  const mock = vi.fn().mockImplementation((path: string) => Promise.resolve(response(path.endsWith('/csrf') ? { token: 'test', headerName: 'X-CSRF-TOKEN' } : path.endsWith('/packages') ? [] : [{ id: 'test', name: 'Teste', brand: 'Teste', baseUnit: 'ml', active: true }])))
  vi.stubGlobal('fetch', mock)
  renderCatalog()
  await userEvent.click(await screen.findByRole('link', { name: 'Apresentações' }))
  await userEvent.click(await screen.findByRole('button', { name: 'Novo cadastro' }))
  expect(screen.queryByRole('option', { name: 'kg' })).not.toBeInTheDocument()
  await userEvent.type(screen.getByLabelText('Descrição da apresentação'), 'Teste')
  await userEvent.type(screen.getByLabelText('Conteúdo do pacote'), '1.123456')
  await userEvent.selectOptions(screen.getByLabelText('Unidade do pacote'), 'L')
  await userEvent.click(screen.getByRole('button', { name: 'Salvar cadastro' }))
  await waitFor(() => expect(mock).toHaveBeenCalledWith('/api/catalogs/ingredients/test/packages', expect.objectContaining({ method: 'POST', body: JSON.stringify({ active: true, description: 'Teste', content: '1.123456', unit: 'L' }) })))
})

it('retorna ao acesso quando a sessão é recusada', async () => {
  const denied = vi.fn()
  vi.stubGlobal('fetch', vi.fn().mockResolvedValue(response({ message: 'Acesse com seu PIN.' }, 401)))
  renderCatalog(denied)
  await waitFor(() => expect(denied).toHaveBeenCalled())
})
