import { useEffect, useState } from "react";
import api from "../api/axios";
import "./Inicio.css";

export default function Inicio() {
  return (
    <div className="inicio-container">

      {/* TÍTULO */}
      <h2 className="inicio-titulo">Panel de Control</h2>

      {/* TARJETAS */}
      <div className="inicio-cards">

        <div className="inicio-card">
          <span className="card-icon">⚖️</span>
          <div>
            <p className="card-label">Casos por atender</p>
            <h3>3</h3>
          </div>
        </div>

        <div className="inicio-card">
          <span className="card-icon">📂</span>
          <div>
            <p className="card-label">Casos atendidos</p>
            <h3>3</h3>
          </div>
        </div>

        <div className="inicio-card">
          <span className="card-icon">🕒</span>
          <div>
            <p className="card-label">Exp. por revisar</p>
            <h3>3</h3>
          </div>
        </div>

        <div className="inicio-card">
          <span className="card-icon">📅</span>
          <div>
            <p className="card-label">Audiencias pendientes</p>
            <h3>3</h3>
          </div>
        </div>

      </div>

      {/* TABLA */}
      <div className="inicio-tabla-card">
        <h3 className="tabla-titulo">Casos Recientes</h3>

        <table className="inicio-tabla">
          <thead>
            <tr>
              <th>N° Caso</th>
              <th>N° Exp</th>
              <th>Proceso</th>
              <th>Cliente</th>
              <th>Tema</th>
              <th>Estado</th>
            </tr>
          </thead>

          <tbody>
            <tr>
              <td>1</td>
              <td>101-2025</td>
              <td>Penal</td>
              <td>Edén González</td>
              <td>Despido injustificado</td>
              <td>
                <span className="estado proceso">En proceso</span>
              </td>
            </tr>

            <tr>
              <td>2</td>
              <td>102-2025</td>
              <td>Civil</td>
              <td>Pedro García</td>
              <td>Robo agravado</td>
              <td>
                <span className="estado archivado">Archivado</span>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

    </div>
  );
}
