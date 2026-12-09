import Button from 'react-bootstrap/Button';
import Modal from 'react-bootstrap/Modal';
import { describeGoal } from '../utils/describeGoal.js';

export default function ConfirmDeleteModal({ goal, deleting, onConfirm, onCancel }) {
    return (
        <Modal show={goal !== null} onHide={onCancel} centered>
            <Modal.Header closeButton>
                <Modal.Title>Delete goal?</Modal.Title>
            </Modal.Header>
            <Modal.Body>
                {goal && `This will permanently delete "${describeGoal(goal)}".`}
            </Modal.Body>
            <Modal.Footer>
                <Button variant="outline-secondary" onClick={onCancel} disabled={deleting}>
                    Cancel
                </Button>
                <Button variant="danger" onClick={onConfirm} disabled={deleting}>
                    {deleting ? 'Deleting...' : 'Delete'}
                </Button>
            </Modal.Footer>
        </Modal>
    );
}