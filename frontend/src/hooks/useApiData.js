import { useEffect, useRef, useState } from 'react'

export function useApiData(loader, deps = []) {
  const loaderRef = useRef(loader)
  const depsKey = JSON.stringify(deps)
  const [tick, setTick] = useState(0)
  const [state, setState] = useState({ data: null, error: '', loading: true })

  useEffect(() => {
    loaderRef.current = loader
  })

  useEffect(() => {
    let active = true
    const run = async () => {
      setState((current) => ({ ...current, loading: true, error: '' }))
      try {
        const result = await loaderRef.current()
        if (active) {
          setState({ data: result, error: '', loading: false })
        }
      } catch (apiError) {
        if (active) {
          setState({ data: null, error: apiError.message, loading: false })
        }
      }
    }
    run()
    return () => {
      active = false
    }
  }, [depsKey, tick])

  const reload = () => setTick((current) => current + 1)

  return { ...state, reload }
}
