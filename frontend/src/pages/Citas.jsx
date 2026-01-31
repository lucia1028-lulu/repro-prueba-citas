import { useEffect, useState } from "react";
import axios from "axios";
import { FaEdit, FaTrash, FaCalendarAlt, FaPlus, FaSearch } from "react-icons/fa";
import "./Citas.css";

export default function Citas() {
  const [citas, setCitas] = useState([]);
  const [buscar, setBuscar] = useState("");
  const [mostrarModal, setMostrarModal] = useState(false);
  const [datosModal, setDatosModal] = useState({
    id: null,
    identificadorCliente: "",
    idAbogado: "",
    fecha: "",
    hora: "",
    motivo: "",
  });
const [listaAbogadosCoincidencias, setListaAbogadosCoincidencias] = useState([]);

  const [clientes, setClientes] = useState([]); 
  const [clienteSeleccionado, setClienteSeleccionado] = useState(null);

  const [abogados, setAbogados] = useState([]); 
  const [abogadoSeleccionado, setAbogadoSeleccionado] = useState(null);

  const [notificacion, setNotificacion] = useState({
    visible: false,
    mensaje: "",
    tipo: "success"
  });
// ===== PAGINACIÓN =====
const [page, setPage] = useState(0);      // página actual
const [size] = useState(6);               // cantidad de citas por página
const [totalPages, setTotalPages] = useState(0); // total de páginas

  // ================== CARGAR CITAS ==================
const cargarCitas = async (pagina = page, tamaño = size) => {
  try {
    const res = await axios.get(`http://localhost:8080/api/citas?pagina=${pagina}&tamaño=${tamaño}`);
    setCitas(res.data.content || []);
    setTotalPages(res.data.totalPages || 1);
    setPage(pagina);
  } catch (err) {
    console.error(err);
    mostrarNotificacion("Error al cargar las citas ❌", "error");
  }
};


  // ================== CARGAR CLIENTES ==================
  const cargarClientes = async () => {
    try {
      const res = await axios.get("http://localhost:8080/api/clientes");
      setClientes(res.data);
    } catch (err) {
      console.error(err);
      mostrarNotificacion("Error al cargar clientes ❌", "error");
    }
  };

  // ================== CARGAR ABOGADOS ==================
const cargarAbogados = async () => {
  try {
    const res = await axios.get("http://localhost:8080/api/usuarios/abogados");
    setAbogados(res.data);
  } catch (err) {
    console.error(err);
    mostrarNotificacion("Error al cargar abogados ❌", "error");
  }
};


useEffect(() => {
  cargarCitas(); // ya usa page y size por defecto
  cargarClientes();
  cargarAbogados();
}, []);


  // ================== NOTIFICACIONES ==================
  const mostrarNotificacion = (mensaje, tipo = "success") => {
    setNotificacion({ visible: true, mensaje, tipo });
    setTimeout(() => setNotificacion({ visible: false, mensaje: "", tipo }), 3000);
  };

  // ================== GUARDAR / ACTUALIZAR ==================
  const guardarCita = async () => {
    if (!clienteSeleccionado) {
      mostrarNotificacion("Debe buscar y seleccionar un cliente ❌", "error");
      return;
    }
    if (!abogadoSeleccionado) {
      mostrarNotificacion("Debe buscar y seleccionar un abogado ❌", "error");
      return;
    }

    try {
      if (datosModal.id) {
        await axios.put(`http://localhost:8080/api/citas/${datosModal.id}`, {
          fecha: datosModal.fecha,
          hora: datosModal.hora,
          motivo: datosModal.motivo,
          idCliente: clienteSeleccionado.idCliente,
          idAbogado: abogadoSeleccionado.idUsuario
        });
        mostrarNotificacion("Cita actualizada ✅");
      } else {
        await axios.post("http://localhost:8080/api/citas", {
          cliente: clienteSeleccionado,  
          abogado: abogadoSeleccionado,   
          fecha: datosModal.fecha,
          hora: datosModal.hora,
          motivo: datosModal.motivo
        });

        mostrarNotificacion("Cita creada ✅");
      }

      cerrarModal();
      cargarCitas();
    } catch (err) {
      console.error(err);
      mostrarNotificacion("Error al guardar la cita ❌", "error");
    }
  };

  // ================== ELIMINAR ==================
  const eliminarCita = async (id) => {
    if (!window.confirm("¿Desea eliminar esta cita?")) return;
    try {
      await axios.delete(`http://localhost:8080/api/citas/${id}`);
      cargarCitas();
      mostrarNotificacion("Cita eliminada ❌", "error");
    } catch (err) {
      console.error(err);
      mostrarNotificacion("Error al eliminar la cita ❌", "error");
    }
  };

  // ================== FILTRAR CITAS ==================
const filtrarCitas = async () => {
  try {
    const res = await axios.get(
      `http://localhost:8080/api/citas/filtrar?pagina=0&tamaño=10&idCliente=${idCliente}&idAbogado=${idAbogado}&estado=${estado}`
    );
    setCitas(res.data.content); // <-- content contiene las citas
  } catch (err) {
    console.error(err);
    mostrarNotificacion("Error al filtrar las citas ❌", "error");
  }
};
// ================== FILTRAR LOCALMENTE ==================
const citasFiltradas = citas.filter(c =>
  (c.cliente?.dni?.toLowerCase().includes(buscar.toLowerCase()) || 
   c.cliente?.ruc?.toLowerCase().includes(buscar.toLowerCase()))
);


  // ================== BUSCAR CLIENTE ==================
const buscarCliente = async () => {
  const identificador = datosModal.identificadorCliente?.trim();
  if (!identificador) return;

  try {
    const res = await axios.get(
      `http://localhost:8080/api/clientes/buscar?identificador=${encodeURIComponent(identificador)}`
    );
    setClienteSeleccionado(res.data);
    mostrarNotificacion("Cliente encontrado ✅");
  } catch (err) {
    console.error(err);
    setClienteSeleccionado(null);
    mostrarNotificacion("Cliente no encontrado ❌", "error");
  }
};


  // ================== BUSCAR ABOGADO ==================
const buscarAbogado = async () => {
  const identificador = datosModal.idAbogado?.trim();
  if (!identificador) return;

  try {
const res = await axios.get(
  `http://localhost:8080/api/usuarios/abogados/buscar?identificador=${encodeURIComponent(identificador)}`
);


    if (res.data.length === 0) {
      setAbogadoSeleccionado(null);
      setListaAbogadosCoincidencias([]);
      mostrarNotificacion("Abogado no encontrado ❌", "error");
    } else if (res.data.length === 1) {
      setAbogadoSeleccionado(res.data[0]);
      setListaAbogadosCoincidencias([]);
      mostrarNotificacion("Abogado encontrado ✅");
    } else {
      setAbogadoSeleccionado(null);
      setListaAbogadosCoincidencias(res.data);
      mostrarNotificacion(`Se encontraron ${res.data.length} abogados. Seleccione uno ✅`, "success");
    }
  } catch (err) {
    console.error(err);
    setAbogadoSeleccionado(null);
    setListaAbogadosCoincidencias([]);
    mostrarNotificacion("Error al buscar abogados ❌", "error");
  }
};



  // ================== CERRAR MODAL ==================
  const cerrarModal = () => {
    setMostrarModal(false);
    setClienteSeleccionado(null);
    setAbogadoSeleccionado(null);
    setDatosModal({
      id: null,
      identificadorCliente: "",
      idAbogado: "",
      fecha: "",
      hora: "",
      motivo: "",
    });
  };

  return (
    <div className="citas-container">
      <h2 className="titulo"><FaCalendarAlt /> Gestión de Citas</h2>

      <div className="buscador-agregar">
        <input
          type="text"
          placeholder="Buscar por DNI o RUC..."
          value={buscar}
          onChange={e => setBuscar(e.target.value)}
        />
        <button onClick={() => setMostrarModal(true)}>
          <FaPlus /> Agregar Cita
        </button>
      </div>

      <table className="tabla-citas">
        <thead>
          <tr>
            <th>Cliente</th>
            <th>DNI / RUC</th>
            <th>Abogado</th>
            <th>Fecha</th>
            <th>Hora</th>
            <th>Motivo</th>
            <th>Estado</th>
            <th>Acciones</th>
          </tr>
        </thead>
        <tbody>
          {citasFiltradas.length === 0 ? (
            <tr>
              <td colSpan="7" style={{ textAlign: "center" }}>No se encontraron citas</td>
            </tr>
          ) : (
            citasFiltradas.map(cita => (
              <tr key={cita.idCita}>
                <td>
                    {cita.cliente?.tipoCliente === "PERSONA"
                    ? `${cita.cliente?.nombre} ${cita.cliente?.apellidos}`
                    : cita.cliente?.razonSocial}
                    </td>

                <td>{cita.cliente?.dni || cita.cliente?.ruc}</td>
                <td>{cita.abogado ? `${cita.abogado.nombre} ${cita.abogado.apellidos || ""}` : ""}</td>

                <td>{cita.fecha}</td>
                <td>{cita.hora}</td>
                <td>{cita.motivo}</td>
                <td>{cita.estado}</td>
                <td>
                  <button onClick={() => {
                    setDatosModal({
                      id: cita.idCita,
                      identificadorCliente: cita.cliente?.dni || cita.cliente?.ruc,
                      idAbogado: cita.abogado?.idUsuario,
                      fecha: cita.fecha,
                      hora: cita.hora,
                      motivo: cita.motivo
                    });
                    setClienteSeleccionado(cita.cliente);
                    setAbogadoSeleccionado(cita.abogado);
                    setMostrarModal(true);
                  }}><FaEdit /></button>
                  <button onClick={() => eliminarCita(cita.idCita)}><FaTrash /></button>
                </td>
              </tr>
            ))
          )}
        </tbody>
      </table>
      
      <div className="paginacion">
        <button 
        disabled={page === 0} 
        onClick={() => cargarCitas(page - 1)}>
          ⬅ Anterior
          </button>
          <span>Página {page + 1} de {totalPages}</span>
          <button 
          disabled={page + 1 >= totalPages} 
          onClick={() => cargarCitas(page + 1)}
          >
            Siguiente ➡
            </button>
            </div>


      {/* ===== MODAL ===== */}
      {mostrarModal && (
        <div className="modal-overlay" onClick={cerrarModal}>
          <div className="modal" onClick={e => e.stopPropagation()}>
            <h3>{datosModal.id ? "Editar Cita" : "Nueva Cita"}</h3>
<div className="modal-buscadores">
  {/* BUSCAR CLIENTE */}
  <div className="modal-section">
    <label>DNI o RUC del cliente</label>
    <div className="dni-buscar-container">
      <input
        type="text"
        placeholder="Ingrese DNI o RUC"
        value={datosModal.identificadorCliente}
        onChange={e => setDatosModal({ ...datosModal, identificadorCliente: e.target.value })}
      />
      <button type="button" className="btn-buscar" onClick={buscarCliente}>
        <FaSearch /> Buscar
      </button>
    </div>
    {clienteSeleccionado && (
      <div className="persona-card">
        <span className="persona-label">Cliente encontrado</span>
        <strong>
          {clienteSeleccionado.tipoCliente === "PERSONA"
            ? `${clienteSeleccionado.nombre} ${clienteSeleccionado.apellidos}`
            : clienteSeleccionado.razonSocial}
        </strong>
        <small>{clienteSeleccionado.dni || clienteSeleccionado.ruc}</small>
      </div>
    )}
  </div>
{/* ===== BUSCAR ABOGADO ===== */}
<div className="modal-section">
  <label>Abogado</label>
  <div className="dni-buscar-container">
    <input
      type="text"
      placeholder="Ingrese nombre o DNI del abogado"
      value={datosModal.idAbogado}
      onChange={e => setDatosModal({ ...datosModal, idAbogado: e.target.value })}
    />
    <button type="button" className="btn-buscar" onClick={buscarAbogado}>
      <FaSearch /> Buscar
    </button>
  </div>

  {/* ===== Lista de coincidencias ===== */}
  {listaAbogadosCoincidencias.length > 0 && (
    <div className="lista-abogados">
      <p>Seleccione un abogado:</p>
      <ul>
        {listaAbogadosCoincidencias.map(ab => (
          <li
            key={ab.idUsuario}
            onClick={() => {
              setAbogadoSeleccionado(ab);
              setListaAbogadosCoincidencias([]);
            }}
          >
            {ab.nombre} {ab.apellidos} - DNI: {ab.dni}
          </li>
        ))}
      </ul>
    </div>
  )}

  {/* ===== Tarjeta de abogado seleccionado ===== */}
  {abogadoSeleccionado && (
    <div className="persona-card">
      <span className="persona-label">Abogado seleccionado</span>
      <strong>{abogadoSeleccionado.nombre} {abogadoSeleccionado.apellidos}</strong>
      <small>DNI: {abogadoSeleccionado.dni}</small>
    </div>
  )}
</div>

</div>


            {/* DATOS DE LA CITA */}
            <div className="modal-section">
              <label>Fecha</label>
              <input
                type="date"
                value={datosModal.fecha}
                onChange={e => setDatosModal({ ...datosModal, fecha: e.target.value })}
              />
              <label>Hora</label>
              <input
                type="time"
                value={datosModal.hora}
                onChange={e => setDatosModal({ ...datosModal, hora: e.target.value })}
              />
              <label>Motivo</label>
              <input
                type="text"
                value={datosModal.motivo}
                onChange={e => setDatosModal({ ...datosModal, motivo: e.target.value })}
              />
            </div>

            {/* BOTONES */}
            <div className="modal-buttons">
              <button onClick={cerrarModal}>Cancelar</button>
              <button onClick={guardarCita}>{datosModal.id ? "Actualizar" : "Guardar"}</button>
            </div>
          </div>
        </div>
      )}

      {/* NOTIFICACIÓN */}
      {notificacion.visible && (
        <div className={`notificacion ${notificacion.tipo}`}>
          {notificacion.mensaje}
        </div>
      )}
    </div>
  );
}
