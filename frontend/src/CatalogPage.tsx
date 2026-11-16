import { useEffect, useEffectEvent, useState } from 'react'
import { Link, useParams } from 'react-router'
import Catalogs, { type Kind, type Row } from './Catalogs'
import { ApiError, get } from './api'

export default function CatalogPage({ kind, onUnauthorized }: { kind: Exclude<Kind, 'packages'>; onUnauthorized: () => void }) {
  return <Catalogs kind={kind} onUnauthorized={onUnauthorized} />
}

export function PresentationsPage({ onUnauthorized }: { onUnauthorized: () => void }) {
  const { ingredientId } = useParams()
  const [ingredient, setIngredient] = useState<Row | null>(null)
  const [error, setError] = useState('')
  const expired = useEffectEvent(onUnauthorized)
  useEffect(() => {
    let active = true
    get<Row[]>('/api/catalogs/ingredients').then(rows => {
      if (!active) return
      const found = rows.find(row => row.id === ingredientId)
      if (found) setIngredient(found)
      else setError('Ingrediente não encontrado.')
    }).catch((e: unknown) => {
      if (!active) return
      if (e instanceof ApiError && e.status === 401) expired()
      setError(e instanceof Error ? e.message : 'Não foi possível conectar.')
    })
    return () => { active = false }
  }, [ingredientId])
  if (error) return <section><h2 className="font-serif text-2xl">Apresentações comerciais</h2><p role="alert" className="my-5">{error}</p><Link className="text-link" to="/ingredientes">Voltar para Ingredientes</Link></section>
  if (!ingredient) return <p role="status">Carregando ingrediente…</p>
  return <Catalogs kind="packages" parent={ingredient} onUnauthorized={onUnauthorized} />
}
