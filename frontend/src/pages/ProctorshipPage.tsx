import React, { useEffect, useState } from 'react';
import { Card, Spinner, Alert, Table } from 'react-bootstrap';
import { insightsApi } from '../api/client';

export const ProctorshipPage: React.FC = () => {
  const [data, setData] = useState<any>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    insightsApi.getProctorship()
      .then((res) => { if (res.success) setData(res.data); })
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <div className="text-center py-5"><Spinner animation="border" /></div>;

  return (
    <div className="container-fluid py-3">
      <h4 className="fw-bold mb-3">Proctorship & Mentoring</h4>
      <Card className="border-0 shadow-sm mb-4">
        <Card.Body>
          <h6 className="fw-bold">Assigned Proctor</h6>
          {data?.proctor?.username ? (
            <div>
              <div>Name/ID: <strong>{data.proctor.username}</strong> ({data.proctor.designation || 'Faculty Proctor'})</div>
              <div className="small text-muted">Email: {data.proctor.email} • Phone: {data.proctor.phone} • Office: {data.proctor.office_room || 'N/A'}</div>
            </div>
          ) : <Alert variant="info" className="mb-0">No proctor assigned yet.</Alert>}
        </Card.Body>
      </Card>

      <Card className="border-0 shadow-sm">
        <Card.Body>
          <h6 className="fw-bold mb-3">Mentor Meeting History & Minutes</h6>
          {data?.meetings?.length ? (
            <Table responsive size="sm" className="mb-0">
              <thead><tr><th>Date</th><th>Agenda</th><th>Minutes</th></tr></thead>
              <tbody>
                {data.meetings.map((m: any, i: number) => (
                  <tr key={i}><td>{m.meeting_date}</td><td>{m.agenda}</td><td>{m.minutes}</td></tr>
                ))}
              </tbody>
            </Table>
          ) : <Alert variant="info" className="mb-0">No mentor meetings recorded yet.</Alert>}
        </Card.Body>
      </Card>
    </div>
  );
};
