import React, { useEffect, useState } from 'react';
import { Card, Button, Form, Row, Col, Alert } from 'react-bootstrap';
import { staffApi } from '../api/client';

export const StaffClassOpsPage: React.FC = () => {
  const [subjects, setSubjects] = useState<any[]>([]);
  const [subjectId, setSubjectId] = useState<number | ''>('');
  const [title, setTitle] = useState('');
  const [content, setContent] = useState('');
  const [classDate, setClassDate] = useState(new Date().toISOString().split('T')[0]);
  const [reason, setReason] = useState('');
  const [msg, setMsg] = useState<{ type: string; text: string } | null>(null);

  useEffect(() => {
    staffApi.getDashboard().then((res) => {
      if (res.success && res.data?.assignedSubjects?.length) {
        setSubjects(res.data.assignedSubjects);
        setSubjectId(res.data.assignedSubjects[0].subjectId);
      }
    });
  }, []);

  const handleUpdate = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!subjectId) return;
    const res = await staffApi.postClassUpdate({ subjectId: Number(subjectId), updateType: 'NOTE', title, content });
    if (res.success) {
      setMsg({ type: 'success', text: 'Class update posted and students notified!' });
      setTitle(''); setContent('');
    }
  };

  const handleCancel = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!subjectId) return;
    const res = await staffApi.cancelOrRescheduleClass({
      subjectId: Number(subjectId), classDate, status: 'CANCELLED', reason
    });
    if (res.success) {
      setMsg({ type: 'warning', text: 'Class cancelled and students/parents notified!' });
      setReason('');
    }
  };

  return (
    <div className="container-fluid py-3">
      <h4 className="fw-bold mb-3">Class Operations</h4>
      {msg && <Alert variant={msg.type} dismissible onClose={() => setMsg(null)}>{msg.text}</Alert>}

      <Form.Group className="mb-3" style={{ maxWidth: 400 }}>
        <Form.Label className="fw-semibold">Select Subject</Form.Label>
        <Form.Select value={subjectId} onChange={(e) => setSubjectId(Number(e.target.value))}>
          {subjects.map((s) => (
            <option key={s.subjectId} value={s.subjectId}>{s.subjectCode} - {s.subjectName}</option>
          ))}
        </Form.Select>
      </Form.Group>

      <Row className="g-4">
        <Col xs={12} md={6}>
          <Card className="border-0 shadow-sm h-100">
            <Card.Body>
              <h5 className="fw-bold mb-3">Post Class Update / Notes</h5>
              <Form onSubmit={handleUpdate}>
                <Form.Group className="mb-2">
                  <Form.Label>Title</Form.Label>
                  <Form.Control required value={title} onChange={(e) => setTitle(e.target.value)} placeholder="e.g. Module 3 Notes" />
                </Form.Group>
                <Form.Group className="mb-3">
                  <Form.Label>Content</Form.Label>
                  <Form.Control as="textarea" rows={3} required value={content} onChange={(e) => setContent(e.target.value)} />
                </Form.Group>
                <Button type="submit" variant="primary">Post Update</Button>
              </Form>
            </Card.Body>
          </Card>
        </Col>
        <Col xs={12} md={6}>
          <Card className="border-0 shadow-sm h-100">
            <Card.Body>
              <h5 className="fw-bold mb-3 text-danger">Cancel / Reschedule Class</h5>
              <Form onSubmit={handleCancel}>
                <Form.Group className="mb-2">
                  <Form.Label>Class Date</Form.Label>
                  <Form.Control type="date" required value={classDate} onChange={(e) => setClassDate(e.target.value)} />
                </Form.Group>
                <Form.Group className="mb-3">
                  <Form.Label>Reason</Form.Label>
                  <Form.Control required value={reason} onChange={(e) => setReason(e.target.value)} placeholder="e.g. Faculty on academic duty" />
                </Form.Group>
                <Button type="submit" variant="danger">Cancel Class</Button>
              </Form>
            </Card.Body>
          </Card>
        </Col>
      </Row>
    </div>
  );
};
