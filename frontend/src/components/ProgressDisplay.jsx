import Alert from 'react-bootstrap/Alert';
import ProgressBar from 'react-bootstrap/ProgressBar';

export default function ProgressDisplay({ progress }) {
    const percent = Math.min(100, progress.percentComplete);
    const time =
        progress.hoursRemaining == null
            ? 'Add an XP per hour rate to this goal for an estimate'
            : `${progress.hoursRemaining.toLocaleString()} hours`;

    return (
        <>
            {progress.achieved && <Alert variant="success">Goal reached. Nice work!</Alert>}

            <div className="d-flex justify-content-between mb-1">
                <span>Progress</span>
                <strong>{percent.toFixed(1)}%</strong>
            </div>
            <ProgressBar
                now={percent}
                variant={progress.achieved ? 'success' : undefined}
                className="mb-4 progress-xp"
                style={{ height: '1.25rem' }}
                aria-label="Progress towards goal"
            />

            <dl className="row mb-0">
                <dt className="col-sm-5">Current level</dt>
                <dd className="col-sm-7">
                    {progress.currentLevel} ({progress.currentXp.toLocaleString()} XP)
                </dd>

                <dt className="col-sm-5">Target level</dt>
                <dd className="col-sm-7">{progress.targetLevel}</dd>

                <dt className="col-sm-5">XP remaining</dt>
                <dd className="col-sm-7">{progress.xpRemaining.toLocaleString()}</dd>

                <dt className="col-sm-5">Estimated time</dt>
                <dd className="col-sm-7">{time}</dd>
            </dl>
        </>
    );
}