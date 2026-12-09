import { Routes, Route } from 'react-router-dom';
import Layout from './layout/Layout.jsx';
import RequireLogin from './components/RequireLogin.jsx';
import GoalsPage from './pages/GoalsPage.jsx';
import NewGoalPage from './pages/NewGoalPage.jsx';
import EditGoalPage from './pages/EditGoalPage.jsx';
import GoalDetailPage from './pages/GoalDetailPage.jsx';
import LoginPage from './pages/LoginPage.jsx';

export default function App() {
    return (
        <Routes>
            <Route element={<Layout />}>
                <Route index element={<GoalsPage />} />
                <Route path="login" element={<LoginPage />} />
                <Route
                    path="goals/new"
                    element={<RequireLogin><NewGoalPage /></RequireLogin>}
                />
                <Route path="goals/:id" element={<GoalDetailPage />} />
                <Route
                    path="goals/:id/edit"
                    element={<RequireLogin><EditGoalPage /></RequireLogin>}
                />
            </Route>
        </Routes>
    );
}