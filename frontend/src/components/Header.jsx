import { useState, useEffect, useRef } from "react";
import { FaUserCircle, FaSignOutAlt } from "react-icons/fa"; 
import { useNavigate } from "react-router-dom";
import "./Header.css";

export default function Header() {
  const [open, setOpen] = useState(false);
  const navigate = useNavigate();
  const dropdownRef = useRef(null);  

  const usuario = JSON.parse(localStorage.getItem("usuario"));

  const handleLogout = () => {
    localStorage.removeItem("token");
    localStorage.removeItem("usuario");
    navigate("/login", { replace: true });
  };


  useEffect(() => {
    const handleClickOutside = (event) => {
      if (dropdownRef.current && !dropdownRef.current.contains(event.target)) {
        setOpen(false);
      }
    };

    document.addEventListener("mousedown", handleClickOutside);

    return () => {
      document.removeEventListener("mousedown", handleClickOutside);
    };
  }, []);

  return (
    <header className="header">
      <div className="header-right">
        <div className="profile-dropdown" ref={dropdownRef}>
          <button
            className="profile-button"
            onClick={() => setOpen(!open)}
            
          >
            <FaUserCircle className="profile-icon" />
            <span className="profile-name">{usuario?.nombre}</span>
          </button>
          {open && (
            <div className="dropdown-menu">
              <button
              onClick={() => {
                setOpen(false);       
                navigate("/perfil");  
              }}>
                <FaUserCircle className="dropdown-icon" /> Perfil
                </button>
              <button className="logout-button" onClick={handleLogout}>
                <FaSignOutAlt className="logout-icon" />
                Cerrar sesión
              </button>
            </div>
          )}
        </div>
      </div>
    </header>
  );
}
