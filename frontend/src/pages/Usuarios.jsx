import { useEffect, useState } from "react";
import api from "../api/axios";
import "./Usuarios.css";
import { FaEdit, FaTrash, FaToggleOn, FaToggleOff, FaSearch, FaPlus } from "react-icons/fa";




export default function Usuarios() {

  const [usuarios, setUsuarios] = useState([]);
  const [personas, setPersonas] = useState([]);
  const [perfiles, setPerfiles] = useState([]);

  const [showModal, setShowModal] = useState(false);
  const [personaSeleccionada, setPersonaSeleccionada] = useState(null);

  const [buscarUsuario, setBuscarUsuario] = useState("");

  const [usuarioActual, setUsuarioActual] = useState({
    idUsuario: null,
    usuario: "",
    password: "",
    dniPersona: "",
    idPerfil: "",
    estado: true
  });

  const [page, setPage] = useState(0);
  const [size] = useState(8);
  const [totalPages, setTotalPages] = useState(0);

 
  const [notificacion, setNotificacion] = useState({
    visible: false,
    mensaje: "",
    tipo: "success"
  });

  const mostrarNotificacion = (mensaje, tipo = "success") => {
    setNotificacion({ visible: true, mensaje, tipo });
    setTimeout(() => setNotificacion({ visible: false, mensaje: "", tipo }), 3000);
  };


useEffect(() => {
  cargarUsuarios(page);
}, [page]);

useEffect(() => {
  cargarPersonas();
  cargarPerfiles();
}, []);


  const cargarUsuarios = async (pagina = 0) => {
    const res = await api.get("/usuarios/paginado", {
      params: { page: pagina, size }
    });

    setUsuarios(res.data.content);
    setTotalPages(res.data.totalPages);
    setPage(res.data.number);
  };
  const cargarPersonas = async () => {
    const res = await api.get("/personas");
    setPersonas(res.data);
  };

  const cargarPerfiles = async () => {
    const res = await api.get("/perfiles/activos"); 
    setPerfiles(res.data);
  };

  /* =====================
     BUSCAR PERSONA POR DNI
  ====================== */
  const buscarPersonaPorDNI = () => {
    const persona = personas.find(p => p.dni === usuarioActual.dniPersona);

    if (persona) {
      setPersonaSeleccionada(persona);
      mostrarNotificacion("Persona encontrada");
    } else {
      setPersonaSeleccionada(null);
      mostrarNotificacion("Persona no encontrada", "error");
    }
  };

  /* =====================
     BUSCAR USUARIO POR NOMBRE
  ====================== */
const buscarUsuarioPorNombre = async () => {
  if (!buscarUsuario) return;

  try {
    // Cambiamos la URL para que coincida con el backend
    const res = await api.get(`/usuarios/nombre/${buscarUsuario}`);
    setUsuarios(res.data ? [res.data] : []);
    mostrarNotificacion("Usuario encontrado");
  } catch {
    mostrarNotificacion("Usuario no encontrado", "error");
  }
};
useEffect(() => {
  const fetchUsuario = async () => {
    if (!buscarUsuario) {
      // Si no hay texto en el input, cargamos todos los usuarios
      cargarUsuarios();
      return;
    }

    try {
      const res = await api.get(`/usuarios/nombre/${buscarUsuario}`);
      setUsuarios(res.data ? [res.data] : []);
    } catch {
      setUsuarios([]);
    }
  };

  // Para no llamar la API en cada letra de manera instantánea, usamos un pequeño debounce
  const delayDebounce = setTimeout(fetchUsuario, 500);

  return () => clearTimeout(delayDebounce); // limpia el timeout si el usuario sigue escribiendo
}, [buscarUsuario]);


  /* =====================
     GUARDAR USUARIO
  ====================== */
const handleSubmit = async (e) => {
  e.preventDefault();

  if (!personaSeleccionada) {
    mostrarNotificacion("Debe buscar una persona", "error");
    return;
  }

  // Validar contraseña
  if (!usuarioActual.idUsuario || usuarioActual.password) {
    if (!validarContrasena(usuarioActual.password)) {
      mostrarNotificacion(
        "La contraseña debe tener mínimo 8 caracteres, al menos 1 mayúscula y 1 número",
        "error"
      );
      return;
    }
  }

  const payload = {
    usuario: usuarioActual.usuario,
    password: usuarioActual.password,
    idPersona: personaSeleccionada.idPersona,
    idPerfil: Number(usuarioActual.idPerfil),
    estado: usuarioActual.estado
  };

  try {
    if (usuarioActual.idUsuario) {
      await api.put(`/usuarios/${usuarioActual.idUsuario}`, payload);
      mostrarNotificacion("Usuario actualizado correctamente");
    } else {
      await api.post("/usuarios", payload);
      mostrarNotificacion("Usuario creado correctamente");
    }

    cerrarModal();
    cargarUsuarios();
  } catch {
    mostrarNotificacion("Error al guardar usuario", "error");
  }
};

const validarContrasena = (password) => {
  // Al menos 8 caracteres, una mayúscula, un número
  const regex = /^(?=.*[A-Z])(?=.*\d).{8,}$/;
  return regex.test(password);
};

  /* =====================
     ACTIVAR / DESACTIVAR
  ====================== */
  const cambiarEstado = async (id) => {
    try {
      await api.put(`/usuarios/estado/${id}`);
      mostrarNotificacion("Estado actualizado");
      cargarUsuarios();
    } catch {
      mostrarNotificacion("Error al cambiar estado", "error");
    }
  };

  /* =====================
     ELIMINAR
  ====================== */
  const eliminarUsuario = async (id) => {
    if (!window.confirm("¿Seguro de eliminar usuario?")) return;

    try {
      await api.delete(`/usuarios/${id}`);
      mostrarNotificacion("Usuario eliminado");
      cargarUsuarios();
    } catch {
      mostrarNotificacion("Error al eliminar", "error");
    }
  };

  /* =====================
     EDITAR
  ====================== */
  const editarUsuario = (u) => {
    setUsuarioActual({
      idUsuario: u.idUsuario,
      usuario: u.usuario,
      password: "",
      dniPersona: u.persona?.dni || "",
      idPerfil: u.perfil?.idPerfil || "",
      estado: u.estado
    });

    setPersonaSeleccionada(u.persona);
    setShowModal(true);
  };

  const cerrarModal = () => {
    setShowModal(false);
    setPersonaSeleccionada(null);
    setUsuarioActual({
      idUsuario: null,
      usuario: "",
      password: "",
      dniPersona: "",
      idPerfil: "",
      estado: true
    });
  };

  return (
    <div className="usuarios-container">

      <h2 className="titulo-usuarios">Gestión de Usuarios</h2>

      {/* BUSCADOR */}
      <div className="buscador-agregar-usuarios">
        <input
          className="input-buscar-usuarios"
          placeholder="Buscar usuario..."
          value={buscarUsuario}
          onChange={e => setBuscarUsuario(e.target.value)}
        />

        <button className="btn-agregar-usuario" onClick={() => setShowModal(true)}>
            <FaPlus className="icono-agregar" />
          Nuevo Usuario
        </button>
      </div>

      {/* TABLA */}
      <table className="tabla-usuarios">
        <thead>
          <tr>
            <th>Usuario</th>
            <th>Persona</th>
            <th>Perfil</th>
            <th>Estado</th>
            <th>Acciones</th>
          </tr>
        </thead>

        <tbody>
          {usuarios.map(u => (
            <tr key={u.idUsuario} className={!u.estado ? "inactivo" : ""}>
              <td>{u.usuario}</td>
              <td>{u.persona?.nombre} {u.persona?.apellidos}</td>
              <td>{u.perfil?.nombrePerfil}</td>
<td>
  <span className={`estado-badge ${u.estado ? "activo" : "inactivo"}`}>
    {u.estado ? "Activo" : "Inactivo"}
  </span>
</td>

<td>
  <div className="acciones">
    <button
      className="btn-icon editar"
      title="Editar"
      onClick={() => editarUsuario(u)}
    >
      <FaEdit />
    </button>

    <button
      className="btn-icon eliminar"
      title="Eliminar"
      onClick={() => eliminarUsuario(u.idUsuario)}
    >
      <FaTrash />
    </button>

    <button
      className={`btn-icon estado ${u.estado ? "activo" : "inactivo"}`}
      title={u.estado ? "Desactivar" : "Activar"}
      onClick={() => cambiarEstado(u.idUsuario)}
    >
      {u.estado ? <FaToggleOn /> : <FaToggleOff />}
    </button>
  </div>
</td>

            </tr>
          ))}
        </tbody>
      </table>

            {/* PAGINACIÓN */}
      {!buscarUsuario && (
        <div className="paginacion">
          <button disabled={page === 0} onClick={() => setPage(page - 1)}>
            ⬅ Anterior
          </button>

          <span>Página {page + 1} de {totalPages}</span>

          <button
            disabled={page + 1 >= totalPages}
            onClick={() => setPage(page + 1)}
          >
            Siguiente ➡
          </button>
        </div>
      )}
{showModal && (
  <div className="modal-overlay-usuarios">

    <div className="modal-usuarios">
      <h3 className="modal-title">
        {usuarioActual.idUsuario ? "Editar Usuario" : "Nuevo Usuario"}
      </h3>

      <form onSubmit={handleSubmit}>

        {/* ===== SECCIÓN USUARIO ===== */}
        <div className="modal-section">
          <label>Usuario</label>
          <input
            placeholder="Usuario"
            value={usuarioActual.usuario}
            onChange={e =>
              setUsuarioActual({ ...usuarioActual, usuario: e.target.value })
            }
            required
          />

          <label>Contraseña</label>
          <input
            type="password"
            placeholder="Contraseña"
            value={usuarioActual.password}
            onChange={e =>
              setUsuarioActual({ ...usuarioActual, password: e.target.value })
            }
          />

          <small className="password-hint">
            🔒 Contraseña segura: mínimo 8 caracteres, 1 mayúscula y 1 número
          </small>
        </div>

        {/* ===== SECCIÓN PERSONA ===== */}
        <div className="modal-section">
          <label>DNI de la Persona</label>

          <div className="dni-buscar-container">
            <input
            placeholder="Ingrese DNI"
            value={usuarioActual.dniPersona}
            onChange={e =>
              setUsuarioActual({
                ...usuarioActual,
                dniPersona: e.target.value.replace(/\D/, "").slice(0, 8) 
                })
                }
                />

            <button
              type="button"
              className="btn-buscar-persona"
              onClick={buscarPersonaPorDNI}
            >
              Buscar
            </button>
          </div>

          {personaSeleccionada && (
            <div className="persona-card">
              <span className="persona-label">Persona encontrada</span>
              <strong>
                {personaSeleccionada.nombre} {personaSeleccionada.apellidos}
              </strong>
            </div>
          )}
        </div>

        {/* ===== SECCIÓN PERFIL ===== */}
        <div className="modal-section">
          <label>Perfil</label>
          <select
            value={usuarioActual.idPerfil}
            onChange={e =>
              setUsuarioActual({ ...usuarioActual, idPerfil: e.target.value })
            }
            required
          >
            <option value="">Seleccione perfil</option>
            {perfiles.map(p => (
              <option key={p.idPerfil} value={p.idPerfil}>
                {p.nombrePerfil}
              </option>
            ))}
          </select>
        </div>

        {/* ===== BOTONES ===== */}
        <div className="modal-buttons-usuarios">
          <button type="submit" className="btn-guardar-usuario">
            Guardar
          </button>
          <button
            type="button"
            className="btn-cancelar-usuario"
            onClick={cerrarModal}
          >
            Cancelar
          </button>
        </div>

      </form>
    </div>

  </div>
)}
      {/* NOTIFICACIONES */}
      {notificacion.visible && (
        <div className={`notificacion-usuario ${notificacion.tipo}`}>
          {notificacion.mensaje}
        </div>
      )}

    </div>
  );
}
