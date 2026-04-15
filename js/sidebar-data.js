const sidebarData = [
    {
        id: 'diagnosis',
        label: '测评中心',
        icon: 'ri-pulse-line',
        subModules: [
            { id: 'question-bank', label: '题库管理' },
            { id: 'homework-library', label: '作业库' },
            { id: 'paper-mgmt', label: '试卷库' },
            { id: 'assessment-mgmt', label: '测评管理' }
        ]
    },
    {
        id: 'teacher-marking',
        label: '教师阅卷',
        icon: 'ri-edit-2-line',
        subModules: [
            { id: 'marking-tasks', label: '阅卷任务' }
        ]
    },
    {
        id: 'report-center',
        label: '报告中心',
        icon: 'ri-file-chart-line',
        subModules: [
            { id: 'report-library', label: '报告库' },
            { id: 'report-templates', label: '模板管理' }
        ]
    },
    {
        id: 'personality-model',
        label: '性格测评',
        icon: 'ri-psychotherapy-line',
        subModules: []
    },
    {
        id: 'job-model',
        label: '岗位模型管理',
        icon: 'ri-briefcase-line',
        subModules: []
    }
];
