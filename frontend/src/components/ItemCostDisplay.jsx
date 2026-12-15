import Alert from 'react-bootstrap/Alert';
import ProgressBar from 'react-bootstrap/ProgressBar';

const gp = (value) => `${value.toLocaleString('en-US')} gp`;

export default function ItemCostDisplay({ cost }) {
    const percent = Math.round(cost.percentComplete * 10) / 10;

    return (
        <div className="item-cost">
            <dl className="row mb-3">
                <dt className="col-sm-6">Price each (Grand Exchange)</dt>
                <dd className="col-sm-6">{gp(cost.unitPrice)}</dd>

                <dt className="col-sm-6">Quantity</dt>
                <dd className="col-sm-6">{cost.quantity.toLocaleString('en-US')}</dd>

                <dt className="col-sm-6">Total cost</dt>
                <dd className="col-sm-6">{gp(cost.totalCost)}</dd>

                <dt className="col-sm-6">GP you have</dt>
                <dd className="col-sm-6">{gp(cost.gpOwned)}</dd>

                <dt className="col-sm-6">GP still needed</dt>
                <dd className="col-sm-6">{gp(cost.gpRemaining)}</dd>
            </dl>

            <ProgressBar
                now={percent}
                label={`${percent}%`}
                className="mb-3"
                aria-label="Percent of the cost saved"
            />

            {cost.achieved ? (
                <Alert variant="success" className="mb-0">
                    You have enough GP to buy this.
                </Alert>
            ) : cost.hoursRemaining === null ? (
                <p className="text-muted mb-0">
                    Add a GP per hour rate to this goal to see how long it will take.
                </p>
            ) : (
                <p className="mb-0">
                    About <strong>{cost.hoursRemaining} hours</strong> to go at your GP per hour rate.
                </p>
            )}
        </div>
    );
}