
# Weather React App (Vite + React)

A small weather application built with React and Vite that uses the OpenWeather API to fetch current weather by city. Features:

- Search weather by city name (supports spaces and special characters)
- Temperature in Celsius (metric units)
- Wind speed displayed in km/h
- Responsive layout for mobile and desktop

## Tech stack

- React 19
- Vite (rolldown-vite)
- Axios for HTTP requests

## Local setup

Prerequisites: Node 18+ and npm.

1. Install dependencies

```powershell
npm install
```

2. Create local env file and add your OpenWeather API key

```powershell
copy .env.example .env.local
# edit .env.local and set VITE_OPENWEATHER_KEY=your_api_key
```

3. Run the dev server

```powershell
npm run dev
```

Open http://localhost:5173 (or the port Vite selects).

## Scripts

- `npm run dev` — start dev server with HMR
- `npm run build` — build production `dist/`
- `npm run preview` — preview production build locally

## Environment variables

- `VITE_OPENWEATHER_KEY` — your OpenWeather API key. Put it in `.env.local`. Do NOT commit the real key.

We don't include an example env file in this repo — set the env var locally as described above.

## Troubleshooting

- If you see `city not found`, try `City,CountryCode` (e.g., `Springfield,US`) or check spelling.
 - If builds fail, run `npm ci` then `npm run build` locally to see errors.
 - If the key was ever pushed to a public repo, rotate it immediately on OpenWeather.

## Next steps (optional)

- Add serverless proxy to hide the API key.
- Add search autocomplete using OpenWeather's geocoding endpoint.

---

Made with ❤️ — edit and expand as needed.
