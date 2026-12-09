import Badge from 'react-bootstrap/Badge';
import Button from 'react-bootstrap/Button';
import Card from 'react-bootstrap/Card';
import { Link } from 'react-router-dom';
import { useLoggedIn } from '../api/auth.js';
import { describeGoal } from '../utils/describeGoal.js';

export default function GoalCard({ goal, onDelete }) {
    const loggedIn = useLoggedIn();

    return (
        <Card className="h-100 shadow-sm">
            <Card.Body>
                <div className="d-flex justify-content-between align-items-start mb-2">
                    <Badge bg={goal.type === 'SKILL' ? 'primary' : 'warning'} text={goal.type === 'SKILL' ? undefined : 'dark'}>
                        {goal.type}
                    </Badge>
                    {goal.completed && <Badge bg="success">Completed</Badge>}
                </div>
                <Card.Title>{describeGoal(goal)}</Card.Title>
                {goal.xpPerHour && (
                    <Card.Subtitle className="text-muted mb-2">
                        {goal.xpPerHour.toLocaleString()} XP per hour
                    </Card.Subtitle>
                )}
                {goal.notes && <Card.Text>{goal.notes}</Card.Text>}
            </Card.Body>
            <Card.Footer className="bg-transparent d-flex gap-2">
                {goal.type === 'SKILL' && (
                    <Button as={Link} to={`/goals/${goal.id}`} size="sm" variant="primary">
                        Progress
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