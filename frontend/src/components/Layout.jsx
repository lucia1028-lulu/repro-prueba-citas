import Sidebar from "./Sidebar";
import Header from "./Header";
import { Outlet } from "react-router-dom";

export default function Layout() {
  return (
    <div style={{ display: "flex", minHeight: "100vh", fontFamily: "'Poppins', sans-serif" }}>
      <Sidebar />
      <div style={{ marginLeft: "16rem", flex: 1, display: "flex", flexDirection: "column" }}>
        <Header />
        <div style={{ flex: 1, padding: "20px", backgroundColor: "#f8f9fa" }}>
          <Outlet />
        </div>
      </div>
    </div>
  );
}
