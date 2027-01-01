# Gatyart console

React frontend for the management service. Needs Node 20.19 or newer (22.12 or newer on Node 22).

1. Start the management service on port 8080.
2. In this folder:

   ```powershell
   npm install
   npm run dev
   ```

3. Open http://localhost:5173 and sign in.

Platform admins manage organizations and their admins. Tenant admins manage routes, see each route's
history, rename their organization and change their password.

If the management service uses another port, change `proxy` in `vite.config.ts`. `npm run build` puts a
production build in `dist`; the server that hosts it must send `/api` to the management service and every
other unknown path to `index.html`.

| File | What it holds |
|---|---|
| `src/api.ts` | Every call to the backend, with its types |
| `src/session.ts` | The signed-in user and token |
| `src/ui.tsx` | Shared form fields, dialogs, loading and saving |
| `src/pages/` | One file per screen |
| `src/styles.css` | All styling; the colors are at the top |
