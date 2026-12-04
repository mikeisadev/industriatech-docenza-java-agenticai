import './App.css'
import { BrowserRouter, Link, Route, Routes } from 'react-router-dom'
import ProtectedRoute from './components/ProtectedRoute.jsx'
import PublicLayout from './components/PublicLayout.jsx'
import { AuthProvider } from './context/AuthContext.jsx'
import { LoginPage, RegisterPage } from './pages/AuthPages.jsx'
import ErpLayout, { EntityPage, ErpHomePage, UsersPage } from './pages/ErpPages.jsx'
import {
  AboutPage,
  CareersPage,
  ContactPage,
  ContributorsPage,
  HomePage,
  MachineryPage,
} from './pages/PublicPages.jsx'

function NotFoundPage() {
  return (
    <main className="not-found">
      <span className="eyebrow">404 / Pagina non trovata</span>
      <h1>Questa pagina<br /><em>non è disponibile.</em></h1>
      <Link className="button button--dark" to="/">Torna alla home</Link>
    </main>
  )
}

export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <Routes>
          <Route element={<PublicLayout />} path="/">
            <Route element={<HomePage />} index />
            <Route element={<AboutPage />} path="chi-siamo" />
            <Route element={<ContactPage />} path="contattaci" />
            <Route element={<CareersPage />} path="lavora-con-noi" />
            <Route element={<MachineryPage />} path="macchinari" />
            <Route element={<ContributorsPage />} path="contributors" />
          </Route>
          <Route element={<LoginPage />} path="/login" />
          <Route element={<RegisterPage />} path="/registrati" />
          <Route element={<ProtectedRoute />}>
            <Route element={<ErpLayout />} path="/gestionale">
              <Route element={<ErpHomePage />} index />
              <Route element={<UsersPage />} path="utenti" />
              <Route element={<EntityPage />} path=":area" />
            </Route>
          </Route>
          <Route element={<NotFoundPage />} path="*" />
        </Routes>
      </AuthProvider>
    </BrowserRouter>
  )
}
