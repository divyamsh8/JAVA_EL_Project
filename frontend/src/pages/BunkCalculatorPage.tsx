import React, { useEffect, useState } from 'react';
import { Card, Row, Col, Badge, Form, Button, ProgressBar, Alert, Spinner } from 'react-bootstrap';
import { Calculator, Vote } from 'lucide-react';
import { studentApi } from '../api/client';

export const BunkCalculatorPage: React.FC = () => {
  const [whatIfSkip, setWhatIfSkip] = useState(0);
  const [calc, setCalc] = useState<any>(null);
  const [polls, setPolls] = useState<any[]>([]);
  const [subjectId, setSubjectId] = useState<number | ''>('');
  const [question, setQuestion] = useState('');
  const [targetDate, setTargetDate] = useState(new Date(Date.now() + 86400000).toISOString().split('T')[0]);
  const [loading, setLoading] = useState(true);
  const [msg, setMsg] = useState<{ type: string; text: string } | null>(null);

  const loadAll = (skipVal: number) => {
    Promise.all([studentApi.getBunkCalculator(skipVal), studentApi.getPolls()])
      .then(([cRes, pRes]) => {
        if (cRes.success) {
          setCalc(cRes.data);
          if (!subjectId && cRes.data.subjects?.length) setSubjectId(cRes.data.subjects[0].subjectId);
        }
        if (pRes.success) setPolls(pRes.data);
      })
      .finally(() => setLoading(false));
  };

  useEffect(() => { loadAll(whatIfSkip); }, [whatIfSkip]);

  const handleCreatePoll = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!subjectId) return;
    try {
      const res = await studentApi.createPoll({ subjectId: Number(subjectId), question, targetDate });
      if (res.success) {
        setMsg({ type: 'success', text: 'Class poll created!' });
        setQuestion('');
        loadAll(whatIfSkip);
      }
    } catch (err: any) {
      setMsg({ type: 'danger', text: err.response?.data?.message || 'Failed to create poll' });
    }
  };

  const handleVote = async (pollId: number, vote: string) => {
    try {
      const res = await studentApi.votePoll(pollId, vote);
      if (res.success) {
        setPolls((prev) => prev.map((p) => (p.id === pollId ? res.data : p)));
      }
    } catch (err: any) {
      setMsg({ type: 'danger', text: err.response?.data?.message || 'Vote failed' });
    }
  };

  if (loading) return <div className="text-center py-5"><Spinner animation="border" /></div>;

  return (
    <div className="container-fluid py-3">
      <h4 className="fw-bold mb-3 d-flex align-items-center gap-2">
        <Calculator size={22} /> Bunk Calculator & Class Polls
      </h4>
      {msg && <Alert variant={msg.type} dismissible onClose={() => setMsg(null)}>{msg.text}</Alert>}

      <Card className="border-0 shadow-sm mb-4">
        <Card.Body>
          <Form.Label className="fw-semibold">
            What-if Simulator: If I skip <Badge bg="primary">{whatIfSkip}</Badge> upcoming classes (Threshold: {calc?.threshold ?? 75}%)
          </Form.Label>
          <Form.Range min={0} max={10} value={whatIfSkip} onChange={(e) => setWhatIfSkip(Number(e.target.value))} />
        </Card.Body>
      </Card>

      <Row className="g-3 mb-4">
        {(calc?.subjects || []).map((s: any) => (
          <Col xs={12} md={6} lg={4} key={s.subjectId}>
            <Card className="border-0 shadow-sm h-100">
              <Card.Body>
                <div className="d-flex justify-content-between align-items-start mb-2">
                  <Badge bg="secondary">{s.subjectCode}</Badge>
                  <Badge bg={s.dropsBelowThreshold ? 'danger' : 'success'}>
                    Safe Score: {s.safeScore}
                  </Badge>
                </div>
                <h6 className="fw-bold">{s.subjectTitle}</h6>
                <div className="small text-muted mb-2">
                  Attended {s.classesAttended} / {s.classesHeld} ({s.currentPct}%)
                </div>
                <ProgressBar
                  now={s.whatIfPct}
                  variant={s.dropsBelowThreshold ? 'danger' : 'success'}
                  label={`${s.whatIfPct}%`}
                  className="mb-2"
                />
                {s.safeToSkip > 0 ? (
                  <div className="small text-success fw-semibold">Can safely skip: {s.safeToSkip} classes</div>
                ) : (
                  <div className="small text-danger fw-semibold">Must attend: {s.mustAttendToRecover} classes to recover</div>
                )}
              </Card.Body>
            </Card>
          </Col>
        ))}
      </Row>

      <h5 className="fw-bold mb-3 d-flex align-items-center gap-2"><Vote size={20} /> Class Polls</h5>
      <Row className="g-4">
        <Col xs={12} md={5}>
          <Card className="border-0 shadow-sm">
            <Card.Body>
              <h6 className="fw-bold mb-3">Start a Class Poll</h6>
              <Form onSubmit={handleCreatePoll}>
                <Form.Group className="mb-2">
                  <Form.Label className="small">Subject</Form.Label>
                  <Form.Select value={subjectId} onChange={(e) => setSubjectId(Number(e.target.value))}>
                    {(calc?.subjects || []).map((s: any) => (
                      <option key={s.subjectId} value={s.subjectId}>{s.subjectCode} - {s.subjectTitle}</option>
                    ))}
                  </Form.Select>
                </Form.Group>
                <Form.Group className="mb-2">
                  <Form.Label className="small">Target Date</Form.Label>
                  <Form.Control type="date" value={targetDate} onChange={(e) => setTargetDate(e.target.value)} />
                </Form.Group>
                <Form.Group className="mb-3">
                  <Form.Label className="small">Question</Form.Label>
                  <Form.Control required value={question} onChange={(e) => setQuestion(e.target.value)} placeholder="e.g. Skip 4th period tomorrow?" />
                </Form.Group>
                <Button type="submit" variant="primary" size="sm">Create Poll</Button>
              </Form>
            </Card.Body>
          </Card>
        </Col>
        <Col xs={12} md={7}>
          <div className="d-flex flex-column gap-3">
            {polls.map((p) => (
              <Card key={p.id} className="border-0 shadow-sm">
                <Card.Body>
                  <div className="d-flex justify-content-between mb-1">
                    <Badge bg="info">{p.subjectCode}</Badge>
                    <span className="small text-muted">By {p.creatorName} • {p.targetDate}</span>
                  </div>
                  <h6 className="fw-bold mb-2">{p.question}</h6>
                  <div className="d-flex gap-2 mb-2">
                    <Button size="sm" disabled={p.hasVoted} variant="outline-success" onClick={() => handleVote(p.id, 'YES')}>
                      Yes ({p.yesCount})
                    </Button>
                    <Button size="sm" disabled={p.hasVoted} variant="outline-danger" onClick={() => handleVote(p.id, 'NO')}>
                      No ({p.noCount})
                    </Button>
                    <Button size="sm" disabled={p.hasVoted} variant="outline-secondary" onClick={() => handleVote(p.id, 'MAYBE')}>
                      Maybe ({p.maybeCount})
                    </Button>
                  </div>
                  <div className="small text-muted">Total votes: {p.totalVotes} {p.hasVoted && '• You voted'}</div>
                </Card.Body>
              </Card>
            ))}
            {polls.length === 0 && <Alert variant="info">No active class polls.</Alert>}
          </div>
        </Col>
      </Row>
    </div>
  );
};
