import './App.css';
import { Route, Routes } from "react-router-dom";
import LoginPage from './pages/LoginPage';
import HomePage from './pages/HomePage';
import BoardPage from './pages/BoardPage';
import InventoryPage from './pages/InventoryPage';
import OrderPage from './pages/OrderPage';
import TeamPage from './pages/TeamPage';
import RegisterPage from './pages/RegisterPage';
import { Navigate } from 'react-router-dom';

function App() {
  return (
    <Routes>
      <Route path="/" element={<LoginPage />} />
      <Route path="/register" element={<RegisterPage />} />
      <Route path="/home" element={<HomePage />} >
        <Route index element={<BoardPage />} />
        <Route path="inventory" element={<InventoryPage />} />
        <Route path="order" element={<OrderPage />} />
        <Route path="team" element={<TeamPage />} />
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}

export default App;
