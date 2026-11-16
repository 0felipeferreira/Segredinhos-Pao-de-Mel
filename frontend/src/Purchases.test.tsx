import { render, screen, waitFor, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, Route, Routes } from 'react-router'
import { afterEach, expect, it, vi } from 'vitest'
import { PurchasePage, PurchasesPage } from './Purchases'
import StockPage from './Stock'
import { businessToday, money, operationSender, type Purchase } from './purchasesApi'

afterEach(() => vi.unstubAllGlobals())
function reply(body: unknown, status = 200) { return new Response(JSON.stringify(body), { status, headers: { 'Content-Type': 'application/json' } }) }
function fixture() {
  // Fixture em memória de teste. Nunca enviada ao backend operacional.
  let purchase: Purchase | null = null
  let failNextItem = false
  let lostConfirmation = false
  const requests: { path: string; init?: RequestInit }[] = []
  const mock = vi.fn().mockImplementation((path: string, init?: RequestInit) => {
    requests.push({ path, init })
    if (path === '/api/auth/csrf') return Promise.resolve(reply({ token: 'fixture-csrf', headerName: 'X-CSRF-TOKEN' }))
    if (path === '/api/catalogs/markets') return Promise.resolve(reply([{ id: 'market', name: 'Mercado teste', branch: 'Filial teste', active: true }, { id: 'inactive-market', name: 'Mercado inativo teste', branch: '', active: false }]))
    if (path === '/api/catalogs/ingredients') return Promise.resolve(reply([{ id: 'ingredient', name: 'Ingrediente teste', brand: 'Marca teste', baseUnit: 'g', active: true }]))
    if (path.endsWith('/packages')) return Promise.resolve(reply([{ id: 'package', description: 'Pacote teste', content: '1', unit: 'kg', baseContent: '1000', baseUnit: 'g', active: true }]))
    if (path === '/api/purchases' && init?.method === 'POST') {
      const body = JSON.parse(String(init.body))
      purchase = { ...body, marketName: 'Mercado teste', marketBranch: 'Filial teste', status: 'DRAFT', revision: 0, total: '0', items: [] }
      return Promise.resolve(reply({ id: body.id }, 201))
    }
    if (path === '/api/purchases') return Promise.resolve(reply(purchase ? [purchase] : []))
    if (path.includes('/items/') && init?.method === 'PUT' && purchase) {
      if (failNextItem) { failNextItem = false; return Promise.reject(new TypeError('Falha de conexão de teste.')) }
      const body = JSON.parse(String(init.body)); const id = path.split('/').at(-1)!
      purchase.items = [{ id, ...body, packages: Number(body.packages), name: 'Ingrediente teste', brand: 'Marca teste', description: 'Pacote teste', baseContent: '1000', packageContent: '1', packageUnit: 'kg', baseUnit: 'g', quantity: '2000', total: '24.70' }]
      purchase.total = '24.70'; purchase.revision++
      return Promise.resolve(reply({ id: purchase.id }))
    }
    if (path.endsWith('/remove') && purchase) { purchase.items = []; purchase.total = '0'; purchase.revision++; return Promise.resolve(reply({ id: purchase.id })) }
    if (path.endsWith('/confirm') && purchase) {
      purchase.status = 'CONFIRMED'
      if (lostConfirmation) { lostConfirmation = false; return Promise.reject(new TypeError('Resposta perdida de teste.')) }
      return Promise.resolve(reply({ id: purchase.id }))
    }
    if (path.endsWith('/reverse') && purchase) { purchase.status = 'REVERSED'; return Promise.resolve(reply({ id: purchase.id })) }
    if (path.startsWith('/api/purchases/') && purchase) return Promise.resolve(reply(purchase))
    return Promise.resolve(reply({ message: 'Não encontrado.' }, 404))
  })
  vi.stubGlobal('fetch', mock)
  return { requests, failItem: () => { failNextItem = true }, loseConfirmation: () => { lostConfirmation = true }, getPurchase: () => purchase }
}
function renderPage(path: string, expired = vi.fn()) {
  return render(<MemoryRouter initialEntries={[path]}><Routes>
    <Route path="/compras" element={<PurchasesPage onUnauthorized={expired} />} />
    <Route path="/compras/nova" element={<PurchasePage key="new" onUnauthorized={expired} />} />
    <Route path="/compras/:id" element={<PurchasePage key="detail" onUnauthorized={expired} />} />
    <Route path="/estoque" element={<StockPage onUnauthorized={expired} />} />
  </Routes></MemoryRouter>)
}
async function createDraft() {
  await userEvent.selectOptions(await screen.findByLabelText('Mercado e filial'), 'market')
  expect(screen.queryByRole('option', { name: 'Mercado inativo teste' })).not.toBeInTheDocument()
  await userEvent.click(screen.getByRole('button', { name: 'Salvar rascunho e adicionar itens' }))
  await screen.findByRole('heading', { name: 'Detalhes da compra' })
  await screen.findByLabelText('Ingrediente e marca')
}
async function fillItem() {
  await userEvent.selectOptions(screen.getByLabelText('Ingrediente e marca'), 'ingredient')
  await screen.findByRole('option', { name: /Pacote teste/ })
  await userEvent.selectOptions(screen.getByLabelText('Apresentação comercial'), 'package')
  await userEvent.type(screen.getByLabelText('Quantidade de pacotes'), '2')
  await userEvent.type(screen.getByLabelText('Preço por pacote (R$)'), '12.35')
  await userEvent.type(screen.getByLabelText('Validade'), businessToday())
}
it('salva rascunho, preserva campos na falha, confirma sem duplicar e permite estorno rastreável', async () => {
  const server = fixture(); const view = renderPage('/compras/nova')
  await createDraft(); await fillItem(); server.failItem()
  await userEvent.click(screen.getByRole('button', { name: 'Salvar item' }))
  expect(await screen.findByRole('alert')).toHaveTextContent('Falha de conexão de teste.')
  expect(screen.getByLabelText('Quantidade de pacotes')).toHaveValue(2)
  await userEvent.click(screen.getByRole('button', { name: 'Salvar item' }))
  expect(await screen.findByText('Item salvo no rascunho. O estoque ainda não foi alterado.')).toBeInTheDocument()
  const itemRequests = server.requests.filter(r => r.path.includes('/items/') && r.init?.method === 'PUT')
  expect(itemRequests[0].init?.headers).toEqual(itemRequests[1].init?.headers)
  expect(itemRequests[0].init?.headers).toMatchObject({ 'X-CSRF-TOKEN': 'fixture-csrf', 'Idempotency-Key': expect.any(String) })
  const id = server.getPurchase()!.id
  view.unmount(); renderPage(`/compras/${id}`)
  expect(await screen.findByRole('heading', { name: 'Ingrediente teste · Marca teste' })).toBeInTheDocument()
  server.loseConfirmation()
  await userEvent.click(screen.getByRole('button', { name: 'Confirmar compra' }))
  await userEvent.click(screen.getByRole('button', { name: 'Sim, confirmar' }))
  expect(await screen.findByRole('alert')).toHaveTextContent('Resposta perdida de teste.')
  await userEvent.click(screen.getByRole('button', { name: 'Sim, confirmar' }))
  expect(await screen.findByText('Compra confirmada. Estoque atualizado.')).toBeInTheDocument()
  expect(screen.queryByRole('button', { name: 'Salvar item' })).not.toBeInTheDocument()
  const confirms = server.requests.filter(r => r.path.endsWith('/confirm'))
  expect(confirms[0].init?.headers).toEqual(confirms[1].init?.headers)
  await userEvent.click(screen.getByRole('button', { name: 'Estornar compra' }))
  await userEvent.click(screen.getByRole('button', { name: 'Sim, estornar' }))
  expect(await screen.findByText(/Compra estornada. Histórico preservado./)).toBeInTheDocument()
  expect(screen.getByRole('heading', { name: 'Ingrediente teste · Marca teste' })).toBeInTheDocument()
  expect(screen.getByRole('link', { name: 'Registrar nova compra' })).toBeInTheDocument()
})
it('remove itens somente no rascunho e impede confirmação vazia', async () => {
  fixture(); renderPage('/compras/nova'); await createDraft(); await fillItem()
  await userEvent.click(screen.getByRole('button', { name: 'Salvar item' }))
  await screen.findByRole('button', { name: 'Remover item' })
  await userEvent.click(screen.getByRole('button', { name: 'Remover item' }))
  expect(await screen.findByText('Item removido do rascunho.')).toBeInTheDocument()
  expect(screen.getByRole('button', { name: 'Confirmar compra' })).toBeDisabled()
})
it('mostra saldo zero, utilizável e vencido sem apagar o estoque registrado', async () => {
  vi.stubGlobal('fetch', vi.fn().mockResolvedValue(reply({ date: '2026-11-16', ingredients: [{ id: 'fixture', name: 'Ingrediente teste', brand: 'Marca teste', active: true, baseUnit: 'g', registered: '1000.000000', usable: '500.000000', expired: '500.000000', nearExpiry: '500.000000' }, { id: 'zero', name: 'Sem entradas teste', brand: 'Teste', active: true, baseUnit: 'un', registered: '0', usable: '0', expired: '0', nearExpiry: '0' }] })))
  renderPage('/estoque')
  const row = await screen.findByRole('heading', { name: 'Ingrediente teste · Marca teste' })
  expect(within(row.closest('li')!).getByText('1.000 g')).toBeInTheDocument()
  expect(screen.getByText('Sem estoque.')).toBeInTheDocument()
  expect(screen.getByText(/vencem em até 15 dias/)).toBeInTheDocument()
})
it('retorna ao PIN quando a API recusa a sessão', async () => {
  const expired = vi.fn(); vi.stubGlobal('fetch', vi.fn().mockResolvedValue(reply({ message: 'Acesse com seu PIN.' }, 401)))
  renderPage('/compras', expired)
  await waitFor(() => expect(expired).toHaveBeenCalled())
})
it('preserva identificação após falha de rede e formata dinheiro sem ponto flutuante', async () => {
  const mock = vi.fn().mockImplementation((path: string) => path.endsWith('/csrf') ? Promise.resolve(reply({ token: 'fixture', headerName: 'X-CSRF-TOKEN' })) : Promise.reject(new TypeError('offline')))
  vi.stubGlobal('fetch', mock)
  const send = operationSender()
  await expect(send('/api/purchases', { id: 'fixture' })).rejects.toThrow()
  await expect(send('/api/purchases', { id: 'fixture' })).rejects.toThrow()
  const writes = mock.mock.calls.filter(call => call[0] === '/api/purchases') as unknown as [string, RequestInit][]
  expect(writes[0][1].headers).toEqual(writes[1][1].headers)
  expect(money('2147483646999999999999.99')).toBe('R$ 2.147.483.646.999.999.999.999,99')
})
