(() => {
    const stripHtml = (html) => String(html || '').replace(/<[^>]*>?/gm, ' ').replace(/\s+/g, ' ').trim();
    const asArr = (v) => Array.isArray(v) ? v : (v == null ? [] : [v]);
    const splitByComma = (v) => String(v ?? '').split(/[，、,;；]/).map(s => s.trim()).filter(Boolean);
    const toBool = (v) => {
        const s = String(v ?? '').trim();
        if (s === 'true' || s === '1' || s === '正确') return true;
        if (s === 'false' || s === '0' || s === '错误') return false;
        return null;
    };

    const qbToPaper = (bankQ) => {
        if (!bankQ) return null;
        const type = String(bankQ.type || '');
        const out = {
            type,
            difficulty: String(bankQ.difficulty || 'medium'),
            stem: String(bankQ.fullContent || bankQ.content || ''),
            analysis: String(bankQ.analysis || ''),
            options: [],
            answer: null,
            blankAnswers: [],
            refAnswer: '',
            rubric: '',
            allowAttachmentUpload: bankQ.allowAttachmentUpload === true,
            multiScoring: null,
            materials: Array.isArray(bankQ.materials) ? bankQ.materials.map(m => ({ id: String(m?.id || ''), course: String(m?.course || ''), name: String(m?.name || ''), type: String(m?.type || '') })) : []
        };

        if (type === 'single' || type === 'multi') {
            const opts = Array.isArray(bankQ.options) ? bankQ.options : [];
            out.options = opts.map(o => ({ label: String(o?.label || ''), text: String(o?.text || '') })).filter(o => o.label);
            const ans = bankQ.answer;
            if (type === 'single') {
                if (Array.isArray(ans)) out.answer = String(ans[0] || 'A');
                else out.answer = String(ans || 'A');
            } else {
                if (Array.isArray(ans)) out.answer = ans.map(String).filter(Boolean);
                else out.answer = splitByComma(ans);
            }
            if (type === 'multi' && bankQ.multiScoring) {
                const mode = String(bankQ.multiScoring?.missMode || 'strict') === 'partial' ? 'partial' : 'strict';
                const pct = Number(bankQ.multiScoring?.missPercent || 0);
                out.multiScoring = { missMode: mode, missPercent: mode === 'partial' && Number.isFinite(pct) ? Math.max(0, Math.min(100, pct)) : 0 };
            }
        } else if (type === 'judge') {
            const b = typeof bankQ.answer === 'boolean' ? bankQ.answer : toBool(bankQ.answer);
            out.answer = b === true;
        } else if (type === 'blank') {
            const items = Array.isArray(bankQ.blankItems) ? bankQ.blankItems : [];
            const answers = asArr(items[0]?.answers).map(s => String(s ?? '').trim()).filter(Boolean);
            out.blankAnswers = answers.length ? answers : splitByComma(bankQ.answer);
        } else if (type === 'essay') {
            out.refAnswer = String(bankQ.essayRefAnswer || '');
            out.rubric = String(bankQ.rubric || '');
            out.allowAttachmentUpload = bankQ.allowAttachmentUpload === true;
        } else if (type === 'material') {
            out.stem = String(bankQ.fullContent || bankQ.content || '');
            out.subQuestions = (Array.isArray(bankQ.subQuestions) ? bankQ.subQuestions : []).map(sq => qbToPaper(sq)).filter(Boolean).map(sq => ({
                ...sq,
                type: String(sq.type || 'single')
            }));
        }

        return out;
    };

    const paperToQb = (paperQ, groupId, paperType) => {
        if (!paperQ) return null;
        const type = String(paperQ.type || '');
        const base = {
            id: Date.now(),
            title: String(paperQ.stem || '').trim().slice(0, 20) || '题目',
            content: stripHtml(paperQ.stem || ''),
            fullContent: String(paperQ.stem || ''),
            type,
            difficulty: String(paperQ.difficulty || 'medium'),
            group: Number.isFinite(Number(groupId)) ? Number(groupId) : null,
            source: 'MANUAL',
            creator: 'Admin',
            updatedAt: '',
            lock: false,
            refCount: 0,
            status: true,
            analysis: String(paperQ.analysis || ''),
            materials: Array.isArray(paperQ.materials) ? paperQ.materials.map(m => ({ id: String(m?.id || ''), course: String(m?.course || ''), name: String(m?.name || ''), type: String(m?.type || '') })) : []
        };

        if (paperType === 'evaluation') {
            const tid = String(paperQ.tagId || '').trim();
            const tname = String(paperQ.tagName || '').trim();
            base.tags = tid ? [{ id: tid, name: tname, status: 'active' }] : [];
        } else {
            base.tags = [];
        }

        if (type === 'single' || type === 'multi') {
            base.options = Array.isArray(paperQ.options) ? paperQ.options.map(o => ({ label: o.label, text: o.text })) : [];
            if (type === 'single') base.answer = [String(paperQ.answer || 'A')];
            else base.answer = Array.isArray(paperQ.answer) ? paperQ.answer.map(String) : splitByComma(paperQ.answer);
            if (type === 'multi' && paperQ.multiScoring) base.multiScoring = { ...paperQ.multiScoring };
        } else if (type === 'judge') {
            base.answer = paperQ.answer === true;
        } else if (type === 'blank') {
            const answers = Array.isArray(paperQ.blankAnswers) ? paperQ.blankAnswers.map(String).filter(Boolean) : [];
            base.blankItems = [{ answers }];
        } else if (type === 'essay') {
            base.essayRefAnswer = String(paperQ.refAnswer || '');
            base.rubric = String(paperQ.rubric || '');
            base.allowAttachmentUpload = paperQ.allowAttachmentUpload === true;
        } else if (type === 'material') {
            base.subQuestions = (Array.isArray(paperQ.subQuestions) ? paperQ.subQuestions : []).map(sq => paperToQb(sq, groupId, paperType)).filter(Boolean);
        }

        return base;
    };

    const paperQuestionToMarkingQuestions = (paperQ, ctx) => {
        if (!paperQ) return [];
        const type = String(paperQ.type || '');
        const mkOpt = (o) => ({ k: String(o?.label || o?.k || ''), t: String(o?.text || o?.t || '') });
        const pickTag = (q, parentQ) => {
            const t0 = Array.isArray(q?.tags) ? q.tags[0] : null;
            const p0 = Array.isArray(parentQ?.tags) ? parentQ.tags[0] : null;
            const tagId = String(q?.tagId || t0?.id || parentQ?.tagId || p0?.id || '');
            const tagName = String(q?.tagName || t0?.name || parentQ?.tagName || p0?.name || '');
            const abilityId = tagId;
            return { tagId, tagName, abilityId };
        };
        const mkBase = (q) => {
            const tag = pickTag(q);
            return ({
            id: String(q?.id || `q-${Date.now()}-${Math.floor(Math.random() * 1000)}`),
            type: String(q?.type || ''),
            score: Number(q?.score || 0),
            difficulty: String(q?.difficulty || 'medium'),
            source: '试卷',
            stem: String(q?.stem || ''),
            options: Array.isArray(q?.options) ? q.options.map(mkOpt).filter(x => x.k) : [],
            answer: q?.answer,
            explain: String(q?.analysis || ''),
            rubric: String(q?.rubric || ''),
            allowAttachmentUpload: q?.allowAttachmentUpload === true,
            tagId: tag.tagId,
            tagName: tag.tagName,
            abilityId: tag.abilityId
            });
        };

        if (type === 'material') {
            const materialText = String(paperQ.stem || '').trim();
            const subs = Array.isArray(paperQ.subQuestions) ? paperQ.subQuestions : [];
            return subs.flatMap((sq, idx) => {
                const q = mkBase(sq);
                q.id = String(sq?.id || `${paperQ.id || 'material'}-sq-${idx + 1}`);
                q.materialText = materialText;
                const tag = pickTag(sq, paperQ);
                q.tagId = tag.tagId;
                q.tagName = tag.tagName;
                q.abilityId = tag.abilityId;
                if (q.type === 'essay') {
                    q.answer = String(sq?.refAnswer || '');
                    q.rubric = String(sq?.rubric || '');
                    q.allowAttachmentUpload = sq?.allowAttachmentUpload === true;
                }
                if (q.type === 'blank') {
                    const list = Array.isArray(sq?.blankAnswers) ? sq.blankAnswers : [];
                    q.answer = list.join('|');
                }
                if (q.type === 'judge') q.answer = sq?.answer === true;
                return q;
            });
        }

        const out = mkBase(paperQ);
        if (type === 'essay') {
            out.answer = String(paperQ.refAnswer || '');
            out.rubric = String(paperQ.rubric || '');
            out.allowAttachmentUpload = paperQ.allowAttachmentUpload === true;
        }
        if (type === 'blank') {
            const list = Array.isArray(paperQ.blankAnswers) ? paperQ.blankAnswers : [];
            out.answer = list.join('|');
        }
        if (type === 'judge') out.answer = paperQ.answer === true;
        return [out];
    };

    const paperToMarkingPaper = (paper) => {
        const p = paper || {};
        const questions = Array.isArray(p.questions) ? p.questions.flatMap(q => paperQuestionToMarkingQuestions(q, { paper: p })) : [];
        questions.forEach(q => {
            try {
                window.ScoringEngine?.normalizeQuestionSchemaInPlace?.(q);
            } catch {
            }
        });
        return {
            id: String(p.id || ''),
            name: String(p.name || ''),
            type: p.type === 'evaluation' ? 'evaluation' : 'normal',
            questions
        };
    };

    window.QuestionSchemaAdapter = {
        qbToPaper,
        paperToQb,
        paperToMarkingPaper
    };
})();
