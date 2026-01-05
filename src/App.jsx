import React, {useState} from 'react'
import axios from 'axios'
import './index.css'

function App() {

          const [data,setData] = useState({})
          const [location, setLocation] = useState('')
        
       const searchLocation = (event) => {
        if(event.key === 'Enter'){
          const url = `https://api.openweathermap.org/data/2.5/weather?q=${location}&appid=9bdd701fc9c97f288504adabeefb86fb`
          axios.get(url).then((response) => {
            setData(response.data)
            console.log(response.data)
          })
          setLocation('')
       }
        }
   
  return (
    <div className="app">

      <div className="search">
        <input
        id='search'
          value={location}
          onChange={event => setLocation(event.target.value)}
          onKeyPress={searchLocation}
          placeholder='Enter Location'
        type="text" />
      </div>
       <div className="container">
        <div className="top">
           <div className="location">
            <p>{data.name}</p>
           </div>
           <div className="temp">
            {data.main ? <h1>{(data.main.temp - 273.15).toFixed(0)}°C</h1> : null}
           </div>
           <div className="description">
            {data.weather ? <p>{data.weather[0].main}</p> : null}
           </div>
        </div>

        <div className="bottom">
          <div className="feels">
            {data.main ? <p className='bold'>{(data.main.feels_like - 273.15).toFixed(0)}°C</p> : null}
            <p>Feels Like</p>
          </div>
          <div className="humidity">
            {data.main ? <p className='bold'>{data.main.humidity}%</p> : null}
            <p>Humidity</p>
          </div>
          <div className="wind">
            {data.wind ? <p className='bold'>{data.wind.speed.toFixed(0)} MPH</p> : null}
            <p>Wind Speed</p>
          </div>
        </div>
       </div>
    </div>
  );
}

export default App;