(() => {
    const getRole = () => {
        const r = String(sessionStorage.getItem('userRole') || '').trim().toLowerCase();
        return r || 'admin';
    };

    const getUserId = () => String(sessionStorage.getItem('userId') || '').trim();

    const isAdmin = () => getRole() === 'admin';
    const isTeacher = () => {
        const r = getRole();
        return r === 'teacher' || r === 'admin';
    };
    const isStudent = () => getRole() === 'student';

    const canManageReport = (report) => {
        const r = getRole();
        if (r === 'admin') return true;
        if (r === 'teacher') return String(report?.createdBy || '').trim() === 'teacher';
        return false;
    };

    const canViewReport = (report) => {
        if (!isStudent()) return true;
        const uid = getUserId();
        if (!uid) return false;
        const dim = String(report?.dimension || '');
        if (dim === 'group') return String(report?.status || '') === 'issued';
        if (String(report?.studentId || '') === uid) return true;
        const rec = Array.isArray(report?.recipients) ? report.recipients.map(String) : [];
        return rec.includes(uid);
    };

    window.FrontAuthz = {
        getRole,
        getUserId,
        isAdmin,
        isTeacher,
        isStudent,
        canManageReport,
        canViewReport
    };
})();

