import { useEffect, useState } from "react";
import api from "../api/axios";
import "./Perfiles.css";
import { FaEdit, FaTrash, FaToggleOn, FaToggleOff, FaKey, FaSearch, FaPlus  } from "react-icons/fa";




export default function Perfiles() {
  const [perfiles, setPerfiles] = useState([]);
  const [error, setError] = useState(null);

  const [showModal, setShowModal] = useState(false);
  const [showPermisos, setShowPermisos] = useState(false);

  const [buscar, setBuscar] = useState("");
  const [perfilActual, setPerfilActual] = useState({
    nombrePerfil: "",
    descripcion: ""
  });

  const [modulos, setModulos] = useState([]);
  const [permisos, setPermisos] = useState([]);

  const [notificacion, setNotificacion] = useState({
    mensaje: "",
    tipo: ""
  });

  useEffect(() => {
    cargarPerfiles();
  }, []);

  const cargarPerfiles = async () => {
    try {
      const res = await api.get("/perfiles");
      setPerfiles(res.data);
    } catch {
      setError("No se pudieron cargar los perfiles");
    }
  };

  const mostrarNotificacion = (mensaje, tipo = "success") => {
    setNotificacion({ mensaje, tipo });
    setTimeout(() => setNotificacion({ mensaje: "", tipo: "" }), 2500);
  };

  const cambiarEstado = async (id) => {
    try {
      await api.put(`/perfiles/estado/${id}`);
      cargarPerfiles();
      mostrarNotificacion("Estado actualizado");
    } catch {
      mostrarNotificacion("Error al cambiar estado ❌", "error");
    }
  };

  const eliminarPerfil = async (id) => {
    if (window.confirm("¿Desea eliminar este perfil?")) {
      try {
        await api.delete(`/perfiles/${id}`);
        cargarPerfiles();
        mostrarNotificacion("Perfil eliminado ❌", "error");
      } catch {
        mostrarNotificacion("Error al eliminar perfil ❌", "error");
      }
    }
  };

  const handleChange = (e) => {
    setPerfilActual({
      ...perfilActual,
      [e.target.name]: e.target.value
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      if (perfilActual.idPerfil) {
        await api.put(`/perfiles/${perfilActual.idPerfil}`, perfilActual);
        mostrarNotificacion("Perfil actualizado ✅");
      } else {
        await api.post("/perfiles", perfilActual);
        mostrarNotificacion("Perfil agregado ✅");
      }
      setPerfilActual({ nombrePerfil: "", descripcion: "" });
      setShowModal(false);
      cargarPerfiles();
    } catch {
      mostrarNotificacion("Error al guardar perfil ❌", "error");
    }
  };

  const editarPerfil = (perfil) => {
    setPerfilActual(perfil);
    setShowModal(true);
  };



const abrirPermisos = async (perfil) => {
  setPerfilActual(perfil);
  setShowPermisos(true);

  const resModulos = await api.get("/perfiles/modulos");
  setModulos(resModulos.data);

  const resPermisos = await api.get(
    `/perfiles/${perfil.idPerfil}/modulos`
  );


  setPermisos(resPermisos.data.map(Number));
};


  const togglePermiso = (idModulo) => {
    setPermisos((prev) =>
      prev.includes(idModulo)
        ? prev.filter((id) => id !== idModulo)
        : [...prev, idModulo]
    );
  };

const guardarPermisos = async () => {
  try {
    await api.post(
      `/perfiles/${perfilActual.idPerfil}/modulos`,
      { modulos: permisos } 
    );
    setShowPermisos(false);
    mostrarNotificacion("Permisos actualizados ✅");
  } catch {
    mostrarNotificacion("Error al guardar permisos ❌", "error");
  }
};


  const buscarFiltrado = perfiles.filter((p) =>
    p.nombrePerfil.toLowerCase().includes(buscar.toLowerCase())
  );

  return (
    <div className="perfiles-container">
      <h2 className="titulo">Gestión de Perfiles</h2>
      <div className="buscador-agregar">
<div className="buscador-wrapper">

  <input
    type="text"
    placeholder="Buscar por nombre..."
    value={buscar}
    onChange={(e) => setBuscar(e.target.value)}
    className="input-buscar"
  />
</div>

        <button
          className="btn-agregar"
          onClick={() => {
            setShowModal(true);
            setPerfilActual({ nombrePerfil: "", descripcion: "" });
          }}
        >
          <FaPlus className="icono-agregar" />
          Agregar Perfil
        </button>
      </div>

      <table className="tabla-perfiles">
        <thead>
          <tr>
            <th>Nombre</th>
            <th>Descripción</th>
            <th>Estado</th>
            <th>Acción</th>
          </tr>
        </thead>
        <tbody>
          {buscarFiltrado.length === 0 ? (
            <tr>
              <td colSpan="4" className="sin-perfiles">
                No hay perfiles
              </td>
            </tr>
          ) : (
            buscarFiltrado.map((p) => (
              <tr key={p.idPerfil} className={!p.estado ? "inactivo" : ""}>
                <td>{p.nombrePerfil}</td>
                <td>{p.descripcion}</td>
                <td>
                  <span
                    className={`estado-texto ${
                      p.estado ? "activo" : "inactivo"
                    }`}
                  >
                    {p.estado ? "Activo" : "Inactivo"}
                  </span>
                </td>
                <td>
                  <div className="acciones">
                    <button
                      className="btn-icon editar"
                      title="Editar"
                      onClick={() => editarPerfil(p)}
                    >
                      <FaEdit />
                    </button>

                    <button
                      className="btn-icon permisos"
                      title="Permisos"
                      onClick={() => abrirPermisos(p)}
                    >
                      <FaKey />
                    </button>

                    <button
                      className="btn-icon eliminar"
                      title="Eliminar"
                      onClick={() => eliminarPerfil(p.idPerfil)}
                    >
                      <FaTrash />
                    </button>

                    <button
                      className={`btn-icon estado ${
                        p.estado ? "activo" : "inactivo"
                      }`}
                      title={p.estado ? "Desactivar" : "Activar"}
                      onClick={() => cambiarEstado(p.idPerfil)}
                    >
                      {p.estado ? <FaToggleOn /> : <FaToggleOff />}
                    </button>
                  </div>
                </td>
              </tr>
            ))
          )}
        </tbody>
      </table>

      {/* MODAL PERFIL */}
      {showModal && (
        <div className="modal-overlay" onClick={() => setShowModal(false)}>
          <div className="modal" onClick={(e) => e.stopPropagation()}>
            <h3>
              {perfilActual.idPerfil ? "Editar Perfil" : "Agregar Perfil"}
            </h3>
            <form onSubmit={handleSubmit}>
              <input
                type="text"
                name="nombrePerfil"
                placeholder="Nombre del perfil"
                value={perfilActual.nombrePerfil}
                onChange={handleChange}
                required
              />
              <input
                type="text"
                name="descripcion"
                placeholder="Descripción"
                value={perfilActual.descripcion}
                onChange={handleChange}
              />
              <div className="modal-buttons">
                <button
                  type="button"
                  className="btn-cancelar"
                  onClick={() => setShowModal(false)}
                >
                  Cancelar
                </button>
                <button type="submit" className="btn-guardar">
                  Guardar
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

{/* MODAL PERMISOS */}
{showPermisos && (
  <div className="modal-overlay" onClick={() => setShowPermisos(false)}>
    <div className="modal modal-permisos" onClick={(e) => e.stopPropagation()}>
      
      <div className="modal-header">
        <h3>Permisos</h3>
        <span className="perfil-nombre">{perfilActual.nombrePerfil}</span>
      </div>

      <div className="permisos-grid">
        {modulos.map((m) => (
          <label key={m.idModulo} className="permiso-card">
            <input
              type="checkbox"
              checked={permisos.includes(m.idModulo)}
              onChange={() => togglePermiso(m.idModulo)}
            />
            <span className="check-custom"></span>
            <span className="permiso-texto">{m.nombreModulo}</span>
          </label>
        ))}
      </div>

      <div className="modal-buttons permisos-actions">
        <button
          className="btn-cancelar"
          onClick={() => setShowPermisos(false)}
        >
          Cancelar
        </button>
        <button className="btn-guardar" onClick={guardarPermisos}>
          Guardar permisos
        </button>
      </div>
    </div>
  </div>
)}


      {notificacion.mensaje && (
        <div className={`notificacion ${notificacion.tipo}`}>
          {notificacion.mensaje}
        </div>
      )}

      {error && <p className="error">{error}</p>}
    </div>
  );
}
