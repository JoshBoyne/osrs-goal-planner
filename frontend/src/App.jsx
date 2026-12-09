import { Routes, Route } from 'react-router-dom';
import Layout from './layout/Layout.jsx';
import GoalsPage from './pages/GoalsPage.jsx';
import NewGoalPage from './pages/NewGoalPage.jsx';
import EditGoalPage from './pages/EditGoalPage.jsx';
import GoalDetailPage from './pages/GoalDetailPage.jsx';

export default function App() {
    return (
        <Routes>
            <Route element={<Layout />}>
                <Route index element={<GoalsPage />} />
                <Route path="goals/new" element={<NewGoalPage />} />
                <Route path="goals/:id" element={<GoalDetailPage />} />
                <Route path="goals/:id/edit" element={<EditGoalPage />} />
            </Route>
        </Routes>
    );
}