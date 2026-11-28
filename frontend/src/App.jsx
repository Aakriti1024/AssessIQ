import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom'
import TeacherDashboard from './pages/teacher/TeacherDashboard'
import Login from './pages/auth/Login'
import Signup from './pages/auth/Signup'
import StudentDashboard from './pages/student/StudentDashboard'
import ExamPage from './pages/student/ExamPage'
import CreateAssessment from './pages/teacher/CreateAssessment'
import QuestionBank from './pages/teacher/QuestionBank'
import ManageAssessment from './pages/teacher/ManageAssessment'
import AdminDashboard from './pages/admin/AdminDashboard'
import ProtectedRoute from './components/ProtectedRoute'

function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<Navigate to="/login" replace />} />
        <Route path="/login" element={<Login />} />
        <Route path="/signup" element={<Signup />} />

        <Route
          path="/admin"
          element={
            <ProtectedRoute roles={['ADMIN']}>
              <AdminDashboard />
            </ProtectedRoute>
          }
        />

        <Route
          path="/student"
          element={
            <ProtectedRoute roles={['STUDENT']}>
              <StudentDashboard />
            </ProtectedRoute>
          }
        />
        <Route
          path="/student/exam/:attemptId"
          element={
            <ProtectedRoute roles={['STUDENT']}>
              <ExamPage />
            </ProtectedRoute>
          }
        />

        <Route
          path="/teacher"
          element={
            <ProtectedRoute roles={['TEACHER']}>
              <TeacherDashboard />
            </ProtectedRoute>
          }
        />
        <Route
          path="/teacher/assessments/new"
          element={
            <ProtectedRoute roles={['TEACHER']}>
              <CreateAssessment />
            </ProtectedRoute>
          }
        />
        <Route
          path="/teacher/questions"
          element={
            <ProtectedRoute roles={['TEACHER']}>
              <QuestionBank />
            </ProtectedRoute>
          }
        />
        <Route
          path="/teacher/assessments/:assessmentId"
          element={
            <ProtectedRoute roles={['TEACHER']}>
              <ManageAssessment />
            </ProtectedRoute>
          }
        />

        <Route path="*" element={<Navigate to="/login" replace />} />
      </Routes>
    </BrowserRouter>
  )
}

export default App
