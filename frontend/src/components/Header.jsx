function Header() {
  return (
    <header className="site-header">
      <div className="page-width site-header__inner">
        <a className="brand" href="#inizio" aria-label="IndustriaTech, inizio">
          <svg
            className="brand__symbol"
            viewBox="0 0 32 32"
            fill="none"
            aria-hidden="true"
          >
            <path d="M4 27V14l8-5 5 4 5-7 6 4v17H4Z" />
            <path d="M10 27v-6h5v6M22 18h2" />
          </svg>
          <span>
            Industria<span className="brand__accent">Tech</span>
          </span>
        </a>

        <nav className="site-nav" aria-label="Navigazione principale">
          <ul>
            <li><a href="#aree">Aree gestionali</a></li>
            <li><a href="#progetto">Il progetto</a></li>
          </ul>
        </nav>

        <a className="site-header__cta" href="#aree">
          Scopri le aree <span aria-hidden="true">↗</span>
        </a>
      </div>
    </header>
  )
}

export default Header
