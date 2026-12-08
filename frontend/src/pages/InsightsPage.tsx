import React, { useEffect, useState } from 'react';
import { Card, Row, Col, Badge, Spinner, Alert, Table } from 'react-bootstrap';
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, CartesianGrid } from 'recharts';
import { Activity, ShieldAlert, CheckCircle } from 'lucide-react';
import { insightsApi } from '../api/client';

export const InsightsPage: React.FC = () => {
  const [data, setData] = useState<any>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    insightsApi.getOverview()
      .then((res) => { if (res.success) setData(res.data); else setError('Failed to load insights'); })
      .catch(() => setError('Unable to load insights'))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <div className="text-center py-5"><Spinner animation="border" /></div>;
  if (error) return <Alert variant="danger">{error}</Alert>;

  const healthColor = data?.healthStatus === 'HEALTHY' ? 'success' : (data?.healthStatus === 'WATCH' ? 'warning' : 'danger');

  return (
    <div className="container-fluid py-3">
      <h4 className="fw-bold mb-3 d-flex align-items-center gap-2">
        <Activity size={22} /> Academic Health & Insights
      </h4>

      <Row className="g-3 mb-4">
        <Col xs={12} md={4}>
          <Card className="border-0 shadow-sm h-100">
            <Card.Body>
              <div className="text-muted small">Overall Academic Health</div>
              <div className="d-flex align-items-center gap-2 mt-1">
                {data?.healthStatus === 'HEALTHY' ? <CheckCircle className="text-success" /> : <ShieldAlert className="text-warning" />}
                <Badge bg={healthColor} className="fs-6">{data?.healthStatus}</Badge>
              </div>
            </Card.Body>
          </Card>
        </Col>
        <Col xs={6} md={4}>
          <Card className="border-0 shadow-sm h-100">
            <Card.Body>
              <div className="text-muted small">Overall Attendance</div>
              <div className="fs-4 fw-bold">{data?.overallAttendance ?? 0}%</div>
            </Card.Body>
          </Card>
        </Col>
        <Col xs={6} md={4}>
          <Card className="border-0 shadow-sm h-100">
            <Card.Body>
              <div className="text-muted small">Subjects Below 85% / 75%</div>
              <div className="fs-4 fw-bold">
                <Badge bg="warning" text="dark" className="me-2">{data?.below85Count ?? 0} &lt;85%</Badge>
                <Badge bg="danger">{data?.below75Count ?? 0} &lt;75%</Badge>
              </div>
            </Card.Body>
          </Card>
        </Col>
      </Row>

      <Card className="border-0 shadow-sm mb-4">
        <Card.Body>
          <h6 className="fw-bold mb-3">Subject Attendance % vs Safe-to-Skip</h6>
          {data?.attendanceSubjects?.length ? (
            <div style={{ width: '100%', height: 260 }}>
              <ResponsiveContainer>
                <BarChart data={data.attendanceSubjects}>
                  <CartesianGrid strokeDasharray="3 3" />
                  <XAxis dataKey="subjectCode" />
                  <YAxis domain={[0, 100]} />
                  <Tooltip />
                  <Bar dataKey="currentPct" fill="#1a4f8a" radius={[4, 4, 0, 0]} />
                </BarChart>
              </ResponsiveContainer>
            </div>
          ) : <Alert variant="info">No attendance data available.</Alert>}
        </Card.Body>
      </Card>

      <Card className="border-0 shadow-sm">
        <Card.Body>
          <h6 className="fw-bold mb-2">Attendance Intelligence Summary</h6>
          <Table responsive size="sm" className="mb-0">
            <thead>
              <tr><th>Subject</th><th>Current %</th><th>Safe to Skip</th><th>Must Attend</th></tr>
            </thead>
            <tbody>
              {(data?.attendanceSubjects || []).map((s: any) => (
                <tr key={s.subjectId}>
                  <td>{s.subjectCode} - {s.subjectTitle}</td>
                  <td>{s.currentPct}%</td>
                  <td className="text-success fw-semibold">{s.safeToSkip}</td>
                  <td className="text-danger fw-semibold">{s.mustAttendToRecover}</td>
                </tr>
              ))}
            </tbody>
          </Table>
        </Card.Body>
      </Card>
    </div>
  );
};
