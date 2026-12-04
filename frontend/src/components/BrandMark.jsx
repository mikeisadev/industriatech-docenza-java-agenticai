export default function BrandMark({ compact = false }) {
  return (
    <span className={`brand-mark${compact ? ' brand-mark--compact' : ''}`}>
      <svg
        aria-hidden="true"
        className="brand-mark__icon"
        viewBox="0 0 42 42"
        fill="none"
      >
        <path className="brand-mark__orbit" d="M7 21c0-7.7 6.3-14 14-14s14 6.3 14 14-6.3 14-14 14S7 28.7 7 21Z" />
        <path className="brand-mark__line" d="M12 25.5 20.8 15l9.1 11.5" />
        <circle className="brand-mark__dot" cx="30" cy="12" r="2.2" />
      </svg>
      {!compact && <span className="brand-mark__word">industriatech</span>}
    </span>
  )
}
