import React, { useEffect, useState } from 'react';
import { Tabs, Tab, Card, Badge, Button, Table, Form, Row, Col, Alert, Spinner, ProgressBar } from 'react-bootstrap';
import { facultySuiteApi, staffApi } from '../api/client';

export const StaffSuitePage: React.FC = () => {
  const [subjects, setSubjects] = useState<any[]>([]);
  const [subjectId, setSubjectId] = useState<number>(1);
  const [profile, setProfile] = useState<any>(null);
  const [lessonPlan, setLessonPlan] = useState<any[]>([]);
  const [courseFiles, setCourseFiles] = useState<any[]>([]);
  const [coAttainment, setCoAttainment] = useState<any[]>([]);
  const [assignments, setAssignments] = useState<any[]>([]);
  const [examData, setExamData] = useState<any>(null);
  const [leaveData, setLeaveData] = useState<any>(null);
  const [feedback, setFeedback] = useState<any>(null);
  const [loading, setLoading] = useState(true);
  const [msg, setMsg] = useState('');

  const [leaveType, setLeaveType] = useState('CL');
  const [startDate, setStartDate] = useState(new Date().toISOString().split('T')[0]);
  const [endDate, setEndDate] = useState(new Date().toISOString().split('T')[0]);
  const [leaveReason, setLeaveReason] = useState('');

  useEffect(() => {
    staffApi.getDashboard().then((res) => {
      if (res.success && res.data?.assignedSubjects?.length) {
        setSubjects(res.data.assignedSubjects);
        setSubjectId(res.data.assignedSubjects[0].subjectId);
      }
    });
    Promise.all([
      facultySuiteApi.getProfile(),
      facultySuiteApi.getExamDuties(),
      facultySuiteApi.getLeaveData(),
    ]).then(([p, e, l]) => {
      if (p.success) setProfile(p.data);
      if (e.success) setExamData(e.data);
      if (l.success) setLeaveData(l.data);
    }).finally(() => setLoading(false));
  }, []);

  useEffect(() => {
    if (!subjectId) return;
    Promise.all([
      facultySuiteApi.getLessonPlan(subjectId),
      facultySuiteApi.getCourseFiles(subjectId),
      facultySuiteApi.getCoAttainment(subjectId),
      facultySuiteApi.getAssignments(subjectId),
      facultySuiteApi.getFeedback(subjectId),
    ]).then(([lp, cf, co, asgn, fb]) => {
      if (lp.success) setLessonPlan(lp.data);
      if (cf.success) setCourseFiles(cf.data);
      if (co.success) setCoAttainment(co.data);
      if (asgn.success) setAssignments(asgn.data);
      if (fb.success) setFeedback(fb.data);
    });
  }, [subjectId]);

  const handleCoverTopic = async (topicId: number) => {
    const res = await facultySuiteApi.markTopicCovered(topicId, 'Covered in class');
    if (res.success) {
      setMsg('Topic marked as covered');
      const lp = await facultySuiteApi.getLessonPlan(subjectId);
      if (lp.success) setLessonPlan(lp.data);
    }
  };

  const handleApplyLeave = async (e: React.FormEvent) => {
    e.preventDefault();
    const res = await facultySuiteApi.applyLeave({ leaveType, startDate, endDate, reason: leaveReason });
    if (res.success) {
      setMsg('Leave request submitted for HOD approval');
      setLeaveReason('');
      const l = await facultySuiteApi.getLeaveData();
      if (l.success) setLeaveData(l.data);
    }
  };

  if (loading) return <div className="text-center py-5"><Spinner animation="border" /></div>;

  return (
    <div className="container-fluid py-3">
      <div className="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-3">
        <h4 className="fw-bold mb-0">Faculty Academic Suite</h4>
        <Form.Select style={{ maxWidth: 280 }} value={subjectId} onChange={(e) => setSubjectId(Number(e.target.value))}>
          {subjects.map((s) => (
            <option key={s.subjectId} value={s.subjectId}>{s.subjectCode} - {s.subjectName}</option>
          ))}
        </Form.Select>
      </div>

      {msg && <Alert variant="success" dismissible onClose={() => setMsg('')}>{msg}</Alert>}

      <Tabs defaultActiveKey="profile" className="mb-3">
        <Tab eventKey="profile" title="Profile & Workload">
          <Card className="border-0 shadow-sm">
            <Card.Body>
              <h5 className="fw-bold">{profile?.username} <Badge bg="primary">{profile?.designation}</Badge></h5>
              <div className="text-muted mb-2">{profile?.department_name} • {profile?.qualification}</div>
              <div>Specialization: <strong>{profile?.specialization || 'N/A'}</strong></div>
              <div>Weekly Workload: <strong>{profile?.weekly_workload_hours ?? 16} hrs/week</strong> • Office: <strong>{profile?.office_room || 'N/A'}</strong></div>
            </Card.Body>
          </Card>
        </Tab>

        <Tab eventKey="lesson" title="Lesson Plan & Course Files">
          <Row className="g-3">
            <Col xs={12} lg={7}>
              <Card className="border-0 shadow-sm">
                <Card.Body>
                  <h6 className="fw-bold mb-3">Syllabus & Lesson Plan</h6>
                  <Table responsive size="sm">
                    <thead><tr><th>Unit</th><th>Topic</th><th>Planned</th><th>Status</th><th>Action</th></tr></thead>
                    <tbody>
                      {lessonPlan.map((t) => (
                        <tr key={t.id}>
                          <td>{t.unit_number}</td>
                          <td>{t.topic_title}</td>
                          <td>{t.planned_date}</td>
                          <td><Badge bg={t.status === 'COMPLETED' ? 'success' : 'secondary'}>{t.status}</Badge></td>
                          <td>
                            {t.status !== 'COMPLETED' && (
                              <Button size="sm" variant="outline-success" onClick={() => handleCoverTopic(t.id)}>Mark Covered</Button>
                            )}
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </Table>
                </Card.Body>
              </Card>
            </Col>
            <Col xs={12} lg={5}>
              <Card className="border-0 shadow-sm">
                <Card.Body>
                  <h6 className="fw-bold mb-3">Course Files</h6>
                  {courseFiles.map((cf) => (
                    <div key={cf.id} className="d-flex justify-content-between align-items-center border-bottom py-2">
                      <div>
                        <div className="fw-semibold small">{cf.title}</div>
                        <div className="text-muted" style={{ fontSize: 12 }}>{cf.doc_type} • v{cf.version_no}</div>
                      </div>
                      <Badge bg={cf.approval_status === 'APPROVED' ? 'success' : 'warning'}>{cf.approval_status}</Badge>
                    </div>
                  ))}
                </Card.Body>
              </Card>
            </Col>
          </Row>
        </Tab>

        <Tab eventKey="obe" title="CO/PO Attainment & Assignments">
          <Row className="g-3">
            <Col xs={12} md={6}>
              <Card className="border-0 shadow-sm">
                <Card.Body>
                  <h6 className="fw-bold mb-3">Course Outcome (CO) Attainment</h6>
                  {coAttainment.map((co) => (
                    <div key={co.id} className="mb-3">
                      <div className="d-flex justify-content-between small fw-semibold">
                        <span>{co.co_code}: {co.description}</span>
                        <span>{co.attained_percent}% (Target {co.target_percent}%)</span>
                      </div>
                      <ProgressBar
                        now={Number(co.attained_percent)}
                        variant={Number(co.attained_percent) >= Number(co.target_percent) ? 'success' : 'warning'}
                      />
                    </div>
                  ))}
                </Card.Body>
              </Card>
            </Col>
            <Col xs={12} md={6}>
              <Card className="border-0 shadow-sm">
                <Card.Body>
                  <h6 className="fw-bold mb-3">Assignments</h6>
                  {assignments.map((a) => (
                    <div key={a.id} className="border-bottom py-2">
                      <div className="fw-semibold">{a.title}</div>
                      <div className="small text-muted">Due: {a.due_date} • Max Marks: {a.max_marks}</div>
                    </div>
                  ))}
                </Card.Body>
              </Card>
            </Col>
          </Row>
        </Tab>

        <Tab eventKey="exams" title="Exam Duties & Valuation">
          <Row className="g-3">
            <Col xs={12} md={6}>
              <Card className="border-0 shadow-sm">
                <Card.Body>
                  <h6 className="fw-bold mb-3">Invigilation Duties</h6>
                  {(examData?.duties || []).map((d: any) => (
                    <div key={d.id} className="border-bottom py-2">
                      <div className="fw-semibold">{d.exam_name} ({d.duty_type})</div>
                      <div className="small text-muted">{d.exam_date} • {d.session_slot} • Room {d.room_no}</div>
                    </div>
                  ))}
                </Card.Body>
              </Card>
            </Col>
            <Col xs={12} md={6}>
              <Card className="border-0 shadow-sm">
                <Card.Body>
                  <h6 className="fw-bold mb-3">Answer Script Valuation</h6>
                  {(examData?.valuations || []).map((v: any) => (
                    <div key={v.id} className="mb-2">
                      <div className="fw-semibold">{v.subject_code} - {v.subject_title}</div>
                      <ProgressBar now={(v.evaluated_scripts / v.total_scripts) * 100} label={`${v.evaluated_scripts}/${v.total_scripts}`} />
                    </div>
                  ))}
                </Card.Body>
              </Card>
            </Col>
          </Row>
        </Tab>

        <Tab eventKey="leave" title="Leave & Feedback">
          <Row className="g-3">
            <Col xs={12} md={6}>
              <Card className="border-0 shadow-sm">
                <Card.Body>
                  <h6 className="fw-bold mb-2">Apply Faculty Leave</h6>
                  <div className="small text-muted mb-3">
                    Balances: CL {leaveData?.balance?.casual_leave ?? 0} | EL {leaveData?.balance?.earned_leave ?? 0} | DL {leaveData?.balance?.duty_leave ?? 0}
                  </div>
                  <Form onSubmit={handleApplyLeave}>
                    <Row className="g-2 mb-2">
                      <Col><Form.Select value={leaveType} onChange={(e) => setLeaveType(e.target.value)}><option value="CL">Casual Leave</option><option value="EL">Earned Leave</option><option value="DL">Duty Leave</option></Form.Select></Col>
                      <Col><Form.Control type="date" value={startDate} onChange={(e) => setStartDate(e.target.value)} /></Col>
                      <Col><Form.Control type="date" value={endDate} onChange={(e) => setEndDate(e.target.value)} /></Col>
                    </Row>
                    <Form.Control className="mb-2" required placeholder="Reason" value={leaveReason} onChange={(e) => setLeaveReason(e.target.value)} />
                    <Button type="submit" size="sm" variant="primary">Submit Leave</Button>
                  </Form>
                </Card.Body>
              </Card>
            </Col>
            <Col xs={12} md={6}>
              <Card className="border-0 shadow-sm">
                <Card.Body>
                  <h6 className="fw-bold mb-3">Anonymized Teaching Feedback</h6>
                  {feedback?.visible ? (
                    <div>
                      <div>Responses: <strong>{feedback.summary.response_count}</strong></div>
                      <div>Clarity: <strong>{feedback.summary.avg_clarity} / 5</strong></div>
                      <div>Punctuality: <strong>{feedback.summary.avg_punctuality} / 5</strong></div>
                      <div>Engagement: <strong>{feedback.summary.avg_engagement} / 5</strong></div>
                    </div>
                  ) : (
                    <Alert variant="info">{feedback?.reason || 'No feedback available'}</Alert>
                  )}
                </Card.Body>
              </Card>
            </Col>
          </Row>
        </Tab>
      </Tabs>
    </div>
  );
};
