import { Link, useLocation, useNavigate } from "react-router-dom";
import {
  FaUsers,
  FaUserShield,
  FaCalendarAlt,
  FaFileAlt,
  FaSignOutAlt,
  FaUser,
  FaHome,
  FaFileInvoice
} from "react-icons/fa";
import "./Sidebar.css";

const iconMap = {
  FaHome: <FaHome />,
  FaUsers: <FaUsers />,
  FaUser: <FaUser />,
  FaUserShield: <FaUserShield />,
  FaCalendarAlt: <FaCalendarAlt />,
  FaFileInvoice: <FaFileInvoice />,
  FaFileAlt: <FaFileAlt />
};

export default function Sidebar() {
  const location = useLocation();
  const navigate = useNavigate();

  const usuario = JSON.parse(localStorage.getItem("usuario"));

  const modulos = usuario?.modulos || [];

  const handleLogout = () => {
    localStorage.removeItem("token");
    localStorage.removeItem("usuario");
    navigate("/login", { replace: true });
  };

  return (
    <aside className="sidebar">
      <div className="sidebar-logo">
        <img src="/images/image.png" alt="Logo NOVOA" className="logo-img" />
      </div>

      <nav className="sidebar-nav">
        <ul>
          {modulos.map((modulo) => {
            const isActive = location.pathname === modulo.ruta;
            return (
              <li key={modulo.idModulo}>
                <Link
                  to={modulo.ruta}
                  className={`menu-item ${isActive ? "active" : ""}`}
                >
                  <span className="menu-icon">
                    {iconMap[modulo.icono]}
                  </span>
                  <span className="menu-text">
                    {modulo.nombreModulo}
                  </span>
                  {isActive && <span className="active-indicator"></span>}
                </Link>
              </li>
            );
          })}
        </ul>
      </nav>
      <div className="sidebar-footer">
        <p>© 2026 NOVOA</p>
      </div>
    </aside>
  );
}
