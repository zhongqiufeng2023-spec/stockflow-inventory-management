import './App.css';
import { Route, Routes } from "react-router-dom";
import LoginPage from './pages/LoginPage';
import HomePage from './pages/HomePage';
import BoardPage from './pages/BoardPage';
import CRUDPage from './pages/CRUDPage';
import RegisterPage from './pages/RegisterPage';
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
import LedgerPage from './pages/LedgerPage.jsx';
import HistoryPage from './pages/HistoryPage.jsx';
import AccessList from './components/AccessList.jsx';
import AccessCreate from './components/AccessCreate.jsx';
import AccessShow from './components/AccessShow.jsx';
import AccessEdit from './components/AccessEdit.jsx';
import TenantShow from './components/TenantShow.jsx';
import TenantEdit from './components/TenantEdit.jsx';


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
        <Route path="access" element={<CRUDPage />}>
          <Route index element={<AccessList />} />
          <Route path="new" element={<AccessCreate />} />
          <Route path=":id" element={<AccessShow />} />
          <Route path=":id/edit" element={<AccessEdit />} />
        </Route>
        <Route path="ledger" element={<LedgerPage />} />
        <Route path="history" element={<HistoryPage />} />
        <Route path="tenant" element={<CRUDPage />}>
          <Route index element={<TenantShow />} />
          <Route path="edit" element={<TenantEdit />} />
        </Route>

      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}

export default App;
