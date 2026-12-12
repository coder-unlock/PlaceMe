import { Routes, Route } from 'react-router-dom';
import { NotificationProvider } from './context/NotificationContext.jsx';
import NavBar from './components/NavBar.jsx';
import NotificationToast from './components/NotificationToast.jsx';
import Home from './pages/Home.jsx';
import Jobs from './pages/Jobs.jsx';
import Login from './pages/Login.jsx';
import Signup from './pages/Signup.jsx';
import MyApplications from './pages/MyApplications.jsx';
import PostJob from './pages/PostJob.jsx';
import Applicants from './pages/Applicants.jsx';

export default function App() {
  return (
    <NotificationProvider>
      <NavBar />
      <NotificationToast />
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/jobs" element={<Jobs />} />
        <Route path="/login" element={<Login />} />
        <Route path="/signup" element={<Signup />} />
        <Route path="/applications" element={<MyApplications />} />
        <Route path="/post-job" element={<PostJob />} />
        <Route path="/jobs/:jobId/applicants" element={<Applicants />} />
      </Routes>
    </NotificationProvider>
  );
}
