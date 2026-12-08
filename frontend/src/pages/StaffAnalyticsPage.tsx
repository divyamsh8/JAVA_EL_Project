import React, { useEffect, useState } from 'react';
import { Card, Row, Col, Spinner, Alert, Button, Table } from 'react-bootstrap';
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, CartesianGrid } from 'recharts';
import { Download } from 'lucide-react';
import { analyticsApi } from '../api/client';

export const StaffAnalyticsPage: React.FC = () => {
  const [data, setData] = useState<any>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    analyticsApi.getStaffAnalytics()
      .then((res) => { if (res.success) setData(res.data); else setError('Failed to load analytics'); })
      .catch(() => setError('Error loading analytics'))
      .finally(() => setLoading(false));
  }, []);

  const exportCsv = () => {
    if (!data?.subjectAttendance) return;
    const rows = [['Subject', 'Avg Attendance %', 'Records'], ...data.subjectAttendance.map((r: any) => [r.subject, r.avgAttendance, r.records])];
    const csv = rows.map((r) => r.join(',')).join('\n');
    const blob = new Blob([csv], { type: 'text/csv' });
    const a = document.createElement('a');
    a.href = URL.createObjectURL(blob);
    a.download = 'staff_attendance_analytics.csv';
    a.click();
  };

  if (loading) return <div className="text-center py-5"><Spinner animation="border" /></div>;
  if (error) return <Alert variant="danger">{error}</Alert>;

  return (
    <div className="container-fluid py-3">
      <div className="d-flex justify-content-between align-items-center mb-3">
        <h4 className="fw-bold mb-0">Faculty Analytics</h4>
        <Button size="sm" variant="outline-primary" onClick={exportCsv} className="d-flex align-items-center gap-1">
          <Download size={16} /> Export CSV
        </Button>
      </div>

      <Row className="g-4 mb-4">
        <Col xs={12} lg={6}>
          <Card className="border-0 shadow-sm h-100">
            <Card.Body>
              <h6 className="fw-bold mb-3">Subject-wise Average Attendance (%)</h6>
              {data?.subjectAttendance?.length ? (
                <div style={{ width: '100%', height: 260 }}>
                  <ResponsiveContainer>
                    <BarChart data={data.subjectAttendance}>
                      <CartesianGrid strokeDasharray="3 3" />
                      <XAxis dataKey="subject" tick={{ fontSize: 11 }} />
                      <YAxis domain={[0, 100]} />
                      <Tooltip />
                      <Bar dataKey="avgAttendance" fill="#1a4f8a" radius={[4, 4, 0, 0]} />
                    </BarChart>
                  </ResponsiveContainer>
                </div>
              ) : <Alert variant="info">No attendance data available.</Alert>}
            </Card.Body>
          </Card>
        </Col>

        <Col xs={12} lg={6}>
          <Card className="border-0 shadow-sm h-100">
            <Card.Body>
              <h6 className="fw-bold mb-3">Internal Marks Distribution</h6>
              {data?.marksDistribution?.length ? (
                <div style={{ width: '100%', height: 260 }}>
                  <ResponsiveContainer>
                    <BarChart data={data.marksDistribution}>
                      <CartesianGrid strokeDasharray="3 3" />
                      <XAxis dataKey="band" />
                      <YAxis allowDecimals={false} />
                      <Tooltip />
                      <Bar dataKey="count" fill="#2e7d32" radius={[4, 4, 0, 0]} />
                    </BarChart>
                  </ResponsiveContainer>
                </div>
              ) : <Alert variant="info">No marks data available.</Alert>}
            </Card.Body>
          </Card>
        </Col>
      </Row>

      <Card className="border-0 shadow-sm">
        <Card.Body>
          <h6 className="fw-bold mb-2">Accessible Data Summary (Below-Threshold Records: {data?.belowThresholdCount ?? 0})</h6>
          <Table responsive size="sm" className="mb-0">
            <thead>
              <tr><th>Subject</th><th>Avg Attendance %</th><th>Records</th></tr>
            </thead>
            <tbody>
              {(data?.subjectAttendance || []).map((r: any, idx: number) => (
                <tr key={idx}><td>{r.subject}</td><td>{r.avgAttendance}%</td><td>{r.records}</td></tr>
              ))}
            </tbody>
          </Table>
        </Card.Body>
      </Card>
    </div>
  );
};
