
import { useEffect, useState } from 'react'
import './App.css'

function App() {
  const [stats, setStats] = useState<any>(null)
  const [error, setError] = useState('')

  // Fetch statistics from the Java backend
  useEffect(() => {
    const runId = 'baseline-1-mxkbyjze'

    const fetchStats = () => {
      fetch(`/api/stats?run_id=${runId}`)
        .then(response => {
          if (!response.ok) {
            throw new Error('Could not fetch dashboard data')
          }
          return response.json()
        })
        .then(data => {
          setStats(data)
          setError('')
        })
        .catch(error => {
          console.error(error)
          setError('Unable to connect to the backend')
        })
    }

    // Fetch immediately when dashboard opens
    fetchStats()

    // Refresh every 3 seconds
    const interval = setInterval(fetchStats, 3000)

    // Stop polling when component is removed
    return () => clearInterval(interval)
  }, [])

  if (error && !stats) {
    return <div className="dashboard"><h2>{error}</h2></div>
  }

  if (!stats) {
    return <div className="dashboard"><h2>Loading dashboard...</h2></div>
  }

  return (
    <div className="dashboard">
      <h1>Call Centre Dashboard</h1>
      <p>Live overview of call centre activity</p>

      {error && <p>{error}. Showing the last available data.</p>}

      <div className="stats">
        <div className="card">
          <h3>Total Calls</h3>
          <h2>{stats.total_calls}</h2>
        </div>

        <div className="card">
          <h3>Answered</h3>
          <h2>{stats.answered}</h2>
        </div>

        <div className="card">
          <h3>Waiting</h3>
          <h2>{stats.waiting}</h2>
        </div>

        <div className="card">
          <h3>Abandoned</h3>
          <h2>{stats.abandoned}</h2>
        </div>
      </div>

      <h2>Agent Status</h2>

      <div className="agents">
        <p>Available: {stats.agents.available}</p>
        <p>On Call: {stats.agents.on_call}</p>
        <p>Break: {stats.agents.break}</p>
        <p>Offline: {stats.agents.offline}</p>
      </div>

      <h2>Performance</h2>

      <div className="stats">
        <div className="card">
          <h3>Calls In Progress</h3>
          <h2>{stats.in_progress}</h2>
        </div>

        <div className="card">
          <h3>Average Wait</h3>
          <h2>{stats.avg_wait_seconds} sec</h2>
        </div>

        <div className="card">
          <h3>SLA Achievement</h3>
          <h2>{stats.sla_percent}%</h2>
        </div>
      </div>
    </div>
  )
}

export default App
