import React, { useEffect, useState } from 'react';
import { Card, Badge, Button, Form, Spinner, Alert } from 'react-bootstrap';
import { staffApi } from '../api/client';

export const StaffWeakStudentsPage: React.FC = () => {
  const [flags, setFlags] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);
  const [notes, setNotes] = useState<Record<number, string>>({});
  const [msg, setMsg] = useState('');

  const load = () => {
    setLoading(true);
    staffApi.getWeakStudents()
      .then((res) => { if (res.success) setFlags(res.data); })
      .finally(() => setLoading(false));
  };

  useEffect(() => { load(); }, []);

  const handleCounsel = async (id: number) => {
    const res = await staffApi.markCounseled(id, notes[id] || 'Counseled & follow-up scheduled');
    if (res.success) {
      setMsg('Marked as counseled');
      load();
    }
  };

  return (
    <div className="container-fluid py-3">
      <h4 className="fw-bold mb-3">Weak-Student & Mentee Alerts</h4>
      {msg && <Alert variant="success" dismissible onClose={() => setMsg('')}>{msg}</Alert>}
      {loading ? <Spinner animation="border" /> : (
        <div className="d-flex flex-column gap-3">
          {flags.map((f) => (
            <Card key={f.id} className="border-0 shadow-sm">
              <Card.Body>
                <div className="d-flex justify-content-between align-items-start flex-wrap gap-2 mb-2">
                  <div>
                    <div className="fw-bold">{f.studentName} <span className="text-muted small">({f.usn})</span></div>
                    <div className="small text-muted">Subject: {f.subjectCode} • {f.reason}</div>
                  </div>
                  <div className="d-flex gap-2">
                    <Badge bg={f.severity === 'HIGH' ? 'danger' : 'warning'}>{f.severity}</Badge>
                    <Badge bg={f.counseled ? 'success' : 'secondary'}>{f.counseled ? 'COUNSELED' : 'PENDING'}</Badge>
                  </div>
                </div>
                {!f.counseled ? (
                  <div className="d-flex gap-2 mt-2">
                    <Form.Control
                      size="sm"
                      placeholder="Add counseling note..."
                      value={notes[f.id] || ''}
                      onChange={(e) => setNotes({ ...notes, [f.id]: e.target.value })}
                    />
                    <Button size="sm" variant="primary" onClick={() => handleCounsel(f.id)}>Mark Counseled</Button>
                  </div>
                ) : (
                  <div className="small text-success mt-1">Note: {f.counselingNote}</div>
                )}
              </Card.Body>
            </Card>
          ))}
          {flags.length === 0 && <Alert variant="info">No weak-student flags found.</Alert>}
        </div>
      )}
    </div>
  );
};
