import { useState } from 'react'
import { Link, NavLink, Outlet } from 'react-router-dom'
import BrandMark from './BrandMark.jsx'

const navigation = [
  { label: 'Home', to: '/' },
  { label: 'Chi siamo', to: '/chi-siamo' },
  { label: 'Contattaci', to: '/contattaci' },
  { label: 'Lavora con noi', to: '/lavora-con-noi' },
  { label: 'I nostri macchinari', to: '/macchinari' },
  { label: 'Contributors', to: '/contributors' },
]
const CURRENT_YEAR = new Date().getFullYear()

export default function PublicLayout() {
  const [menuOpen, setMenuOpen] = useState(false)

  function closeMenu() {
    setMenuOpen(false)
  }

  return (
    <div className="site-shell">
      <a className="skip-link" href="#contenuto">Vai al contenuto</a>
      <header className="site-header">
        <div className="site-header__inner">
          <Link className="site-header__brand" to="/" aria-label="Industriatech, home" onClick={closeMenu}>
            <BrandMark />
          </Link>
          <button
            aria-controls="primary-navigation"
            aria-expanded={menuOpen}
            aria-label={menuOpen ? 'Chiudi il menu' : 'Apri il menu'}
            className="menu-toggle"
            onClick={() => setMenuOpen((open) => !open)}
            type="button"
          >
            <span />
            <span />
          </button>
          <nav
            aria-label="Navigazione principale"
            className={`site-nav${menuOpen ? ' site-nav--open' : ''}`}
            id="primary-navigation"
          >
            <div className="site-nav__links">
              {navigation.map((item) => (
                <NavLink
                  end={item.to === '/'}
                  key={item.to}
                  onClick={closeMenu}
                  to={item.to}
                >
                  {item.label}
                </NavLink>
              ))}
            </div>
            <div className="site-nav__actions">
              <Link className="button button--small button--quiet" onClick={closeMenu} to="/login">
                Accedi
              </Link>
              <Link className="button button--small button--dark" onClick={closeMenu} to="/registrati">
                Registrati
              </Link>
            </div>
          </nav>
        </div>
      </header>

      <main id="contenuto">
        <Outlet />
      </main>

      <footer className="site-footer">
        <div className="site-footer__main">
          <div className="site-footer__identity">
            <Link to="/" aria-label="Industriatech, torna alla home"><BrandMark /></Link>
            <p>Un punto di osservazione sui processi che sostengono le infrastrutture industriali.</p>
          </div>
          <div className="site-footer__links">
            <span className="eyebrow">Esplora</span>
            <Link to="/chi-siamo">Chi siamo</Link>
            <Link to="/macchinari">Macchinari</Link>
            <Link to="/contributors">Contributors</Link>
          </div>
          <div className="site-footer__links">
            <span className="eyebrow">Contatti</span>
            <Link to="/contattaci">Scrivici</Link>
            <Link to="/lavora-con-noi">Lavora con noi</Link>
            <Link to="/login">Area gestionale</Link>
          </div>
        </div>
        <div className="site-footer__bottom">
          <span>© {CURRENT_YEAR} Industriatech</span>
          <span>Contenuti e catalogo dimostrativi</span>
        </div>
      </footer>
    </div>
  )
}
