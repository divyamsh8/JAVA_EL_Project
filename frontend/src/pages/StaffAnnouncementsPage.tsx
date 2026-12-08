import React, { useState } from 'react';
import { Card, Form, Button, Alert } from 'react-bootstrap';
import { Megaphone } from 'lucide-react';
import { staffApi } from '../api/client';

export const StaffAnnouncementsPage: React.FC = () => {
  const [title, setTitle] = useState('');
  const [content, setContent] = useState('');
  const [priority, setPriority] = useState('NORMAL');
  const [msg, setMsg] = useState('');

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    const res = await staffApi.postAnnouncement({ title, content, priority });
    if (res.success) {
      setMsg('Announcement published and broadcast via live notifications!');
      setTitle(''); setContent('');
    }
  };

  return (
    <div className="container-fluid py-3">
      <h4 className="fw-bold mb-3 d-flex align-items-center gap-2"><Megaphone size={22} /> Announcements Composer</h4>
      {msg && <Alert variant="success" dismissible onClose={() => setMsg('')}>{msg}</Alert>}
      <Card className="border-0 shadow-sm" style={{ maxWidth: 640 }}>
        <Card.Body>
          <Form onSubmit={handleSubmit}>
            <Form.Group className="mb-3">
              <Form.Label className="fw-semibold">Title</Form.Label>
              <Form.Control required value={title} onChange={(e) => setTitle(e.target.value)} placeholder="e.g. CIE-2 Schedule Released" />
            </Form.Group>
            <Form.Group className="mb-3">
              <Form.Label className="fw-semibold">Priority</Form.Label>
              <Form.Select value={priority} onChange={(e) => setPriority(e.target.value)}>
                <option value="NORMAL">Normal</option>
                <option value="IMPORTANT">Important</option>
                <option value="URGENT">Urgent</option>
              </Form.Select>
            </Form.Group>
            <Form.Group className="mb-3">
              <Form.Label className="fw-semibold">Message</Form.Label>
              <Form.Control as="textarea" rows={4} required value={content} onChange={(e) => setContent(e.target.value)} />
            </Form.Group>
            <Button type="submit" variant="primary">Publish Announcement</Button>
          </Form>
        </Card.Body>
      </Card>
    </div>
  );
};
