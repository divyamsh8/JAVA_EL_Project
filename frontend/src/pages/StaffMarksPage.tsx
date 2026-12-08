import React, { useEffect, useState } from 'react';
import { Card, Button, Form, Table, Alert, Spinner } from 'react-bootstrap';
import { Save } from 'lucide-react';
import { staffApi } from '../api/client';

export const StaffMarksPage: React.FC = () => {
  const [subjects, setSubjects] = useState<any[]>([]);
  const [subjectId, setSubjectId] = useState<number | ''>('');
  const [testName, setTestName] = useState('CIE-1');
  const [maxMarks, setMaxMarks] = useState(50);
  const [rows, setRows] = useState<any[]>([]);
  const [marks, setMarks] = useState<Record<number, number>>({});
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
    staffApi.getSubjectMarks(Number(subjectId))
      .then((res) => {
        if (res.success) {
          setRows(res.data);
          const init: Record<number, number> = {};
          res.data.forEach((r: any) => {
            const found = (r.marks || []).find((m: any) => m.testName === testName);
            init[r.studentId] = found ? Number(found.marksObtained) : 0;
          });
          setMarks(init);
        }
      })
      .finally(() => setLoading(false));
  }, [subjectId, testName]);

  const handleSave = async () => {
    if (!subjectId) return;
    setMsg(null);
    try {
      const entries = rows.map((r) => ({
        studentId: r.studentId,
        testName,
        maxMarks,
        marksObtained: marks[r.studentId] ?? 0,
      }));
      const res = await staffApi.updateBulkMarks({ subjectId: Number(subjectId), entries });
      if (res.success) {
        setMsg({ type: 'success', text: `Updated ${testName} marks for ${res.data.updated} students.` });
      }
    } catch (err: any) {
      setMsg({ type: 'danger', text: err.response?.data?.message || 'Failed to update marks' });
    }
  };

  return (
    <div className="container-fluid py-3">
      <h4 className="fw-bold mb-3">Internal Marks Entry</h4>
      {msg && <Alert variant={msg.type} dismissible onClose={() => setMsg(null)}>{msg.text}</Alert>}

      <Card className="border-0 shadow-sm mb-3">
        <Card.Body className="row g-3">
          <div className="col-12 col-md-5">
            <Form.Label className="small fw-semibold">Subject</Form.Label>
            <Form.Select value={subjectId} onChange={(e) => setSubjectId(Number(e.target.value))}>
              {subjects.map((s) => (
                <option key={s.subjectId} value={s.subjectId}>{s.subjectCode} - {s.subjectName}</option>
              ))}
            </Form.Select>
          </div>
          <div className="col-6 col-md-4">
            <Form.Label className="small fw-semibold">Assessment</Form.Label>
            <Form.Select value={testName} onChange={(e) => setTestName(e.target.value)}>
              <option value="CIE-1">CIE-1</option>
              <option value="CIE-2">CIE-2</option>
              <option value="CIE-3">CIE-3</option>
              <option value="Assignment">Assignment</option>
            </Form.Select>
          </div>
          <div className="col-6 col-md-3">
            <Form.Label className="small fw-semibold">Max Marks</Form.Label>
            <Form.Control type="number" value={maxMarks} onChange={(e) => setMaxMarks(Number(e.target.value))} />
          </div>
        </Card.Body>
      </Card>

      {loading ? <Spinner animation="border" /> : (
        <Card className="border-0 shadow-sm mb-3">
          <Table responsive hover className="mb-0 align-middle">
            <thead className="table-light">
              <tr>
                <th>USN</th>
                <th>Student</th>
                <th style={{ width: 140 }}>Marks (/{maxMarks})</th>
              </tr>
            </thead>
            <tbody>
              {rows.map((r) => (
                <tr key={r.studentId}>
                  <td className="fw-semibold">{r.usn}</td>
                  <td>{r.name}</td>
                  <td>
                    <Form.Control
                      type="number"
                      min={0}
                      max={maxMarks}
                      value={marks[r.studentId] ?? 0}
                      onChange={(e) => setMarks({ ...marks, [r.studentId]: Number(e.target.value) })}
                    />
                  </td>
                </tr>
              ))}
            </tbody>
          </Table>
        </Card>
      )}

      {rows.length > 0 && (
        <Button variant="primary" onClick={handleSave} className="d-flex align-items-center gap-2">
          <Save size={18} /> Save Marks
        </Button>
      )}
    </div>
  );
};
