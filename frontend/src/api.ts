type Csrf = { token: string; headerName: string }
export class ApiError extends Error {
  constructor(public status: number, message: string) { super(message) }
}

async function read<T>(response: Response): Promise<T> {
  if (!response.ok) {
    const body = await response.json().catch(() => ({})) as { message?: string }
    throw new ApiError(response.status, body.message ?? 'Não foi possível concluir. Tente novamente.')
  }
  return response.status === 204 ? undefined as T : response.json() as Promise<T>
}

export async function get<T>(path: string): Promise<T> {
  return read<T>(await fetch(path, { credentials: 'same-origin', cache: 'no-store' }))
}

export async function post<T>(path: string, body?: unknown): Promise<T> {
  return mutate<T>(path, body, 'POST')
}

export async function mutate<T>(path: string, body: unknown, method: 'POST' | 'PUT', operationKey?: string): Promise<T> {
  // Reobter após autenticação/logout evita reutilizar token revogado. Nunca persistir PIN.
  const csrf = await get<Csrf>('/api/auth/csrf')
  return read<T>(await fetch(path, {
    method,
    credentials: 'same-origin',
    cache: 'no-store',
    headers: { 'Content-Type': 'application/json', [csrf.headerName]: csrf.token, ...(operationKey ? { 'Idempotency-Key': operationKey } : {}) },
    body: body === undefined ? undefined : JSON.stringify(body),
  }))
}
