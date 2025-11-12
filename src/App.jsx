import React, { useState } from 'react'
import axios from 'axios'

function App() {

          const [data,setData] = useState({})
          const [location, setLocation] = useState('')
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState(null)

  const API_KEY = import.meta.env.VITE_OPENWEATHER_KEY

  const url = (loc) =>
    `https://api.openweathermap.org/data/2.5/weather?q=${encodeURIComponent(loc)}&appid=${API_KEY}&units=metric`

  const searchLocation = async (event) => {
    if (event.key === 'Enter') {
      if (!location) return

      setLoading(true)
      setError(null)

      try {
        const response = await axios.get(url(location))
        setData(response.data)
        console.log(response.data)
      } catch (err) {
        console.error('API error:', err)
        setError(err.response?.data?.message || err.message)
        setData({})
      } finally {
        setLoading(false)
      }
    }
  }
   
  return (
    <div className="app">

      <div className="search">
        <input
          id="search"
          value={location}
          onChange={(event) => setLocation(event.target.value)}
          onKeyDown={searchLocation}
          placeholder="Enter Location"
          type="text"
        />
      </div>
       <div className="container">
        <div className="top">
           <div className="location">
            <p>{data.name || '—'}</p>
           </div>
           <div className="temp">
            <h1>{data.main?.temp ? Math.round(data.main.temp) + '°C' : '—'}</h1>
           </div>
           <div className="description">
            <p>{data.weather?.[0]?.main || '—'}</p>
           </div>
        </div>
  {loading && <p className="status-message">Loading...</p>}
  {error && <p className="status-message error">{error}</p>}

        <div className="bottom">
          <div className="feels">
            <p className="bold">{data.main?.feels_like ? Math.round(data.main.feels_like) + '°C' : '—'}</p>
            <p>Feels Like</p>
          </div>
          <div className="humidity">
            <p className="bold">{data.main?.humidity ? data.main.humidity + '%' : '—'}</p>
            <p>Humidity</p>
          </div>
          <div className="wind">
            <p className="bold">{data.wind?.speed ? Math.round(data.wind.speed * 3.6) + ' km/h' : '—'}</p>
            <p>Wind Speed</p>
          </div>
        </div>
       </div>
    </div>
  );
}

export default App;