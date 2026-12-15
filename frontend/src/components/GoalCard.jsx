import Badge from 'react-bootstrap/Badge';
import Button from 'react-bootstrap/Button';
import Card from 'react-bootstrap/Card';
import { Link } from 'react-router-dom';
import { useLoggedIn } from '../api/auth.js';
import { describeGoal } from '../utils/describeGoal.js';
import GoalProgressMini from './GoalProgressMini.jsx';

export default function GoalCard({ goal, onDelete, progress }) {
    const loggedIn = useLoggedIn();
    const kind = goal.type === 'SKILL' ? 'skill' : 'item';

    return (
        <Card className={`goal-card goal-card--${kind} h-100`}>
            <Card.Body>
                <div className="d-flex justify-content-between align-items-start mb-2">
                    <span className={`badge type-badge type-badge--${kind}`}>{goal.type}</span>
                    {goal.completed && <Badge bg="success">Completed</Badge>}
                </div>
                <Card.Title>{describeGoal(goal)}</Card.Title>
                {goal.xpPerHour && (
                    <Card.Subtitle className="text-muted mb-2">
                        {goal.xpPerHour.toLocaleString()} {goal.type === 'SKILL' ? 'XP' : 'GP'} per hour
                    </Card.Subtitle>
                )}
                {goal.notes && <Card.Text>{goal.notes}</Card.Text>}
                {progress && <GoalProgressMini progress={progress} />}
            </Card.Body>
            <Card.Footer className="bg-transparent d-flex gap-2">
                {goal.type === 'SKILL' ? (
                    <Button as={Link} to={`/goals/${goal.id}`} size="sm" variant="primary">
                        Progress
                    </Button>
                ) : (
                    <Button as={Link} to={`/goals/${goal.id}`} size="sm" variant="primary">
                        Cost
                    </Button>
                )}
                {loggedIn && (
                    <>
                        <Button as={Link} to={`/goals/${goal.id}/edit`} size="sm" variant="outline-primary">
                            Edit
                        </Button>
                        <Button size="sm" variant="outline-danger" onClick={() => onDelete(goal)}>
                            Delete
                        </Button>
                    </>
                )}
            </Card.Footer>
        </Card>
    );
}