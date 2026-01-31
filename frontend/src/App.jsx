import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";
import Layout from "./components/Layout";
import Login from "./pages/Login";
import Inicio from "./pages/Inicio";
import Usuarios from "./pages/Usuarios";
import Perfiles from "./pages/Perfiles";
import Persona from "./pages/Persona";
import Cliente from "./pages/Cliente";
import Citas from "./pages/Citas";
import PerfilUsuario from "./pages/PerfilUsuario";


function App() {
  return (
    <BrowserRouter>
      <Routes>

        {/* LOGIN SIN SIDEBAR */}
        <Route path="/login" element={<Login />} />

        {/* RUTAS CON SIDEBAR */}
        <Route element={<Layout />}>
          <Route path="/" element={<Navigate to="/usuarios" />} />
          <Route path="/inicio" element={<Inicio />} />
          <Route path="/usuarios" element={<Usuarios />} />
          <Route path="/perfiles" element={<Perfiles />} />
          <Route path="/personas" element={<Persona />} />
          <Route path="/clientes" element={<Cliente />} />
          <Route path="/citas" element={<Citas />} />
          <Route path="/perfil" element={<PerfilUsuario />} /> 
          
        </Route>

      </Routes>
    </BrowserRouter>
  );
}

export default App;
