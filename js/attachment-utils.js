(() => {
    const MAX_FILE_COUNT = 3;
    const MAX_FILE_SIZE = 20 * 1024 * 1024;
    const ALLOWED_EXT = new Set([
        'doc', 'docx',
        'pdf',
        'xls', 'xlsx',
        'ppt', 'pptx',
        'png', 'jpg', 'jpeg', 'gif', 'webp'
    ]);

    const getExt = (name) => {
        const s = String(name || '').trim().toLowerCase();
        const idx = s.lastIndexOf('.');
        if (idx === -1) return '';
        return s.slice(idx + 1);
    };

    const formatSize = (bytes) => {
        const n = Number(bytes) || 0;
        if (n < 1024) return `${n}B`;
        const kb = n / 1024;
        if (kb < 1024) return `${kb.toFixed(1)}KB`;
        const mb = kb / 1024;
        return `${mb.toFixed(1)}MB`;
    };

    const loadMeta = () => {
        try {
            const raw = sessionStorage.getItem('answerAttachmentMeta:v1');
            if (!raw) return {};
            const parsed = JSON.parse(raw);
            return parsed && typeof parsed === 'object' ? parsed : {};
        } catch {
            return {};
        }
    };

    const saveMeta = (meta) => {
        try {
            sessionStorage.setItem('answerAttachmentMeta:v1', JSON.stringify(meta && typeof meta === 'object' ? meta : {}));
        } catch {
        }
    };

    const memFiles = new Map();

    const makeFileId = () => `att-${Date.now()}-${Math.floor(Math.random() * 9000 + 1000)}`;

    const getKey = ({ attemptKey, questionId }) => `${String(attemptKey || '').trim()}::${String(questionId || '').trim()}`;

    const getAttachments = ({ attemptKey, questionId }) => {
        const key = getKey({ attemptKey, questionId });
        const meta = loadMeta();
        const list = meta?.[key];
        return Array.isArray(list) ? list : [];
    };

    const setAttachments = ({ attemptKey, questionId, attachments }) => {
        const key = getKey({ attemptKey, questionId });
        const meta = loadMeta();
        meta[key] = Array.isArray(attachments) ? attachments : [];
        saveMeta(meta);
    };

    const validateFiles = ({ existingCount, files }) => {
        const list = Array.from(files || []);
        const errs = [];
        const okFiles = [];
        if (existingCount >= MAX_FILE_COUNT) {
            errs.push(`最多可上传 ${MAX_FILE_COUNT} 个文件`);
            return { ok: false, errors: errs, accepted: [] };
        }
        list.forEach(f => {
            if (!f) return;
            if (existingCount + okFiles.length >= MAX_FILE_COUNT) return;
            const ext = getExt(f.name);
            if (!ALLOWED_EXT.has(ext)) {
                errs.push(`不支持的文件类型：${String(f.name || '')}`);
                return;
            }
            const size = Number(f.size) || 0;
            if (size <= 0 || size > MAX_FILE_SIZE) {
                errs.push(`文件大小不符合要求（<=20MB）：${String(f.name || '')}`);
                return;
            }
            okFiles.push(f);
        });
        return { ok: okFiles.length > 0, errors: errs, accepted: okFiles };
    };

    const addFiles = ({ attemptKey, questionId, files }) => {
        const current = getAttachments({ attemptKey, questionId });
        const v = validateFiles({ existingCount: current.length, files });
        if (!v.ok) return { ok: false, errors: v.errors, added: [] };
        const added = v.accepted.map(f => {
            const id = makeFileId();
            memFiles.set(`${getKey({ attemptKey, questionId })}::${id}`, f);
            return {
                id,
                name: String(f.name || ''),
                size: Number(f.size) || 0,
                ext: getExt(f.name),
                createdAt: Date.now()
            };
        });
        const next = current.concat(added).slice(0, MAX_FILE_COUNT);
        setAttachments({ attemptKey, questionId, attachments: next });
        return { ok: true, errors: v.errors, added };
    };

    const removeFile = ({ attemptKey, questionId, fileId }) => {
        const id = String(fileId || '').trim();
        if (!id) return;
        const key = getKey({ attemptKey, questionId });
        const current = getAttachments({ attemptKey, questionId });
        const next = current.filter(x => String(x?.id || '') !== id);
        setAttachments({ attemptKey, questionId, attachments: next });
        memFiles.delete(`${key}::${id}`);
    };

    const openFile = ({ attemptKey, questionId, fileId }) => {
        const id = String(fileId || '').trim();
        if (!id) return { ok: false, reason: 'missing_id' };
        const key = getKey({ attemptKey, questionId });
        const f = memFiles.get(`${key}::${id}`) || null;
        if (!f) return { ok: false, reason: 'not_in_memory' };
        const url = URL.createObjectURL(f);
        window.open(url, '_blank');
        setTimeout(() => URL.revokeObjectURL(url), 20_000);
        return { ok: true };
    };

    window.AttachmentUtils = {
        MAX_FILE_COUNT,
        MAX_FILE_SIZE,
        ALLOWED_EXT: Array.from(ALLOWED_EXT),
        formatSize,
        getAttachments,
        addFiles,
        removeFile,
        openFile
    };
})();

