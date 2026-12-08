import React from 'react';
import { NavLink } from 'react-router-dom';
import { LayoutDashboard, CheckSquare, FileSpreadsheet, CalendarOff, AlertTriangle, Users, BarChart2, Megaphone } from 'lucide-react';
import { useAuth } from '../context/AuthContext';

export const StaffSidebar: React.FC = () => {
  const { user } = useAuth();
  const isProctor = user?.role === 'ROLE_PROCTOR' || user?.role === 'ROLE_SUPER_ADMIN' || user?.role === 'ROLE_DEPT_ADMIN';

  const links = [
    { to: '/staff', label: 'Staff Dashboard', icon: <LayoutDashboard size={18} />, end: true },
    { to: '/staff/attendance', label: 'Mark Attendance', icon: <CheckSquare size={18} /> },
    { to: '/staff/marks', label: 'Marks Entry', icon: <FileSpreadsheet size={18} /> },
    { to: '/staff/class-ops', label: 'Class Operations', icon: <CalendarOff size={18} /> },
    { to: '/staff/absences', label: 'Absence Alerts', icon: <AlertTriangle size={18} /> },
    { to: '/staff/weak-students', label: isProctor ? 'Weak Students & Mentees' : 'Weak Students', icon: <Users size={18} /> },
    { to: '/staff/analytics', label: 'Analytics', icon: <BarChart2 size={18} /> },
    { to: '/staff/announcements', label: 'Announcements', icon: <Megaphone size={18} /> },
    { to: '/staff/suite', label: 'Academic Suite (OBE/Leave)', icon: <LayoutDashboard size={18} /> },
  ];

  return (
    <aside className="portal-sidebar d-none d-md-flex flex-column p-3 bg-white border-end">
      <div className="mb-3 px-2">
        <span className="badge bg-primary-subtle text-primary fw-semibold">STAFF PORTAL</span>
      </div>
      <nav className="nav flex-column gap-1">
        {links.map((link) => (
          <NavLink
            key={link.to}
            to={link.to}
            end={link.end}
            className={({ isActive }) =>
              `nav-link d-flex align-items-center gap-2 rounded px-3 py-2 ${isActive ? 'active bg-primary text-white' : 'text-dark'}`
            }
          >
            {link.icon}
            <span>{link.label}</span>
          </NavLink>
        ))}
      </nav>
    </aside>
  );
};
