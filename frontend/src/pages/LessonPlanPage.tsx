import React, { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { Card, Badge, ProgressBar, Table, Spinner } from 'react-bootstrap';
import { insightsApi } from '../api/client';

export const LessonPlanPage: React.FC = () => {
  const { subjectId } = useParams();
  const [data, setData] = useState<any>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    insightsApi.getLessonPlan(Number(subjectId || 1))
      .then((res) => { if (res.success) setData(res.data); })
      .finally(() => setLoading(false));
  }, [subjectId]);

  if (loading) return <div className="text-center py-5"><Spinner animation="border" /></div>;

  return (
    <div className="container-fluid py-3">
      <h4 className="fw-bold mb-3">Course Lesson Plan</h4>
      <Card className="border-0 shadow-sm mb-3">
        <Card.Body>
          <div className="small fw-semibold mb-1">Syllabus Coverage: {data?.coveragePercent ?? 0}%</div>
          <ProgressBar now={data?.coveragePercent ?? 0} variant="success" />
        </Card.Body>
      </Card>
      <Card className="border-0 shadow-sm">
        <Table responsive className="mb-0">
          <thead><tr><th>Unit</th><th>Topic</th><th>Planned</th><th>Actual</th><th>Status</th></tr></thead>
          <tbody>
            {(data?.topics || []).map((t: any, i: number) => (
              <tr key={i}>
                <td>{t.unit_number}</td>
                <td>{t.topic_title}</td>
                <td>{t.planned_date}</td>
                <td>{t.actual_date || '-'}</td>
                <td><Badge bg={t.status === 'COMPLETED' ? 'success' : 'secondary'}>{t.status}</Badge></td>
              </tr>
            ))}
          </tbody>
        </Table>
      </Card>
    </div>
  );
};
