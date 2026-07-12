import { iconMap } from "../../data/navigation";

export default function Sidebar({ nav, page, setPage }) {
  const BrandIcon = iconMap.Brand;

  return (
    <aside className="sidebar">
      <div className="brand">
        <BrandIcon size={28} />
        <div>
          <strong>AssetFlow</strong>
          <span>ERP Console</span>
        </div>
      </div>
      <nav>
        {nav.map((item) => {
          const Icon = iconMap[item];
          return (
            <button className={page === item ? "active" : ""} key={item} onClick={() => setPage(item)}>
              <Icon size={18} />
              <span>{item}</span>
            </button>
          );
        })}
      </nav>
    </aside>
  );
}
