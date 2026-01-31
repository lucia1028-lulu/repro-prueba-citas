import { useEffect, useState } from "react";
import { FaEnvelope, FaPhone, FaIdCard, FaCamera } from "react-icons/fa";
import api from "../api/axios";
import "./PerfilUsuario.css";

export default function PerfilUsuario() {

  const [usuario, setUsuario] = useState(null);
  const [error, setError] = useState(null);

  useEffect(() => {
    const usuarioLS = JSON.parse(localStorage.getItem("usuario"));
    if (!usuarioLS?.idUsuario) return;

    const fetchUsuario = async () => {
      try {
        const res = await api.get(`/usuarios/${usuarioLS.idUsuario}/perfil`);
        setUsuario(res.data);
      } catch {
        setError("No se pudieron cargar los datos.");
      }
    };

    fetchUsuario();
  }, []);

  if (error) return <p className="error">{error}</p>;
  if (!usuario) return <p className="loading">Cargando perfil...</p>;

  return (
    <div className="perfil-container">

      <div className="perfil-card-modern">

        {/* FOTO */}
        <div className="perfil-foto">
          <img 
            src="goku.jpg" 
            alt="Perfil"
          />
          <button className="btn-foto">
            <FaCamera />
            Cambiar foto
          </button>
        </div>

        {/* INFO PRINCIPAL */}
        <div className="perfil-main">

          <h2>{usuario.nombre} {usuario.apellidos}</h2>
          <span className="badge-rol">{usuario.nombrePerfil}</span>

          <div className="perfil-grid">

            <div className="info-box">
              <FaIdCard />
              <div>
                <small>DNI</small>
                <p>{usuario.dni}</p>
              </div>
            </div>

            <div className="info-box">
              <FaEnvelope />
              <div>
                <small>Correo</small>
                <p>{usuario.correo}</p>
              </div>
            </div>

            <div className="info-box">
              <FaPhone />
              <div>
                <small>Teléfono</small>
                <p>{usuario.telefono || "No registrado"}</p>
              </div>
            </div>

          </div>

          {usuario.descripcionPerfil && (
            <div className="perfil-descripcion">
              <strong>Descripción:</strong> {usuario.descripcionPerfil}
            </div>
          )}

        </div>

      </div>

    </div>
  );
}
