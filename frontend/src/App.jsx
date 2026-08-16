import { Routes, Route, Navigate, Outlet } from 'react-router-dom'
import ProtectedRoute from './components/ProtectedRoute.jsx'
import Layout from './components/Layout.jsx'
import Login from './pages/Login.jsx'
import Register from './pages/Register.jsx'
import StudentDashboard from './pages/student/StudentDashboard.jsx'
import MyComplaints from './pages/student/MyComplaints.jsx'
import NewComplaint from './pages/student/NewComplaint.jsx'
import StudentComplaintDetail from './pages/student/StudentComplaintDetail.jsx'
import StudentProfile from './pages/student/StudentProfile.jsx'
import StaffDashboard from './pages/staff/StaffDashboard.jsx'
import StaffComplaints from './pages/staff/StaffComplaints.jsx'
import StaffComplaintDetail from './pages/staff/StaffComplaintDetail.jsx'
import StaffProfile from './pages/staff/StaffProfile.jsx'
import AdminDashboard from './pages/admin/AdminDashboard.jsx'
import AdminComplaints from './pages/admin/AdminComplaints.jsx'
import AdminComplaintDetail from './pages/admin/AdminComplaintDetail.jsx'
import Students from './pages/admin/Students.jsx'
import StaffManage from './pages/admin/Staff.jsx'
import Departments from './pages/admin/Departments.jsx'
import Categories from './pages/admin/Categories.jsx'
import Analytics from './pages/admin/Analytics.jsx'

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route path="/register" element={<Register />} />
      <Route path="/" element={<Navigate to="/login" replace />} />

      <Route element={<ProtectedRoute role="STUDENT"><Layout><Outlet /></Layout></ProtectedRoute>}>
        <Route path="/student/dashboard" element={<StudentDashboard />} />
        <Route path="/student/complaints" element={<MyComplaints />} />
        <Route path="/student/complaints/new" element={<NewComplaint />} />
        <Route path="/student/complaints/:id" element={<StudentComplaintDetail />} />
        <Route path="/student/profile" element={<StudentProfile />} />
      </Route>

      <Route element={<ProtectedRoute role="STAFF"><Layout><Outlet /></Layout></ProtectedRoute>}>
        <Route path="/staff/dashboard" element={<StaffDashboard />} />
        <Route path="/staff/complaints" element={<StaffComplaints />} />
        <Route path="/staff/complaints/:id" element={<StaffComplaintDetail />} />
        <Route path="/staff/profile" element={<StaffProfile />} />
      </Route>

      <Route element={<ProtectedRoute role="ADMIN"><Layout><Outlet /></Layout></ProtectedRoute>}>
        <Route path="/admin/dashboard" element={<AdminDashboard />} />
        <Route path="/admin/complaints" element={<AdminComplaints />} />
        <Route path="/admin/complaints/:id" element={<AdminComplaintDetail />} />
        <Route path="/admin/students" element={<Students />} />
        <Route path="/admin/staff" element={<StaffManage />} />
        <Route path="/admin/departments" element={<Departments />} />
        <Route path="/admin/categories" element={<Categories />} />
        <Route path="/admin/analytics" element={<Analytics />} />
      </Route>

      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}
