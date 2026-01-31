import { useEffect, useState } from "react";
import api from "../api/axios";
import "./Clientes.css";
import { FaEdit, FaTrash } from "react-icons/fa";
import { FaFileExcel } from "react-icons/fa";


export default function Cliente() {

  const [clientes, setClientes] = useState([]);
  const [personas, setPersonas] = useState([]);

  const [showModal, setShowModal] = useState(false);
  const [buscar, setBuscar] = useState("");
  const [fechaDesde, setFechaDesde] = useState("");
  const [fechaHasta, setFechaHasta] = useState("");
  const [estado, setEstado] = useState("");
  const [tipoClienteFiltro, setTipoClienteFiltro] = useState("");



  const [personaSeleccionada, setPersonaSeleccionada] = useState(null);

  const [clienteActual, setClienteActual] = useState({
    idCliente: null,
    tipoCliente: "PERSONA",
    dniPersona: "",
    razonSocial: "",
    ruc: "",
    telefono: "",
    correo: ""
  });

  const [page, setPage] = useState(0);
  const [size] = useState(5);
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
    cargarClientes();
  }, [page]);

  useEffect(() => {
    cargarPersonas();
  }, []);

const cargarClientes = async (pagina = page) => {
  const res = await api.get("/clientes", {
    params: {
      page: pagina,
      size,
      fechaDesde: fechaDesde || null,
      fechaHasta: fechaHasta || null,
      estado: estado !== "" ? estado : null,
      tipoCliente: tipoClienteFiltro || null
    }
  });

  setClientes(res.data.content);
  setTotalPages(res.data.totalPages);
  setPage(pagina);
};

const exportarExcel = async () => {
  try {
    const res = await api.get("/clientes/exportar-excel", {
      responseType: "blob",
      params: {
        fechaDesde: fechaDesde || null,
        fechaHasta: fechaHasta || null,
        estado:
          estado === ""
            ? null
            : estado === "true"
            ? true
            : false,
        tipoCliente: tipoClienteFiltro || null
      }
    });

    const url = window.URL.createObjectURL(new Blob([res.data]));
    const link = document.createElement("a");
    link.href = url;
    link.setAttribute("download", "clientes.xlsx");
    document.body.appendChild(link);
    link.click();
    link.remove();
  } catch (error) {
    mostrarNotificacion("Error al exportar Excel", "error");
  }
};



  const cargarPersonas = async () => {
    const res = await api.get("/personas");
    setPersonas(res.data);
  };

  /* =======================
     BUSCAR PERSONA POR DNI
  ======================== */
  const buscarPersonaPorDNI = () => {
    const persona = personas.find(p => p.dni === clienteActual.dniPersona);

    if (persona) {
      setPersonaSeleccionada(persona);
      mostrarNotificacion("Persona encontrada");
    } else {
      setPersonaSeleccionada(null);
      mostrarNotificacion("Persona no encontrada", "error");
    }
  };

  /* =======================
     GUARDAR CLIENTE
  ======================== */
const handleSubmit = async (e) => {
  e.preventDefault();

  try {
    // ===============================
    // VALIDACIONES
    // ===============================
    if (clienteActual.tipoCliente === "PERSONA") {
      // Verificar que se haya seleccionado la persona
      if (!personaSeleccionada) {
        mostrarNotificacion("Debe buscar una persona por DNI", "error");
        return;
      }

      // Validar DNI: 8 dígitos
      if (!/^\d{8}$/.test(clienteActual.dniPersona)) {
        mostrarNotificacion("DNI debe tener 8 dígitos numéricos", "error");
        return;
      }

    } else {
      // EMPRESA
      // Validar RUC: 11 dígitos
      if (!/^\d{11}$/.test(clienteActual.ruc)) {
        mostrarNotificacion("RUC debe tener 11 dígitos numéricos", "error");
        return;
      }

      // Validar Teléfono: opcional, pero si está, debe ser 9 dígitos
      if (clienteActual.telefono && !/^\d{9}$/.test(clienteActual.telefono)) {
        mostrarNotificacion("Teléfono debe tener 9 dígitos numéricos", "error");
        return;
      }
    }

    // ===============================
    // PROCESO DE GUARDADO
    // ===============================
    if (clienteActual.tipoCliente === "PERSONA") {
      if (!clienteActual.idCliente) {
        await api.post("/clientes/persona", {
          idPersona: personaSeleccionada.idPersona
        });
        mostrarNotificacion("Cliente registrado correctamente");
      } else {
        mostrarNotificacion("No se puede editar un cliente persona", "error");
        cerrarModal();
        return;
      }

    } else {
      if (!clienteActual.idCliente) {
        await api.post("/clientes/empresa", {
          razonSocial: clienteActual.razonSocial,
          ruc: clienteActual.ruc,
          telefono: clienteActual.telefono,
          correo: clienteActual.correo,
          direccion: clienteActual.direccion   
        });
        mostrarNotificacion("Cliente empresa registrado correctamente");
      } else {
        await api.put(`/clientes/empresa/${clienteActual.idCliente}`, {
          razonSocial: clienteActual.razonSocial,
          ruc: clienteActual.ruc,
          telefono: clienteActual.telefono,
          correo: clienteActual.correo,
          direccion: clienteActual.direccion   
        });
        mostrarNotificacion("Cliente empresa modificado correctamente");
      }
    }

    cerrarModal();
    cargarClientes();

  } catch (error) {
    console.log(error);
    mostrarNotificacion("Error al guardar cliente", "error");
  }
};



const editarCliente = (c) => {
  setClienteActual({
    idCliente: c.idCliente,
    tipoCliente: c.tipoCliente,
    dniPersona: "", // correcto, no se edita
    razonSocial: c.razonSocial || "",
    ruc: c.ruc || "",
    telefono: c.telefono || "",
    correo: c.correo || "",
    direccion: c.direccion || ""
  });

  setPersonaSeleccionada(c.tipoCliente === "PERSONA" ? c.persona || null : null);
  setShowModal(true);
};


  const eliminarCliente = async (id) => {
    if (!window.confirm("¿Eliminar cliente?")) return;

    try {
      await api.delete(`/clientes/${id}`);
      mostrarNotificacion("Cliente eliminado");
      cargarClientes();
    } catch {
      mostrarNotificacion("Error al eliminar", "error");
    }
  };

  const cerrarModal = () => {
    setShowModal(false);
    setPersonaSeleccionada(null);
    setClienteActual({
      idCliente: null,
      tipoCliente: "PERSONA",
      dniPersona: "",
      razonSocial: "",
      ruc: "",
      telefono: "",
      correo: ""
    });
  };

  return (
    <div className="usuarios-container">

      <h2 className="titulo-usuarios">Gestión de Clientes</h2>

      {/* BUSCADOR */}
      <div className="buscador-agregar-usuarios">
        <input
          className="input-buscar-usuarios"
          placeholder="Buscar cliente..."
          value={buscar}
          onChange={e => setBuscar(e.target.value)}
        />

        <button className="btn-agregar-usuario" onClick={() => setShowModal(true)}>
          Nuevo Cliente
        </button>
      </div>

<div className="filtros-fecha">
  <input
    type="date"
    className="filtro-fecha"
    value={fechaDesde}
    onChange={e => setFechaDesde(e.target.value)}
  />

  <input
    type="date"
    className="filtro-fecha"
    value={fechaHasta}
    onChange={e => setFechaHasta(e.target.value)}
  />

<div className="select-wrapper select-estado">
  <select
    value={estado}
    onChange={e => setEstado(e.target.value)}
  >
    <option value="">Estado</option>
    <option value="true">Activo</option>
    <option value="false">Inactivo</option>
  </select>
</div>

<div className="select-wrapper select-tipo">
  <select
    value={tipoClienteFiltro}
    onChange={e => setTipoClienteFiltro(e.target.value)}
  >
    <option value="">Tipo Cliente</option>
    <option value="PERSONA">Persona</option>
    <option value="EMPRESA">Empresa</option>
  </select>
</div>


  <button className="btn-agregar-usuario" onClick={() => cargarClientes(0)}>
    Filtrar
  </button>

  <button className="btn-exportar-excel" onClick={exportarExcel}>
    <FaFileExcel />
    Excel
  </button>
</div>


      {/* TABLA */}
      <table className="tabla-usuarios">
        <thead>
          <tr>
            <th>Tipo</th>
            <th>Nombre / Razón Social</th>
            <th>DNI / RUC</th>
            <th>Teléfono</th>
            <th>Correo</th>
            <th>Dirección</th>
            <th>Estado</th>
            <th>Fecha Registro</th>
            <th>Acciones</th>
          </tr>
        </thead>
<tbody>
  {clientes.map(c => (
    <tr key={c.idCliente}>
      <td>{c.tipoCliente}</td>

      <td>
        {c.tipoCliente === "EMPRESA"
          ? c.razonSocial
          : `${c.nombre} ${c.apellidos}`}
      </td>

      <td>
        {c.tipoCliente === "EMPRESA"
          ? c.ruc
          : c.dni}
      </td>

      <td>
        {c.tipoCliente === "EMPRESA"
          ? c.telefono || "-"
          : c.telefonoPersona || "-"}
      </td>

      <td>
        {c.tipoCliente === "EMPRESA"
          ? c.correo || "-"
          : c.correoPersona || "-"}
      </td>

      <td>{c.direccion || "-"}</td>

      <td>
        <span className={`estado-badge ${c.estado ? "activo" : "inactivo"}`}>
          {c.estado ? "Activo" : "Inactivo"}
        </span>
      </td>

      <td>
        {c.fechaRegistro
          ? new Date(c.fechaRegistro).toLocaleDateString()
          : "-"}
      </td>

      <td>
        <div className="acciones">
          <button className="btn-icon editar" onClick={() => editarCliente(c)}>
            <FaEdit />
          </button>
          <button className="btn-icon eliminar" onClick={() => eliminarCliente(c.idCliente)}>
            <FaTrash />
          </button>
          
        </div>
      </td>
    </tr>
  ))}
</tbody>

      </table>

      {/* PAGINACIÓN */}
      <div className="paginacion">
        <button disabled={page === 0} onClick={() => setPage(page - 1)}>
          ⬅ Anterior
        </button>
        <span>Página {page + 1} de {totalPages}</span>
        <button disabled={page + 1 >= totalPages} onClick={() => setPage(page + 1)}>
          Siguiente ➡
        </button>
      </div>

      {/* MODAL */}
      {showModal && (
        <div className="modal-overlay-usuarios">
          <div className="modal-usuarios">
            <h3 className="modal-title">
  {clienteActual.idCliente ? "Modificar Cliente" : "Registrar Cliente"}
</h3>


            <form onSubmit={handleSubmit}>

              <div className="modal-section">
                <label>Tipo de Cliente</label>
                <select
                  value={clienteActual.tipoCliente}
                  onChange={e =>
                    setClienteActual({ ...clienteActual, tipoCliente: e.target.value })
                  }
                >
                  <option value="PERSONA">Persona Natural</option>
                  <option value="EMPRESA">Empresa</option>
                </select>

                <small className="password-hint">
                  ℹ Seleccione el tipo correcto antes de continuar
                </small>
              </div>

              {/* PERSONA */}
              {clienteActual.tipoCliente === "PERSONA" && (
                <div className="modal-section">
                  <label>DNI de la Persona</label>

                  <div className="dni-buscar-container">
<input
  placeholder="Ingrese DNI"
  value={clienteActual.dniPersona}
  onChange={e => {
    // Solo números
    const valor = e.target.value.replace(/\D/g, "");
    setClienteActual({ ...clienteActual, dniPersona: valor });
  }}
  maxLength={8} // máximo 8 dígitos
  required
/>

                    <button type="button" className="btn-buscar-persona" onClick={buscarPersonaPorDNI}>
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
              )}

              {/* EMPRESA */}
              {clienteActual.tipoCliente === "EMPRESA" && (
                <div className="modal-section">
                  <input
                    placeholder="Razón Social"
                    value={clienteActual.razonSocial}
                    onChange={e =>
                      setClienteActual({ ...clienteActual, razonSocial: e.target.value })
                    }
                    required
                  />
<input
  placeholder="RUC"
  value={clienteActual.ruc}
  onChange={e => {
    const valor = e.target.value.replace(/\D/g, "");
    setClienteActual({ ...clienteActual, ruc: valor });
  }}
  maxLength={11} // máximo 11 dígitos
  required
/>
<small>ℹ RUC debe tener 11 dígitos numéricos</small>

<input
  placeholder="Teléfono"
  value={clienteActual.telefono}
  onChange={e => {
    const valor = e.target.value.replace(/\D/g, "");
    setClienteActual({ ...clienteActual, telefono: valor });
  }}
  maxLength={9} // máximo 9 dígitos
/>
<small>ℹ Teléfono debe tener 9 dígitos numéricos</small>

                  <input
                    placeholder="Correo"
                    value={clienteActual.correo}
                    onChange={e =>
                      setClienteActual({ ...clienteActual, correo: e.target.value })
                    }
                  />
                  <input
                  placeholder="Dirección"
                  value={clienteActual.direccion}
                  onChange={e =>
                    setClienteActual({ ...clienteActual, direccion: e.target.value })
                    }
                    />

                </div>
              )}

              <div className="modal-buttons-usuarios">
                <button type="submit" className="btn-guardar-usuario">
                  Guardar
                </button>
                <button type="button" className="btn-cancelar-usuario" onClick={cerrarModal}>
                  Cancelar
                </button>
              </div>

            </form>
          </div>
        </div>
      )}

      {notificacion.visible && (
        <div className={`notificacion-usuario ${notificacion.tipo}`}>
          {notificacion.mensaje}
        </div>
      )}

    </div>
  );
}
