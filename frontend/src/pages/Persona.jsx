import { useEffect, useState } from "react";
import api from "../api/axios";
import "./Perfiles.css"; 
import { FaEdit, FaTrash, FaPlus, FaSearch } from "react-icons/fa";


export default function Personas() {
  const [personas, setPersonas] = useState([]);
  const [error, setError] = useState(null);
  const [showModal, setShowModal] = useState(false);
  const [buscar, setBuscar] = useState("");

  const [page, setPage] = useState(0);
  const [size] = useState(8);
  const [totalPages, setTotalPages] = useState(0);

  const [personaActual, setPersonaActual] = useState({
    nombre: "",
    apellidos: "",
    dni: "",
    telefono: "",
    correo: ""
  });
  const [notificacion, setNotificacion] = useState({ mensaje: "", tipo: "" });

  useEffect(() => {
    cargarPersonas();
  }, [page]);


  const cargarPersonas = async () => {
    try {
      const res = await api.get(`/personas/paginado?page=${page}&size=${size}`);
      setPersonas(res.data.content);
      setTotalPages(res.data.totalPages);
    } catch (err) {
      console.error(err);
      setError("No se pudieron cargar las personas");
    }
  };

  const mostrarNotificacion = (mensaje, tipo = "success") => {
    setNotificacion({ mensaje, tipo });
    setTimeout(() => setNotificacion({ mensaje: "", tipo: "" }), 2500);
  };

  const eliminarPersona = async (id) => {
    if (window.confirm("¿Desea eliminar esta persona?")) {
      try {
        await api.delete(`/personas/${id}`);
        cargarPersonas();
        mostrarNotificacion("Persona eliminada ❌", "error");
      } catch {
        mostrarNotificacion("Error al eliminar persona ❌", "error");
      }
    }
  };

  const handleChange = (e) => {
    const { name, value } = e.target;

    // Validar DNI y teléfono solo números y longitud
    if (name === "dni") {
      const valorFiltrado = value.replace(/\D/g, "").slice(0, 8); // solo números y max 8
      setPersonaActual({ ...personaActual, [name]: valorFiltrado });
      return;
    }
    if (name === "telefono") {
      const valorFiltrado = value.replace(/\D/g, "").slice(0, 9); // solo números y max 9
      setPersonaActual({ ...personaActual, [name]: valorFiltrado });
      return;
    }

    setPersonaActual({ ...personaActual, [name]: value });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      if (personaActual.idPersona) {
        await api.put(`/personas/${personaActual.idPersona}`, personaActual);
        mostrarNotificacion("Persona actualizada ✅");
      } else {
        await api.post("/personas", personaActual);
        mostrarNotificacion("Persona agregada ✅");
      }
      setPersonaActual({ nombre: "", apellidos: "", dni: "", telefono: "", correo: "" });
      setShowModal(false);
      cargarPersonas();
    } catch {
      mostrarNotificacion("Error al guardar persona ❌", "error");
    }
  };

  const editarPersona = (persona) => {
    setPersonaActual(persona);
    setShowModal(true);
  };

  // Filtrado: si el valor del buscar es solo números, se filtra por DNI también
  const buscarFiltrado = personas.filter((p) => {
    const texto = buscar.toLowerCase();
    return (
      p.nombre.toLowerCase().includes(texto) ||
      p.dni.includes(texto)
    );
  });

  // Validar búsqueda para aceptar solo números para DNI
  const handleBuscarChange = (e) => {
    const valor = e.target.value;
    const valorFiltrado = valor.replace(/[^0-9a-zA-Z]/g, ""); // permite números y letras
    setBuscar(valorFiltrado);
  };

  return (
    <div className="perfiles-container">
      <h2 className="titulo">Gestión de Personas</h2>

<div className="buscador-agregar">

  <div className="buscador-wrapper">
    <input
      type="text"
      placeholder="Buscar por nombre o DNI..."
      value={buscar}
      onChange={handleBuscarChange}
      className="input-buscar"
    />
  </div>

  <button
    className="btn-agregar"
    onClick={() => {
      setShowModal(true);
      setPersonaActual({ nombre: "", apellidos: "", dni: "", telefono: "", correo: "" });
    }}
  >
    <FaPlus className="icono-agregar" />
    Agregar Persona
  </button>

</div>


      <table className="tabla-perfiles">
        <thead>
          <tr>
            <th>Nombre</th>
            <th>Apellidos</th>
            <th>DNI</th>
            <th>Teléfono</th>
            <th>Correo</th>
            <th>Acción</th>
          </tr>
        </thead>
        <tbody>
          {buscarFiltrado.length === 0 ? (
            <tr>
              <td colSpan="6" className="sin-perfiles">No hay personas</td>
            </tr>
          ) : (
            buscarFiltrado.map((p) => (
              <tr key={p.idPersona}>
                <td>{p.nombre}</td>
                <td>{p.apellidos}</td>
                <td>{p.dni}</td>
                <td>{p.telefono}</td>
                <td>{p.correo}</td>
<td>
  <div className="acciones">
    <button
      className="btn-icon editar"
      title="Editar"
      onClick={() => editarPersona(p)}
    >
      <FaEdit />
    </button>

    <button
      className="btn-icon eliminar"
      title="Eliminar"
      onClick={() => eliminarPersona(p.idPersona)}
    >
      <FaTrash />
    </button>
  </div>
</td>

              </tr>
            ))
          )}
        </tbody>
      </table>
      {/* 🔹 PAGINADOR ABAJO */}
      <div className="paginacion">
        <button disabled={page === 0} onClick={() => setPage(page - 1)}>
          ◀ Anterior
        </button>

        <span>
          Página {page + 1} de {totalPages}
        </span>

        <button disabled={page + 1 >= totalPages} onClick={() => setPage(page + 1)}>
          Siguiente ▶
        </button>
      </div>

      {/* Modal */}
      {showModal && (
        <div className="modal-overlay" onClick={() => setShowModal(false)}>
          <div className="modal" onClick={(e) => e.stopPropagation()}>
            <h3>{personaActual.idPersona ? "Editar Persona" : "Agregar Persona"}</h3>
            <form onSubmit={handleSubmit}>
              <input
                type="text"
                name="nombre"
                placeholder="Nombre"
                value={personaActual.nombre}
                onChange={handleChange}
                required
              />
              <input
                type="text"
                name="apellidos"
                placeholder="Apellidos"
                value={personaActual.apellidos}
                onChange={handleChange}
                required
              />
              <input
                type="text"
                name="dni"
                placeholder="DNI (8 dígitos)"
                value={personaActual.dni}
                onChange={handleChange}
                required
              />
              <input
                type="text"
                name="telefono"
                placeholder="Teléfono (9 dígitos)"
                value={personaActual.telefono}
                onChange={handleChange}
              />
              <input
                type="email"
                name="correo"
                placeholder="Correo"
                value={personaActual.correo}
                onChange={handleChange}
                required
              />
              <div className="modal-buttons">
                <button type="button" className="btn-cancelar" onClick={() => setShowModal(false)}>Cancelar</button>
                <button type="submit" className="btn-guardar">Guardar</button>
              </div>
            </form>
          </div>
        </div>
      )}

      {notificacion.mensaje && (
        <div className={`notificacion ${notificacion.tipo}`}>
          {notificacion.mensaje}
        </div>
      )}
    </div>
  );
}
