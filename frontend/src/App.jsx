import { Routes, Route } from 'react-router-dom';
import Layout from './layout/Layout.jsx';
import GoalsPage from './pages/GoalsPage.jsx';

export default function App() {
  return (
      <Routes>
        <Route element={<Layout />}>
          <Route index element={<GoalsPage />} />
        </Route>
      </Routes>
  );
}