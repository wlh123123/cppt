(() => {
    const round1 = (n) => Math.round(Number(n || 0) * 10) / 10;

    const normText = (v) => String(v ?? '')
        .trim()
        .toLowerCase()
        .replace(/\s+/g, '')
        .replace(/[，、;；]/g, ',');

    const toBool = (v) => {
        const s = String(v ?? '').trim();
        if (s === 'true' || s === '1' || s === '正确') return true;
        if (s === 'false' || s === '0' || s === '错误') return false;
        return null;
    };

    const parseChoiceSet = (v) => {
        const s = normText(v);
        if (!s) return new Set();
        return new Set(s.split(',').map(x => x.trim()).filter(Boolean));
    };

    const parseBlankAnswers = (v) => {
        const raw = String(v ?? '').trim();
        if (!raw) return [];
        return raw.split(/[|,，;；]/).map(s => s.trim()).filter(Boolean);
    };

    const normalizeQuestionSchemaInPlace = (q) => {
        if (!q || typeof q !== 'object') return q;
        const type = String(q.type || '');
        if (!q.answerDisplay && q.answer != null) {
            q.answerDisplay = Array.isArray(q.answer) ? q.answer.join(',') : String(q.answer);
        }
        if (type === 'judge') {
            const b = toBool(q.answer);
            if (b != null) q.answer = b;
            return q;
        }
        if (type === 'single') {
            if (Array.isArray(q.answer) && q.answer.length) {
                q.answer = String(q.answer[0] ?? '').trim();
                return q;
            }
            q.answer = String(q.answer ?? '').trim();
            return q;
        }
        if (type === 'multi') {
            if (Array.isArray(q.answer)) {
                q.answer = q.answer.map(x => String(x ?? '').trim()).filter(Boolean).join(',');
                return q;
            }
            q.answer = String(q.answer ?? '').trim();
            return q;
        }
        if (type === 'blank') {
            if (Array.isArray(q.answer)) {
                q.answer = q.answer.map(x => String(x ?? '').trim()).filter(Boolean).join('|');
                return q;
            }
            q.answer = String(q.answer ?? '').trim();
            return q;
        }
        return q;
    };

    const getQuestionAnswerDisplay = (q) => {
        if (!q) return '--';
        if (q.answerDisplay != null && String(q.answerDisplay).trim() !== '') return String(q.answerDisplay);
        if (q.answer == null) return '--';
        if (typeof q.answer === 'boolean') return q.answer ? '正确' : '错误';
        if (Array.isArray(q.answer)) return q.answer.join(',');
        return String(q.answer);
    };

    const scoreObjectiveQuestion = (q, responseValue) => {
        if (!q) return 0;
        const type = String(q.type || '');
        const max = Number(q.score || 0);
        if (max <= 0) return 0;

        const expected = q.answer;
        if (expected == null || String(expected).trim() === '') return 0;
        const got = responseValue;
        if (got == null || String(got).trim() === '') return 0;

        if (type === 'judge') {
            const exp = typeof expected === 'boolean' ? expected : toBool(expected);
            const g = toBool(got);
            if (exp == null || g == null) return 0;
            return exp === g ? max : 0;
        }

        if (type === 'blank') {
            const expList = parseBlankAnswers(expected);
            const g = normText(got);
            if (!expList.length || !g) return 0;
            const ok = expList.some(e => normText(e) === g);
            return ok ? max : 0;
        }

        if (type === 'multi') {
            const expectedSet = parseChoiceSet(expected);
            const gotSet = parseChoiceSet(got);
            if (!expectedSet.size || !gotSet.size) return 0;
            const hasWrong = Array.from(gotSet).some(x => !expectedSet.has(x));
            if (hasWrong) return 0;
            const missed = Array.from(expectedSet).some(x => !gotSet.has(x));
            if (!missed) return max;

            const ms = q.multiScoring;
            const missMode = ms?.missMode === 'partial' ? 'partial' : 'strict';
            if (missMode !== 'partial') return 0;
            const pct = Number(ms?.missPercent);
            const p = Number.isFinite(pct) ? Math.max(0, Math.min(100, pct)) : 0;
            return round1(max * p / 100);
        }

        if (type === 'single') {
            const exp = normText(expected);
            const g = normText(got);
            if (!exp || !g) return 0;
            return exp === g ? max : 0;
        }

        return 0;
    };

    window.ScoringEngine = {
        round1,
        normalizeQuestionSchemaInPlace,
        getQuestionAnswerDisplay,
        scoreObjectiveQuestion
    };
})();
