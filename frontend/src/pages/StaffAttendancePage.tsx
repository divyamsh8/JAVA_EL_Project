import React, { useEffect, useState } from 'react';
import { Card, Button, Form, Alert, Spinner, ButtonGroup } from 'react-bootstrap';
import { CheckCircle, XCircle, Clock, Save } from 'lucide-react';
import { staffApi } from '../api/client';

export const StaffAttendancePage: React.FC = () => {
  const [subjects, setSubjects] = useState<any[]>([]);
  const [subjectId, setSubjectId] = useState<number | ''>('');
  const [date, setDate] = useState(new Date().toISOString().split('T')[0]);
  const [reason, setReason] = useState('Daily attendance');
  const [roster, setRoster] = useState<any[]>([]);
  const [statuses, setStatuses] = useState<Record<number, string>>({});
  const [loading, setLoading] = useState(false);
  const [msg, setMsg] = useState<{ type: string; text: string } | null>(null);

  useEffect(() => {
    staffApi.getDashboard().then((res) => {
      if (res.success && res.data?.assignedSubjects?.length) {
        setSubjects(res.data.assignedSubjects);
        setSubjectId(res.data.assignedSubjects[0].subjectId);
      }
    });
  }, []);

  useEffect(() => {
    if (!subjectId) return;
    setLoading(true);
    staffApi.getSubjectRoster(Number(subjectId))
      .then((res) => {
        if (res.success) {
          setRoster(res.data);
          const init: Record<number, string> = {};
          res.data.forEach((s: any) => { init[s.studentId] = 'PRESENT'; });
          setStatuses(init);
        }
      })
      .finally(() => setLoading(false));
  }, [subjectId]);

  const markAll = (status: string) => {
    const next: Record<number, string> = {};
    roster.forEach((s) => { next[s.studentId] = status; });
    setStatuses(next);
  };

  const handleSubmit = async () => {
    if (!subjectId) return;
    setMsg(null);
    try {
      const entries = roster.map((s) => ({ studentId: s.studentId, status: statuses[s.studentId] || 'PRESENT' }));
      const res = await staffApi.markBulkAttendance({ subjectId: Number(subjectId), date, reason, entries });
      if (res.success) {
        setMsg({ type: 'success', text: `Saved attendance for ${res.data.processed} students.` });
      }
    } catch (err: any) {
      setMsg({ type: 'danger', text: err.response?.data?.message || 'Failed to save attendance' });
    }
  };

  return (
    <div className="container-fluid py-3">
      <h4 className="fw-bold mb-3">Mark Attendance</h4>
      {msg && <Alert variant={msg.type} dismissible onClose={() => setMsg(null)}>{msg.text}</Alert>}

      <Card className="border-0 shadow-sm mb-3">
        <Card.Body className="row g-3 align-items-end">
          <div className="col-12 col-md-4">
            <Form.Label className="small fw-semibold">Subject</Form.Label>
            <Form.Select value={subjectId} onChange={(e) => setSubjectId(Number(e.target.value))}>
              {subjects.map((s) => (
                <option key={s.subjectId} value={s.subjectId}>{s.subjectCode} - {s.subjectName}</option>
              ))}
            </Form.Select>
          </div>
          <div className="col-6 col-md-3">
            <Form.Label className="small fw-semibold">Date</Form.Label>
            <Form.Control type="date" value={date} onChange={(e) => setDate(e.target.value)} />
          </div>
          <div className="col-6 col-md-3">
            <Form.Label className="small fw-semibold">Reason / Note</Form.Label>
            <Form.Control value={reason} onChange={(e) => setReason(e.target.value)} />
          </div>
          <div className="col-12 col-md-2 d-flex gap-2">
            <Button variant="outline-success" size="sm" className="w-100" onClick={() => markAll('PRESENT')}>
              All Present
            </Button>
          </div>
        </Card.Body>
      </Card>

      {loading ? <Spinner animation="border" /> : (
        <div className="d-flex flex-column gap-2 mb-4">
          {roster.map((s) => (
            <Card key={s.studentId} className="border-0 shadow-sm">
              <Card.Body className="d-flex flex-wrap justify-content-between align-items-center gap-2 py-2">
                <div>
                  <div className="fw-bold">{s.name}</div>
                  <div className="text-muted small">{s.usn} • Sem {s.semester}</div>
                </div>
                <ButtonGroup size="sm">
                  <Button
                    variant={statuses[s.studentId] === 'PRESENT' ? 'success' : 'outline-success'}
                    onClick={() => setStatuses({ ...statuses, [s.studentId]: 'PRESENT' })}
                    style={{ minHeight: 44 }}
                  >
                    <CheckCircle size={16} className="me-1" /> Present
                  </Button>
                  <Button
                    variant={statuses[s.studentId] === 'ABSENT' ? 'danger' : 'outline-danger'}
                    onClick={() => setStatuses({ ...statuses, [s.studentId]: 'ABSENT' })}
                    style={{ minHeight: 44 }}
                  >
                    <XCircle size={16} className="me-1" /> Absent
                  </Button>
                  <Button
                    variant={statuses[s.studentId] === 'LATE' ? 'warning' : 'outline-warning'}
                    onClick={() => setStatuses({ ...statuses, [s.studentId]: 'LATE' })}
                    style={{ minHeight: 44 }}
                  >
                    <Clock size={16} className="me-1" /> Late
                  </Button>
                </ButtonGroup>
              </Card.Body>
            </Card>
          ))}
        </div>
      )}

      {roster.length > 0 && (
        <Button variant="primary" size="lg" className="w-100 d-flex align-items-center justify-content-center gap-2" onClick={handleSubmit}>
          <Save size={18} /> Submit Attendance ({roster.length} students)
        </Button>
      )}
    </div>
  );
};
