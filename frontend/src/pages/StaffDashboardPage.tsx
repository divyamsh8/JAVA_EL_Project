import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Card, Row, Col, Badge, Spinner, Alert } from 'react-bootstrap';
import { BookOpen, Users, CheckSquare, FileSpreadsheet, AlertTriangle, BarChart2 } from 'lucide-react';
import { staffApi } from '../api/client';

export const StaffDashboardPage: React.FC = () => {
  const [data, setData] = useState<any>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    staffApi.getDashboard()
      .then((res) => {
        if (res.success) setData(res.data);
        else setError(res.message || 'Failed to load staff dashboard');
      })
      .catch(() => setError('Unable to load staff dashboard'))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <div className="text-center py-5"><Spinner animation="border" /></div>;
  if (error) return <Alert variant="danger">{error}</Alert>;

  return (
    <div className="container-fluid py-3">
      <div className="d-flex justify-content-between align-items-center mb-4">
        <div>
          <h4 className="mb-1 fw-bold">Staff Dashboard</h4>
          <p className="text-muted mb-0">Welcome, {data?.username} <Badge bg="secondary">{data?.role}</Badge></p>
        </div>
      </div>

      <Row className="g-3 mb-4">
        <Col xs={12} sm={6} lg={3}>
          <Card className="border-0 shadow-sm h-100">
            <Card.Body className="d-flex align-items-center gap-3">
              <div className="p-3 rounded bg-primary-subtle text-primary"><BookOpen size={24} /></div>
              <div>
                <div className="text-muted small">Assigned Subjects</div>
                <div className="fs-4 fw-bold">{data?.assignedSubjectsCount ?? 0}</div>
              </div>
            </Card.Body>
          </Card>
        </Col>
        <Col xs={12} sm={6} lg={3}>
          <Card className="border-0 shadow-sm h-100">
            <Card.Body className="d-flex align-items-center gap-3">
              <div className="p-3 rounded bg-success-subtle text-success"><Users size={24} /></div>
              <div>
                <div className="text-muted small">Assigned Mentees</div>
                <div className="fs-4 fw-bold">{data?.menteesCount ?? 0}</div>
              </div>
            </Card.Body>
          </Card>
        </Col>
      </Row>

      <h5 className="fw-semibold mb-3">Quick Actions</h5>
      <Row className="g-3 mb-4">
        <Col xs={6} md={3}>
          <Link to="/staff/attendance" className="text-decoration-none">
            <Card className="border-0 shadow-sm text-center p-3 h-100">
              <CheckSquare size={28} className="mx-auto mb-2 text-primary" />
              <div className="fw-semibold text-dark">Mark Attendance</div>
            </Card>
          </Link>
        </Col>
        <Col xs={6} md={3}>
          <Link to="/staff/marks" className="text-decoration-none">
            <Card className="border-0 shadow-sm text-center p-3 h-100">
              <FileSpreadsheet size={28} className="mx-auto mb-2 text-success" />
              <div className="fw-semibold text-dark">Enter Marks</div>
            </Card>
          </Link>
        </Col>
        <Col xs={6} md={3}>
          <Link to="/staff/absences" className="text-decoration-none">
            <Card className="border-0 shadow-sm text-center p-3 h-100">
              <AlertTriangle size={28} className="mx-auto mb-2 text-warning" />
              <div className="fw-semibold text-dark">Absence Alerts</div>
            </Card>
          </Link>
        </Col>
        <Col xs={6} md={3}>
          <Link to="/staff/analytics" className="text-decoration-none">
            <Card className="border-0 shadow-sm text-center p-3 h-100">
              <BarChart2 size={28} className="mx-auto mb-2 text-info" />
              <div className="fw-semibold text-dark">Analytics</div>
            </Card>
          </Link>
        </Col>
      </Row>

      <h5 className="fw-semibold mb-3">My Assigned Subjects</h5>
      <Row className="g-3">
        {(data?.assignedSubjects || []).map((subj: any) => (
          <Col xs={12} md={4} key={subj.assignmentId}>
            <Card className="border-0 shadow-sm">
              <Card.Body>
                <div className="d-flex justify-content-between align-items-start mb-2">
                  <Badge bg="primary">{subj.subjectCode}</Badge>
                  <Badge bg="light" text="dark">Sec {subj.section}</Badge>
                </div>
                <h6 className="fw-bold mb-1">{subj.subjectName}</h6>
                <div className="text-muted small">{subj.termName}</div>
              </Card.Body>
            </Card>
          </Col>
        ))}
        {(!data?.assignedSubjects || data.assignedSubjects.length === 0) && (
          <Col><Alert variant="info">No subjects assigned yet.</Alert></Col>
        )}
      </Row>
    </div>
  );
};
