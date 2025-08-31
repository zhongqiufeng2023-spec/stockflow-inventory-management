import './App.css';
import { Route, Routes } from "react-router-dom";
import LoginPage from './pages/LoginPage';
import HomePage from './pages/HomePage';
import BoardPage from './pages/BoardPage';
import CRUDPage from './pages/CRUDPage';
import OrderPage from './pages/OrderPage';
import TeamPage from './pages/TeamPage';
import RegisterPage from './pages/RegisterPage';
import AccountPage from './pages/AccountPage';
import SettingsPage from './pages/SettingsPage';
import AddAccountPage from './pages/AddAccountPage';
import LogoutPage from './pages/LogoutPage';
import { Navigate } from 'react-router-dom';
import ProductList from './components/ProductList';
import ProductCreate from './components/ProductCreate';
import ProductShow from './components/ProductShow';
import ProductEdit from './components/ProductEdit';
import InventoryCreate from './components/InventoryCreate';
import InventoryEdit from './components/InventoryEdit';
import InventoryList from './components/InventoryList';
import InventoryShow from './components/InventoryShow';
import OrderList from './components/OrderList';
import OrderCreate from './components/OrderCreate';
import OrderEdit from './components/OrderEdit';
import OrderShow from './components/OrderShow.jsx';

function App() {
  return (
    <Routes>
      <Route path="/" element={<LoginPage />} />
      <Route path="/register" element={<RegisterPage />} />
      <Route path="/home" element={<HomePage />} >
        <Route index element={<BoardPage />} />
        <Route path="product" element={<CRUDPage />}>
          <Route index element={<ProductList />} />
          <Route path="new" element={<ProductCreate />} />
          <Route path=":id" element={<ProductShow />} />
          <Route path=":id/edit" element={<ProductEdit />} />
        </Route>
        <Route path="inventory" element={<CRUDPage />}>
          <Route index element={<InventoryList />} />
          <Route path="new" element={<InventoryCreate />} />
          <Route path=":id" element={<InventoryShow />} />
          <Route path=":id/edit" element={<InventoryEdit />} />
        </Route>
        <Route path="order" element={<CRUDPage />}>
          <Route index element={<OrderList />} />
          <Route path="new" element={<OrderCreate />} />
          <Route path=":id" element={<OrderShow />} />
          <Route path=":id/edit" element={<OrderEdit />} />
        </Route>


        <Route path="order" element={<OrderPage />} />
        <Route path="team" element={<TeamPage />} />
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
      <Route path="/account" element={<AccountPage />} />
      <Route path="/settings" element={<SettingsPage />} />
      <Route path="/add-account" element={<AddAccountPage />} />
      <Route path="/logout" element={<LogoutPage />} />
    </Routes>
  );
}

export default App;
