import Button from 'react-bootstrap/Button';
import Col from 'react-bootstrap/Col';
import Form from 'react-bootstrap/Form';
import Row from 'react-bootstrap/Row';

export default function GoalFilters({ filters, onChange }) {
    const active = filters.type !== '' || filters.completed !== '';

    function update(field, value) {
        onChange({ ...filters, [field]: value });
    }

    return (
        <Row className="g-2 mb-4 align-items-center">
            <Col xs={6} sm={4} md={3}>
                <Form.Label htmlFor="filter-type" visuallyHidden>Goal type</Form.Label>
                <Form.Select
                    id="filter-type"
                    value={filters.type}
                    onChange={(e) => update('type', e.target.value)}
                >
                    <option value="">All types</option>
                    <option value="SKILL">Skill goals</option>
                    <option value="ITEM">Item goals</option>
                </Form.Select>
            </Col>
            <Col xs={6} sm={4} md={3}>
                <Form.Label htmlFor="filter-status" visuallyHidden>Goal status</Form.Label>
                <Form.Select
                    id="filter-status"
                    value={filters.completed}
                    onChange={(e) => update('completed', e.target.value)}
                >
                    <option value="">All statuses</option>
                    <option value="false">In progress</option>
                    <option value="true">Completed</option>
                </Form.Select>
            </Col>
            {active && (
                <Col xs="auto">
                    <Button
                        variant="link"
                        onClick={() => onChange({ type: '', completed: '' })}
                    >
                        Clear filters
                    </Button>
                </Col>
            )}
        </Row>
    );
}