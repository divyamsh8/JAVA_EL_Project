import React, { useEffect, useState } from 'react';
import { Card, Badge, Button, Spinner, Alert } from 'react-bootstrap';
import { staffApi } from '../api/client';

export const StaffAbsencesPage: React.FC = () => {
  const [reports, setReports] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);
  const [msg, setMsg] = useState('');

  const load = () => {
    setLoading(true);
    staffApi.getAbsenceReports()
      .then((res) => { if (res.success) setReports(res.data); })
      .finally(() => setLoading(false));
  };

  useEffect(() => { load(); }, []);

  const handleAction = async (id: number, status: string, escalated?: boolean) => {
    const res = await staffApi.updateAbsenceReport(id, { status, escalated });
    if (res.success) {
      setMsg(`Updated absence #${id} to ${status}`);
      load();
    }
  };

  return (
    <div className="container-fluid py-3">
      <h4 className="fw-bold mb-3">Absence Alerts & Reports</h4>
      {msg && <Alert variant="success" dismissible onClose={() => setMsg('')}>{msg}</Alert>}
      {loading ? <Spinner animation="border" /> : (
        <div className="d-flex flex-column gap-3">
          {reports.map((r) => (
            <Card key={r.id} className="border-0 shadow-sm">
              <Card.Body className="d-flex flex-wrap justify-content-between align-items-center gap-2">
                <div>
                  <div className="fw-bold">{r.studentName} <span className="text-muted small">({r.usn})</span></div>
                  <div className="small text-muted">{r.subjectCode} - {r.subjectTitle} • {r.attendanceDate}</div>
                  {r.remark && <div className="small mt-1">Remark: {r.remark}</div>}
                </div>
                <div className="d-flex align-items-center gap-2 flex-wrap">
                  <Badge bg={r.status === 'OPEN' ? 'warning' : 'success'}>{r.status}</Badge>
                  {r.escalated && <Badge bg="danger">ESCALATED</Badge>}
                  <Button size="sm" variant="outline-primary" onClick={() => handleAction(r.id, 'ACKNOWLEDGED')}>Acknowledge</Button>
                  <Button size="sm" variant="outline-success" onClick={() => handleAction(r.id, 'INFORMED_LEAVE')}>Informed Leave</Button>
                  {!r.escalated && (
                    <Button size="sm" variant="outline-danger" onClick={() => handleAction(r.id, r.status, true)}>Escalate</Button>
                  )}
                </div>
              </Card.Body>
            </Card>
          ))}
          {reports.length === 0 && <Alert variant="info">No absence alerts found.</Alert>}
        </div>
      )}
    </div>
  );
};
