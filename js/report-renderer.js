(() => {
    const esc = (v) => String(v ?? '')
        .replaceAll('&', '&amp;')
        .replaceAll('<', '&lt;')
        .replaceAll('>', '&gt;')
        .replaceAll('"', '&quot;')
        .replaceAll("'", '&#39;');

    const pick = (obj, key, fallback = '') => {
        const v = obj && Object.prototype.hasOwnProperty.call(obj, key) ? obj[key] : fallback;
        return v == null ? fallback : v;
    };

    const labelType = (t) => {
        if (t === 'personality') return '性格测评';
        if (t === 'job') return '岗位技能测评';
        if (t === 'normal') return '常规测评';
        return '测评';
    };

    const labelDim = (d) => (String(d) === 'group' ? '群体' : '个人');

    const hashNum = (s) => {
        const str = String(s || '');
        let h = 0;
        for (let i = 0; i < str.length; i += 1) h = (h * 31 + str.charCodeAt(i)) >>> 0;
        return h || 1;
    };

    const makeRng = (seed) => {
        let x = (Number(seed) || 1) >>> 0;
        return () => {
            x = (x * 1664525 + 1013904223) >>> 0;
            return x / 4294967296;
        };
    };

    const clamp = (n, a, b) => Math.max(a, Math.min(b, n));

    const pickOne = (rng, arr) => arr[Math.floor(rng() * arr.length)] ?? arr[0];

    const fmtPct = (v) => `${Math.round(clamp(Number(v) || 0, 0, 100))}%`;

    const fmtYmd = (d) => {
        const yyyy = d.getFullYear();
        const mm = String(d.getMonth() + 1).padStart(2, '0');
        const dd = String(d.getDate()).padStart(2, '0');
        return `${yyyy}-${mm}-${dd}`;
    };

    const parseYmd = (s) => {
        const m = String(s || '').match(/(\d{4})[\/-](\d{1,2})[\/-](\d{1,2})/);
        if (!m) return new Date(2026, 2, 1);
        return new Date(Number(m[1]), Number(m[2]) - 1, Number(m[3]));
    };

    const fmtMd = (s) => {
        const m = String(s || '').match(/(\d{4})[\/-](\d{1,2})[\/-](\d{1,2})/);
        if (!m) return String(s || '');
        return `${String(m[2]).padStart(2, '0')}-${String(m[3]).padStart(2, '0')}`;
    };

    const rngOf = (ctx, c, salt) => makeRng(hashNum(`${String(ctx?.seedBase || '')}|${String(c?.defId || '')}|${String(c?.id || '')}|${String(salt || '')}`));

    const normalizeEvalSeries = (report) => {
        const raw = Array.isArray(report?.evalSeries) ? report.evalSeries : [];
        const list = raw
            .map(x => {
                const time = String(x?.time || '').trim();
                const jobFitByDimRaw = Array.isArray(x?.jobFitByDim) ? x.jobFitByDim : (Array.isArray(x?.jobFitDims) ? x.jobFitDims : []);
                const jobFitByDim = jobFitByDimRaw
                    .map(d => ({ dim: String(d?.dim || '').trim(), pct: Number(d?.pct) }))
                    .filter(d => d.dim && Number.isFinite(d.pct));
                return {
                    evalId: String(x?.evalId || x?.id || '').trim(),
                    time,
                    name: String(x?.name || '').trim(),
                    scope: String(x?.scope || '').trim(),
                    participants: Number(x?.participants || x?.studentCount || 0) || 0,
                    avgScore: Number(x?.avgScore),
                    maxScore: Number(x?.maxScore),
                    minScore: Number(x?.minScore),
                    passRate: Number(x?.passRate),
                    excellentRate: Number(x?.excellentRate),
                    personalScore: x?.personalScore == null ? null : Number(x.personalScore),
                    personalRank: x?.personalRank == null ? null : Number(x.personalRank),
                    personalTotal: x?.personalTotal == null ? null : Number(x.personalTotal),
                    jobFitOverall: x?.jobFitOverall == null ? null : Number(x.jobFitOverall),
                    jobFitByDim
                };
            })
            .filter(x => x.time);
        list.sort((a, b) => parseYmd(a.time).getTime() - parseYmd(b.time).getTime());
        return list;
    };

    const renderLineSvg = ({ labels, values, color, yMin, yMax, height = 160, width = 640 }) => {
        const w = width;
        const h = height;
        const ml = 42;
        const mr = 10;
        const mt = 12;
        const mb = 26;
        const plotW = Math.max(10, w - ml - mr);
        const plotH = Math.max(10, h - mt - mb);
        const n = Math.max(1, labels.length);
        const minY = Number.isFinite(yMin) ? yMin : Math.min(...values.filter(v => Number.isFinite(v)));
        const maxY = Number.isFinite(yMax) ? yMax : Math.max(...values.filter(v => Number.isFinite(v)));
        const span = Math.max(1, maxY - minY);
        const xOf = (i) => ml + (n === 1 ? plotW / 2 : (plotW * i) / (n - 1));
        const yOf = (v) => mt + (1 - (Number(v) - minY) / span) * plotH;
        const pts = values.map((v, i) => `${xOf(i).toFixed(1)},${yOf(v).toFixed(1)}`).join(' ');
        const ticks = [0, 0.5, 1].map(r => {
            const y = mt + r * plotH;
            const val = Math.round((maxY - r * span) * 10) / 10;
            return { y, val };
        });
        return `
            <svg viewBox="0 0 ${w} ${h}" width="100%" height="100%" role="img" aria-label="趋势图">
                <g fill="none" stroke="rgba(0,0,0,.08)" stroke-width="1">
                    ${ticks.map(t => `<line x1="${ml}" y1="${t.y.toFixed(1)}" x2="${(w - mr).toFixed(1)}" y2="${t.y.toFixed(1)}"></line>`).join('')}
                    <line x1="${ml}" y1="${mt}" x2="${ml}" y2="${(h - mb).toFixed(1)}"></line>
                    <line x1="${ml}" y1="${(h - mb).toFixed(1)}" x2="${(w - mr).toFixed(1)}" y2="${(h - mb).toFixed(1)}"></line>
                </g>
                <g fill="rgba(17,17,17,.55)" font-size="11" font-weight="800">
                    ${ticks.map(t => `<text x="${ml - 8}" y="${(t.y + 4).toFixed(1)}" text-anchor="end">${esc(String(t.val))}</text>`).join('')}
                    ${labels.map((lab, i) => `<text x="${xOf(i).toFixed(1)}" y="${(h - 8).toFixed(1)}" text-anchor="middle">${esc(lab)}</text>`).join('')}
                </g>
                <polyline points="${pts}" fill="none" stroke="${esc(color || '#6c5dd3')}" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"></polyline>
                ${values.map((v, i) => `<circle cx="${xOf(i).toFixed(1)}" cy="${yOf(v).toFixed(1)}" r="4.2" fill="${esc(color || '#6c5dd3')}" stroke="#fff" stroke-width="2"></circle>`).join('')}
            </svg>
        `;
    };

    const renderMultiLineSvg = ({ labels, series, yMin, yMax, height = 190, width = 640 }) => {
        const list = Array.isArray(series) ? series.filter(s => Array.isArray(s?.values)) : [];
        const w = width;
        const h = height;
        const ml = 42;
        const mr = 10;
        const mt = 12;
        const mb = 26;
        const plotW = Math.max(10, w - ml - mr);
        const plotH = Math.max(10, h - mt - mb);
        const n = Math.max(1, labels.length);
        const all = list.flatMap(s => s.values).filter(v => Number.isFinite(Number(v)));
        const minY0 = Number.isFinite(yMin) ? yMin : Math.min(...all);
        const maxY0 = Number.isFinite(yMax) ? yMax : Math.max(...all);
        const span = Math.max(1, maxY0 - minY0);
        const xOf = (i) => ml + (n === 1 ? plotW / 2 : (plotW * i) / (n - 1));
        const yOf = (v) => mt + (1 - (Number(v) - minY0) / span) * plotH;
        const ticks = [0, 0.5, 1].map(r => {
            const y = mt + r * plotH;
            const val = Math.round((maxY0 - r * span) * 10) / 10;
            return { y, val };
        });
        return `
            <svg viewBox="0 0 ${w} ${h}" width="100%" height="100%" role="img" aria-label="趋势图">
                <g fill="none" stroke="rgba(0,0,0,.08)" stroke-width="1">
                    ${ticks.map(t => `<line x1="${ml}" y1="${t.y.toFixed(1)}" x2="${(w - mr).toFixed(1)}" y2="${t.y.toFixed(1)}"></line>`).join('')}
                    <line x1="${ml}" y1="${mt}" x2="${ml}" y2="${(h - mb).toFixed(1)}"></line>
                    <line x1="${ml}" y1="${(h - mb).toFixed(1)}" x2="${(w - mr).toFixed(1)}" y2="${(h - mb).toFixed(1)}"></line>
                </g>
                <g fill="rgba(17,17,17,.55)" font-size="11" font-weight="800">
                    ${ticks.map(t => `<text x="${ml - 8}" y="${(t.y + 4).toFixed(1)}" text-anchor="end">${esc(String(t.val))}</text>`).join('')}
                    ${labels.map((lab, i) => `<text x="${xOf(i).toFixed(1)}" y="${(h - 8).toFixed(1)}" text-anchor="middle">${esc(lab)}</text>`).join('')}
                </g>
                ${list.map(s => {
                    const color = String(s?.color || '#6c5dd3');
                    const values = s.values.map(v => Number(v));
                    const pts = values.map((v, i) => `${xOf(i).toFixed(1)},${yOf(v).toFixed(1)}`).join(' ');
                    return `
                        <polyline points="${pts}" fill="none" stroke="${esc(color)}" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"></polyline>
                        ${values.map((v, i) => `<circle cx="${xOf(i).toFixed(1)}" cy="${yOf(v).toFixed(1)}" r="4.2" fill="${esc(color)}" stroke="#fff" stroke-width="2"></circle>`).join('')}
                    `;
                }).join('')}
            </svg>
        `;
    };

    const renderGroupedBarSvg = ({ labels, aName, aValues, aColor, bName, bValues, bColor, height = 170, width = 640 }) => {
        const w = width;
        const h = height;
        const ml = 42;
        const mr = 10;
        const mt = 16;
        const mb = 34;
        const plotW = Math.max(10, w - ml - mr);
        const plotH = Math.max(10, h - mt - mb);
        const n = Math.max(1, labels.length);
        const groupW = plotW / n;
        const barW = Math.min(22, Math.max(10, groupW * 0.22));
        const gap = Math.min(10, Math.max(6, groupW * 0.08));
        const x0 = (i) => ml + i * groupW + (groupW - (barW * 2 + gap)) / 2;
        const yOf = (v) => mt + (1 - clamp(Number(v) || 0, 0, 100) / 100) * plotH;
        const hOf = (v) => (clamp(Number(v) || 0, 0, 100) / 100) * plotH;
        return `
            <svg viewBox="0 0 ${w} ${h}" width="100%" height="100%" role="img" aria-label="对比图">
                <g fill="none" stroke="rgba(0,0,0,.08)" stroke-width="1">
                    <line x1="${ml}" y1="${mt}" x2="${ml}" y2="${(h - mb).toFixed(1)}"></line>
                    <line x1="${ml}" y1="${(h - mb).toFixed(1)}" x2="${(w - mr).toFixed(1)}" y2="${(h - mb).toFixed(1)}"></line>
                    ${[0, 50, 100].map(p => {
                        const y = yOf(p);
                        return `<line x1="${ml}" y1="${y.toFixed(1)}" x2="${(w - mr).toFixed(1)}" y2="${y.toFixed(1)}"></line>`;
                    }).join('')}
                </g>
                <g fill="rgba(17,17,17,.55)" font-size="11" font-weight="800">
                    ${[0, 50, 100].map(p => `<text x="${ml - 8}" y="${(yOf(p) + 4).toFixed(1)}" text-anchor="end">${p}%</text>`).join('')}
                    ${labels.map((lab, i) => `<text x="${(ml + i * groupW + groupW / 2).toFixed(1)}" y="${(h - 10).toFixed(1)}" text-anchor="middle">${esc(lab)}</text>`).join('')}
                </g>
                <g>
                    ${labels.map((_, i) => {
                        const ax = x0(i);
                        const bx = ax + barW + gap;
                        const av = Number(aValues[i] ?? 0);
                        const bv = Number(bValues[i] ?? 0);
                        const ay = yOf(av);
                        const by = yOf(bv);
                        return `
                            <rect x="${ax.toFixed(1)}" y="${ay.toFixed(1)}" width="${barW.toFixed(1)}" height="${hOf(av).toFixed(1)}" rx="8" fill="${esc(aColor || '#6c5dd3')}" opacity="0.92"></rect>
                            <rect x="${bx.toFixed(1)}" y="${by.toFixed(1)}" width="${barW.toFixed(1)}" height="${hOf(bv).toFixed(1)}" rx="8" fill="${esc(bColor || '#22c55e')}" opacity="0.92"></rect>
                        `;
                    }).join('')}
                </g>
                <g fill="rgba(17,17,17,.68)" font-size="12" font-weight="900">
                    <text x="${ml}" y="14">${esc(aName || '')}</text>
                    <text x="${(ml + 120).toFixed(1)}" y="14">${esc(bName || '')}</text>
                </g>
                <g>
                    <rect x="${ml}" y="6" width="10" height="10" rx="3" fill="${esc(aColor || '#6c5dd3')}"></rect>
                    <rect x="${(ml + 120).toFixed(1)}" y="6" width="10" height="10" rx="3" fill="${esc(bColor || '#22c55e')}"></rect>
                </g>
            </svg>
        `;
    };

    const renderTrendCard = (ctx) => {
        const series = Array.isArray(ctx?.evalSeries) ? ctx.evalSeries : [];
        if (series.length <= 1) return '';
        const labels = series.map(x => fmtMd(x.time));
        if (String(ctx.dimension) === 'group') {
            const avg = series.map(x => Number(x.avgScore || 0));
            const pass = series.map(x => Number(x.passRate || 0));
            const ex = series.map(x => Number(x.excellentRate || 0));
            const lo = Math.min(...avg);
            const hi = Math.max(...avg);
            const pad = Math.max(6, Math.round((hi - lo) * 0.18));
            return `
                <div class="rr-card">
                    <div class="rr-card-title">多次测评趋势（时间对比）</div>
                    <div class="rr-card-desc">以时间为横轴展示关键指标变化（最新：${esc(series[series.length - 1]?.time || '')}）</div>
                    <div class="rr-grid" style="grid-template-columns:repeat(2,minmax(0,1fr));gap:12px;">
                        <div style="border:1px solid rgba(0,0,0,.08);border-radius:14px;background:rgba(0,0,0,.02);padding:10px;">
                            <div style="font-weight:900;color:rgba(17,17,17,.78);margin-bottom:8px;">平均分趋势</div>
                            <div style="height:180px;">${renderLineSvg({ labels, values: avg, color: '#6c5dd3', yMin: lo - pad, yMax: hi + pad, height: 180 })}</div>
                        </div>
                        <div style="border:1px solid rgba(0,0,0,.08);border-radius:14px;background:rgba(0,0,0,.02);padding:10px;">
                            <div style="font-weight:900;color:rgba(17,17,17,.78);margin-bottom:8px;">及格率 / 优秀率对比</div>
                            <div style="height:190px;">${renderGroupedBarSvg({ labels, aName: '及格率', aValues: pass, aColor: '#6c5dd3', bName: '优秀率', bValues: ex, bColor: '#22c55e', height: 190 })}</div>
                        </div>
                    </div>
                </div>
            `;
        }
        const score = series.map(x => Number(x.personalScore ?? 0));
        const avg = series.map(x => Number(x.avgScore || 0));
        const lo = Math.min(...score, ...avg);
        const hi = Math.max(...score, ...avg);
        const pad = Math.max(6, Math.round((hi - lo) * 0.18));
        const isJob = String(ctx.type) === 'job';
        const fitOverall = isJob ? series.map(x => Number(x.jobFitOverall ?? NaN)) : [];
        const fitDimsPool = isJob ? (series[series.length - 1]?.jobFitByDim || []) : [];
        const fitDims = Array.isArray(fitDimsPool) ? fitDimsPool.slice(0, 4).map(x => String(x?.dim || '')).filter(Boolean) : [];
        const fitSeriesList = fitDims.map((d, i) => {
            const values = series.map(s => {
                const row = Array.isArray(s?.jobFitByDim) ? s.jobFitByDim.find(x => String(x?.dim || '') === d) : null;
                return Number(row?.pct ?? NaN);
            });
            const colors = ['#6c5dd3', '#22c55e', '#06b6d4', '#f59e0b'];
            return { name: d, color: colors[i % colors.length], values };
        });
        const hasFitOverall = fitOverall.some(v => Number.isFinite(v));
        return `
            <div class="rr-card">
                <div class="rr-card-title">多次测评趋势（时间对比）</div>
                <div class="rr-card-desc">以时间为横轴展示个人变化趋势（最新：${esc(series[series.length - 1]?.time || '')}）</div>
                <div class="rr-grid" style="grid-template-columns:repeat(2,minmax(0,1fr));gap:12px;">
                    <div style="border:1px solid rgba(0,0,0,.08);border-radius:14px;background:rgba(0,0,0,.02);padding:10px;">
                        <div style="display:flex;gap:14px;flex-wrap:wrap;align-items:center;justify-content:space-between;margin-bottom:8px;">
                            <div style="font-weight:900;color:rgba(17,17,17,.78);">个人分数趋势</div>
                            <div style="display:flex;gap:10px;flex-wrap:wrap;font-size:12px;font-weight:900;color:rgba(17,17,17,.62);">
                                <span style="display:inline-flex;gap:6px;align-items:center;"><span style="width:10px;height:10px;border-radius:3px;background:#6c5dd3;display:inline-block;"></span>个人分数</span>
                                <span style="display:inline-flex;gap:6px;align-items:center;"><span style="width:10px;height:10px;border-radius:3px;background:#22c55e;display:inline-block;"></span>群体均分</span>
                            </div>
                        </div>
                        <div style="height:190px;">${renderMultiLineSvg({
                            labels,
                            series: [
                                { name: '个人分数', color: '#6c5dd3', values: score },
                                { name: '群体均分', color: '#22c55e', values: avg }
                            ],
                            yMin: lo - pad,
                            yMax: hi + pad,
                            height: 190
                        })}</div>
                    </div>
                    ${isJob && hasFitOverall ? `
                        <div style="border:1px solid rgba(0,0,0,.08);border-radius:14px;background:rgba(0,0,0,.02);padding:10px;">
                            <div style="font-weight:900;color:rgba(17,17,17,.78);margin-bottom:8px;">岗位胜任度趋势</div>
                            <div style="height:190px;">${renderLineSvg({
                                labels,
                                values: fitOverall.map(v => Number.isFinite(v) ? v : 0),
                                color: '#6c5dd3',
                                yMin: 40,
                                yMax: 100,
                                height: 190
                            })}</div>
                        </div>
                    ` : `
                        <div style="border:1px solid rgba(0,0,0,.08);border-radius:14px;background:rgba(0,0,0,.02);padding:10px;">
                            <div style="font-weight:900;color:rgba(17,17,17,.78);margin-bottom:8px;">岗位胜任度趋势</div>
                            <div style="height:190px;display:flex;align-items:center;justify-content:center;color:rgba(17,17,17,.45);font-weight:800;">暂无胜任度趋势数据</div>
                        </div>
                    `}
                    ${isJob && fitSeriesList.length ? `
                        <div style="grid-column:1 / -1;border:1px solid rgba(0,0,0,.08);border-radius:14px;background:rgba(0,0,0,.02);padding:10px;">
                            <div style="font-weight:900;color:rgba(17,17,17,.78);margin-bottom:8px;">维度得分趋势（${esc(fitDims.join(' / '))}）</div>
                            <div style="height:210px;">${renderMultiLineSvg({
                                labels,
                                series: fitSeriesList.map(s => ({ name: s.name, color: s.color, values: s.values.map(v => Number.isFinite(v) ? v : 0) })),
                                yMin: 40,
                                yMax: 100,
                                height: 210
                            })}</div>
                        </div>
                    ` : ``}
                </div>
            </div>
        `;
    };

    const loadModelRowsMap = () => {
        try {
            const raw = sessionStorage.getItem('modelManagementModelRows');
            if (!raw) return {};
            const parsed = JSON.parse(raw);
            return parsed && typeof parsed === 'object' ? parsed : {};
        } catch {
            return {};
        }
    };

    const pickJobModelId = (report, rowsMap) => {
        const direct = String(report?.modelId || report?.model_id || '').trim();
        if (direct && Array.isArray(rowsMap?.[direct])) return direct;
        const keys = rowsMap && typeof rowsMap === 'object' ? Object.keys(rowsMap) : [];
        const usable = keys.filter(k => Array.isArray(rowsMap[k]) && rowsMap[k].length);
        if (!usable.length) return '';
        const byName = String(report?.modelLabel || report?.modelName || report?.model || '').trim();
        if (byName) {
            const hit = usable.find(k => String(k) === byName);
            if (hit) return hit;
        }
        return usable[0] || '';
    };

    const computeJobFit = (ctx, report) => {
        const rng = makeRng(hashNum(`${String(ctx?.seedBase || '')}|jobFit`));
        const rowsMap = loadModelRowsMap();
        const modelId = pickJobModelId(report, rowsMap);
        const rows = modelId && Array.isArray(rowsMap?.[modelId]) ? rowsMap[modelId] : [];
        const abilities = rows
            .filter(r => r && r.active !== false)
            .map(r => ({
                id: String(r.abilityId || `${String(r.dim || '').trim()}::${String(r.name || '').trim()}`),
                dim: String(r.dim || '').trim(),
                name: String(r.name || '').trim(),
                weight: Number(r.manual) || 0
            }))
            .filter(a => a.id && a.dim && a.name);
        if (!abilities.length) {
            const dims = ['规范', '效率', '质量', '协作', '安全'];
            const values = dims.map(() => clamp(Math.floor(52 + rng() * 40), 0, 100));
            const overall = Math.round((values.reduce((s, v) => s + v, 0) / values.length) * 10) / 10;
            const level = overall >= 85 ? '高度胜任' : overall >= 70 ? '胜任' : overall >= 60 ? '基本胜任' : '待提升';
            return { modelId: '', overallPct: overall, level, byDim: dims.map((d, i) => ({ dim: d, pct: values[i] })) };
        }
        const byDim = new Map();
        abilities.forEach(a => {
            if (!byDim.has(a.dim)) byDim.set(a.dim, []);
            byDim.get(a.dim).push(a);
        });
        const dims = Array.from(byDim.keys()).slice(0, 6);
        const dimScores = dims.map(dim => {
            const list = byDim.get(dim) || [];
            const sumW = list.reduce((s, a) => s + (Number(a.weight) || 0), 0);
            const wTotal = sumW > 0 ? sumW : list.length || 1;
            const pct = list.reduce((s, a) => {
                const w = sumW > 0 ? (Number(a.weight) || 0) : 1;
                const base = clamp(48 + rng() * 46, 0, 100);
                return s + (base * w);
            }, 0) / wTotal;
            return { dim, pct: Math.round(pct * 10) / 10 };
        });
        const overall = dimScores.reduce((s, x) => s + (Number(x.pct) || 0), 0) / (dimScores.length || 1);
        const overallPct = Math.round(overall * 10) / 10;
        const level = overallPct >= 85 ? '高度胜任' : overallPct >= 70 ? '胜任' : overallPct >= 60 ? '基本胜任' : '待提升';
        return { modelId, overallPct, level, byDim: dimScores };
    };

    const jobLevelOf = (overallPct) => {
        const v = Number(overallPct) || 0;
        if (v >= 85) return '高度胜任';
        if (v >= 70) return '胜任';
        if (v >= 60) return '基本胜任';
        return '待提升';
    };

    const getSystemJobDims = (report) => {
        const prefer = ['工具要求', '技术技能', '综合素质'];
        const rowsMap = loadModelRowsMap();
        const modelId = pickJobModelId(report, rowsMap);
        const rows = modelId && Array.isArray(rowsMap?.[modelId]) ? rowsMap[modelId] : [];
        const dims = rows
            .filter(r => r && r.active !== false)
            .map(r => String(r.dim || '').trim())
            .filter(Boolean);
        const set = new Set(dims);
        const picked = prefer.filter(d => set.has(d));
        return picked.length ? picked : prefer;
    };

    const sampleJobGroupStats = (ctx, report) => {
        const stats = report?.stats && typeof report.stats === 'object' ? report.stats : null;
        const dimRows = Array.isArray(stats?.fitByDim) ? stats.fitByDim : [];
        const dims = dimRows.length ? dimRows.map(x => String(x?.dim || '').trim()).filter(Boolean) : getSystemJobDims(report);
        const dimRates = dims.map(d => {
            const hit = dimRows.find(x => String(x?.dim || '').trim() === String(d)) || null;
            const pct = hit == null ? 0 : Number(hit?.avgFit ?? hit?.fit ?? hit?.pct) || 0;
            return { dim: d, pct: Math.round(clamp(pct, 0, 100) * 10) / 10 };
        });
        const overall = stats?.avgFitOverall != null ? Number(stats.avgFitOverall) : (dimRates.reduce((s, x) => s + Number(x.pct || 0), 0) / (dimRates.length || 1));
        const fitDegree = Math.round(clamp(overall, 0, 100));
        const fitRatio = fitDegree;
        const fitCount = Math.round((Number(ctx.studentCount || 0) || 0) * (fitRatio / 100));
        const majors = [{ major: String(ctx.groupName || '群体'), dimRates, fitDegree, fitRatio, fitCount }];
        const posts = [{ post: String(ctx.jobName || '岗位'), fitRatio, fitCount, fitDegree }];
        const skillTabs = dims.map((d) => ({
            dim: d,
            skills: [
                { rank: 1, name: `${d}相关能力`, cnt: fitCount, ratio: fitRatio, degree: fitDegree }
            ]
        }));
        return { dims, majors, posts, skillTabs };
    };

    const sampleCtx = (report) => {
        const t = String(report?.type || 'job');
        const dim = String(report?.dimension || 'personal');
        const isGroup = dim === 'group';
        const evalSeries = normalizeEvalSeries(report);
        const seedBase = `${t}|${dim}|${report?.id || ''}|${report?.name || ''}`;
        const seedNum = hashNum(seedBase);
        const rng = makeRng(seedNum);
        const base = new Date(2026, 2, 10);
        const dayOffset = seedNum % 19;
        const evalDate = evalSeries.length ? parseYmd(evalSeries[evalSeries.length - 1].time) : new Date(base.getTime() + dayOffset * 86400000);
        const genDate = new Date(base.getTime() + (dayOffset + 2) * 86400000);
        const stampEval = fmtYmd(evalDate);
        const stampGen = fmtYmd(genDate);
        const studentCount = isGroup ? Math.floor(36 + rng() * 18) : 1;
        const latest = evalSeries[evalSeries.length - 1] || null;
        const avgScore = latest?.avgScore != null && Number.isFinite(Number(latest.avgScore)) ? Number(latest.avgScore) : Math.floor(62 + rng() * 22);
        const maxScore = latest?.maxScore != null && Number.isFinite(Number(latest.maxScore)) ? Number(latest.maxScore) : clamp(avgScore + Math.floor(8 + rng() * 18), 0, 100);
        const minScore = latest?.minScore != null && Number.isFinite(Number(latest.minScore)) ? Number(latest.minScore) : clamp(avgScore - Math.floor(10 + rng() * 18), 0, 100);
        const passRate = latest?.passRate != null && Number.isFinite(Number(latest.passRate)) ? Number(latest.passRate) : clamp(62 + rng() * 28, 0, 100);
        const excellentRate = latest?.excellentRate != null && Number.isFinite(Number(latest.excellentRate)) ? Number(latest.excellentRate) : clamp(12 + rng() * 20, 0, 100);
        const baseCtx = {
            _report: report,
            seedBase,
            reportTitle: String(report?.name || `${labelType(t)}-${labelDim(dim)}-${stampGen.replaceAll('/', '')}`),
            type: t,
            dimension: dim === 'group' ? 'group' : 'personal',
            studentName: String(report?.studentName || (isGroup ? '—' : pickOne(rng, ['张三', '李四', '王五', '赵六']))),
            studentNo: String(report?.studentNo || (isGroup ? '—' : `2026${String(Math.floor(1 + rng() * 99)).padStart(4, '0')}`)),
            studentClass: String(report?.studentClass || pickOne(rng, ['高一（1）班', '高一（2）班', '计应2301', '计应2302'])),
            groupName: String(report?.groupName || latest?.scope || pickOne(rng, ['高一（1）班', '高一（2）班', '软件工程2303', '计应2301'])),
            studentCount: isGroup ? (latest?.participants || studentCount) : 1,
            avgScore,
            maxScore,
            minScore,
            passRate,
            excellentRate,
            jobName: String(report?.jobName || pickOne(rng, ['网络安全', 'Web前端开发', '数据分析', 'Photoshop'])),
            evalName: String(report?.evalName || latest?.name || (t === 'job' ? '岗位技能测评' : labelType(t))),
            evalTime: String(report?.evalTime || latest?.time || stampEval),
            generatedAt: String(report?.generatedAt || report?.createdAt || stampGen)
        };
        baseCtx.evalSeries = evalSeries;
        baseCtx.multiMode = String(report?.dataMode || '') === 'multi' && evalSeries.length > 1;
        // 报告生成页会把个人分数/排名写入 report 和 evalSeries，这里优先使用真实值，避免继续渲染随机占位。
        baseCtx.personalScore = report?.personalScore ?? latest?.personalScore ?? null;
        baseCtx.personalRank = report?.personalRank ?? latest?.personalRank ?? null;
        baseCtx.personalTotal = report?.personalTotal ?? latest?.personalTotal ?? null;
        baseCtx.stats = report?.stats || null;
        if (String(baseCtx.type) === 'job' && String(baseCtx.dimension) === 'personal') {
            const backendFit = report?.jobFit && typeof report.jobFit === 'object' ? report.jobFit : null;
            if (backendFit && (backendFit.fitOverall != null || backendFit.overallPct != null)) {
                const overallPct = backendFit.overallPct != null ? Number(backendFit.overallPct) : Number(backendFit.fitOverall);
                const byDimRaw = Array.isArray(backendFit.byDim) ? backendFit.byDim : [];
                const byDim = byDimRaw.map(d => ({ dim: String(d?.dim || ''), pct: d?.pct != null ? Number(d.pct) : Number(d?.fit ?? 0) }))
                    .filter(d => d.dim && Number.isFinite(d.pct));
                baseCtx.jobFit = { modelId: String(backendFit.modelId || report?.modelId || ''), overallPct, level: jobLevelOf(overallPct), byDim };
                return baseCtx;
            }
            const latestSeries = evalSeries[evalSeries.length - 1] || null;
            const hasSeriesFit = latestSeries && Number.isFinite(Number(latestSeries.jobFitOverall)) && Array.isArray(latestSeries.jobFitByDim) && latestSeries.jobFitByDim.length >= 3;
            if (hasSeriesFit) {
                const overallPct = Math.round(Number(latestSeries.jobFitOverall) * 10) / 10;
                baseCtx.jobFit = { modelId: String(report?.modelId || ''), overallPct, level: jobLevelOf(overallPct), byDim: latestSeries.jobFitByDim };
            } else {
                baseCtx.jobFit = computeJobFit(baseCtx, report);
            }
        }
        return baseCtx;
    };

    const renderHeader = (ctx, c) => {
        const metaLeft = String(ctx.dimension) === 'group'
            ? `
                <div class="rr-h-kv"><span class="k">群体</span><span class="v">${esc(ctx.groupName)}</span></div>
                <div class="rr-h-kv"><span class="k">人数</span><span class="v">${esc(String(ctx.studentCount || '--'))}</span></div>
                <div class="rr-h-kv"><span class="k">岗位</span><span class="v">${esc(ctx.jobName)}</span></div>
            `
            : `
                <div class="rr-h-kv"><span class="k">姓名</span><span class="v">${esc(ctx.studentName)}</span></div>
                <div class="rr-h-kv"><span class="k">学号</span><span class="v">${esc(ctx.studentNo)}</span></div>
                <div class="rr-h-kv"><span class="k">班级</span><span class="v">${esc(ctx.studentClass)}</span></div>
                <div class="rr-h-kv"><span class="k">岗位</span><span class="v">${esc(ctx.jobName)}</span></div>
            `;
        return `
            <div class="rr-card rr-card--header">
                <div class="rr-h-title">${esc(ctx.reportTitle)}</div>
                <div class="rr-h-meta">
                    ${metaLeft}
                    <div class="rr-h-kv"><span class="k">测评</span><span class="v">${esc(ctx.evalName)}</span></div>
                    <div class="rr-h-kv"><span class="k">测评时间</span><span class="v">${esc(ctx.evalTime)}</span></div>
                    <div class="rr-h-kv"><span class="k">生成时间</span><span class="v">${esc(ctx.generatedAt)}</span></div>
                </div>
            </div>
        `;
    };

    const getJobFitDimPct = (ctx, dim) => {
        const list = Array.isArray(ctx?.jobFit?.byDim) ? ctx.jobFit.byDim : [];
        const hit = list.find(x => String(x?.dim || '') === String(dim || '')) || null;
        const v = hit?.pct != null ? Number(hit.pct) : (hit?.fit != null ? Number(hit.fit) : 0);
        return clamp(v || 0, 0, 100);
    };

    const renderJobFitGauge = (ctx, c) => {
        const fit = ctx?.jobFit || null;
        const pct = clamp((fit?.overallPct != null ? Number(fit.overallPct) : (fit?.fitOverall != null ? Number(fit.fitOverall) : 0)) || 0, 0, 100);
        const rounded = Math.round(pct * 100) / 100;
        const r = 86;
        const cxy = 100;
        const circ = 2 * Math.PI * r;
        const dash = (pct / 100) * circ;
        const offset = circ - dash;
        const stars = pct >= 85 ? 5 : pct >= 75 ? 4 : pct >= 65 ? 3 : pct >= 55 ? 2 : 1;
        const fitDims = Array.isArray(fit?.byDim) ? fit.byDim.map(x => String(x?.dim || '')).filter(Boolean) : [];
        const sysDims = getSystemJobDims(ctx?._report).slice(0, 3);
        const dims = sysDims.some(d => fitDims.includes(d)) ? sysDims : fitDims.slice(0, 3);
        const dimCards = dims.map(d => `
            <div class="rr-fit-dim">
                <div class="rr-fit-dim-k">${esc(d)}</div>
                <div class="rr-fit-dim-v">${Math.round(getJobFitDimPct(ctx, d))}<span>%</span></div>
            </div>
        `).join('');
        return `
            <div class="rr-card rr-fit">
                <div class="rr-card-title">${esc(c.title || '岗位胜任度')}</div>
                <div class="rr-card-desc">${esc(c.desc || '基于岗位模型能力点与作答表现计算')}</div>
                <div class="rr-fit-main">
                    <div class="rr-fit-gauge">
                        <svg viewBox="0 0 200 200" width="200" height="200" aria-label="岗位胜任度仪表盘">
                            <defs>
                                <linearGradient id="rr-fit-grad" x1="0" y1="0" x2="1" y2="1">
                                    <stop offset="0%" stop-color="rgba(108,93,211,1)"></stop>
                                    <stop offset="100%" stop-color="rgba(235,87,255,1)"></stop>
                                </linearGradient>
                                <filter id="rr-fit-shadow" x="-20%" y="-20%" width="140%" height="140%">
                                    <feDropShadow dx="0" dy="10" stdDeviation="10" flood-color="rgba(17,17,17,.18)"></feDropShadow>
                                </filter>
                            </defs>
                            <circle cx="${cxy}" cy="${cxy}" r="${r}" fill="none" stroke="rgba(0,0,0,.06)" stroke-width="16"></circle>
                            <circle cx="${cxy}" cy="${cxy}" r="${r}" fill="none" stroke="url(#rr-fit-grad)" stroke-linecap="round" stroke-width="16"
                                stroke-dasharray="${dash.toFixed(1)} ${circ.toFixed(1)}" stroke-dashoffset="${offset.toFixed(1)}" filter="url(#rr-fit-shadow)"></circle>
                            <circle cx="${cxy}" cy="${cxy}" r="56" fill="#fff"></circle>
                            <text x="${cxy}" y="92" text-anchor="middle" font-size="14" font-weight="900" fill="rgba(17,17,17,.55)">岗位胜任度</text>
                            <text x="${cxy}" y="132" text-anchor="middle" font-size="34" font-weight="1000" fill="rgba(108,93,211,.95)">${rounded}<tspan font-size="18">%</tspan></text>
                        </svg>
                        <div class="rr-fit-stars">
                            <span class="k">可信度</span>
                            <span class="s">${'★★★★★'.slice(0, stars)}${'★★★★★'.slice(stars).replaceAll('★', '☆')}</span>
                        </div>
                    </div>
                    <div class="rr-fit-side">
                        <div class="rr-fit-level">
                            <div class="k">评级</div>
                            <div class="v">${esc(String(fit?.level || '—'))}</div>
                        </div>
                        <div class="rr-fit-tip">
                            说明：胜任度由岗位模型维度得分聚合得到，维度来自系统岗位模型（工具要求/技术技能/综合素质）。
                        </div>
                    </div>
                </div>
                <div class="rr-fit-dims">${dimCards}</div>
            </div>
        `;
    };

    const renderJobFitRank = (ctx, c) => {
        const pct = clamp((ctx?.jobFit?.overallPct != null ? Number(ctx.jobFit.overallPct) : 0) || 0, 0, 100);
        const rank = ctx?.personalRank != null ? Math.max(1, Math.round(Number(ctx.personalRank))) : null;
        const total = ctx?.personalTotal != null ? Math.max(1, Math.round(Number(ctx.personalTotal))) : null;
        const avgFit = ctx?.stats?.avgFitOverall != null ? Number(ctx.stats.avgFitOverall) : null;
        return `
            <div class="rr-card">
                <div class="rr-card-title">${esc(c.title || '岗位胜任排名')}</div>
                <div class="rr-card-desc">${esc(c.desc || '')}</div>
                ${renderKpiRow([
                    { k: '岗位胜任度', v: `${Math.round(pct)}%` },
                    { k: '群体平均胜任度', v: avgFit == null ? '--' : `${Math.round(avgFit)}%` },
                    { k: '群体排名', v: (rank && total) ? `${rank}/${total}` : '--' }
                ])}
                <div class="rr-paragraph">说明：排名按测评代表成绩（last/best）在群体内排序生成。</div>
            </div>
        `;
    };

    const renderJobMajorFitTable = (ctx, c) => {
        const s = sampleJobGroupStats(ctx, ctx?._report, c);
        const rows = s.majors
            .slice()
            .sort((a, b) => Number(b.fitDegree || 0) - Number(a.fitDegree || 0))
            .map((x, i) => ({ ...x, rank: i + 1 }));
        return `
            <div class="rr-card">
                <div class="rr-card-title">${esc(c.title || '专业岗位胜任情况')}</div>
                <div class="rr-card-desc">${esc(c.desc || '')}</div>
                <div class="rr-table">
                    <table>
                        <thead>
                            <tr>
                                <th style="width:70px;">排名</th>
                                <th>专业</th>
                                <th style="width:120px;">胜任比例</th>
                                <th style="width:120px;">胜任人数</th>
                                <th style="width:120px;">胜任度</th>
                            </tr>
                        </thead>
                        <tbody>
                            ${rows.map(r => `
                                <tr>
                                    <td style="font-weight:900;color:rgba(17,17,17,.78);">${r.rank}</td>
                                    <td>${esc(r.major)}</td>
                                    <td>${fmtPct(r.fitRatio)}</td>
                                    <td>${esc(String(r.fitCount))}</td>
                                    <td>${fmtPct(r.fitDegree)}</td>
                                </tr>
                            `).join('')}
                        </tbody>
                    </table>
                </div>
            </div>
        `;
    };

    const renderJobCollegePostFitTable = (ctx, c) => {
        const s = sampleJobGroupStats(ctx, ctx?._report, c);
        const rows = s.posts
            .slice()
            .sort((a, b) => Number(b.fitDegree || 0) - Number(a.fitDegree || 0))
            .map((x, i) => ({ ...x, rank: i + 1 }));
        return `
            <div class="rr-card">
                <div class="rr-card-title">${esc(c.title || '学院岗位胜任情况')}</div>
                <div class="rr-card-desc">${esc(c.desc || '')}</div>
                <div class="rr-table">
                    <table>
                        <thead>
                            <tr>
                                <th style="width:70px;">排名</th>
                                <th>岗位名称</th>
                                <th style="width:120px;">胜任比例</th>
                                <th style="width:120px;">胜任人数</th>
                                <th style="width:120px;">胜任度</th>
                            </tr>
                        </thead>
                        <tbody>
                            ${rows.map(r => `
                                <tr>
                                    <td style="font-weight:900;color:rgba(17,17,17,.78);">${r.rank}</td>
                                    <td>${esc(r.post)}</td>
                                    <td>${fmtPct(r.fitRatio)}</td>
                                    <td>${esc(String(r.fitCount))}</td>
                                    <td>${fmtPct(r.fitDegree)}</td>
                                </tr>
                            `).join('')}
                        </tbody>
                    </table>
                </div>
            </div>
        `;
    };

    const renderJobCoreSkillTabs = (ctx, c) => {
        const s = sampleJobGroupStats(ctx, ctx?._report, c);
        const gid = String(c?.id || `tab-${hashNum(ctx.seedBase)}`);
        const tabName = `rr-tab-${gid}`;
        const rootId = `rr-job-core-${gid}`;
        const inputs = s.skillTabs.map((t, i) => {
            const id = `${tabName}-${i}`;
            return `
                <span class="rr-tab-item">
                    <input type="radio" name="${esc(tabName)}" id="${esc(id)}" ${i === 0 ? 'checked' : ''} data-rr-tab="${i}">
                    <label for="${esc(id)}">${esc(t.dim)}</label>
                </span>
            `;
        }).join('');
        const panels = s.skillTabs.map((t, i) => `
            <div data-rr-panel="${i}" ${i === 0 ? 'data-rr-tab-active="1"' : ''}>
                <div class="rr-table">
                    <table>
                        <thead>
                            <tr>
                                <th style="width:70px;">排名</th>
                                <th>技能名称</th>
                                <th style="width:120px;">掌握人数</th>
                                <th style="width:120px;">掌握比例</th>
                                <th style="width:120px;">掌握度</th>
                            </tr>
                        </thead>
                        <tbody>
                            ${t.skills.map(r => `
                                <tr>
                                    <td style="font-weight:900;color:rgba(17,17,17,.78);">${r.rank}</td>
                                    <td>${esc(r.name)}</td>
                                    <td>${esc(String(r.cnt))}</td>
                                    <td>${fmtPct(r.ratio)}</td>
                                    <td>${fmtPct(r.degree)}</td>
                                </tr>
                            `).join('')}
                        </tbody>
                    </table>
                </div>
            </div>
        `).join('');
        const script = `
            <script>
                (function(){
                    const root = document.getElementById(${JSON.stringify(rootId)});
                    if(!root) return;
                    const inputs = root.querySelectorAll('input[data-rr-tab]');
                    const panels = root.querySelectorAll('[data-rr-panel]');
                    const sync = () => {
                        let idx = 0;
                        inputs.forEach(i => { if(i.checked) idx = Number(i.getAttribute('data-rr-tab')||0); });
                        panels.forEach(p => { p.removeAttribute('data-rr-tab-active'); if(Number(p.getAttribute('data-rr-panel')||0)===idx) p.setAttribute('data-rr-tab-active','1'); });
                    };
                    inputs.forEach(i => i.addEventListener('change', sync));
                    sync();
                })();
            </script>
        `;
        return `
            <div class="rr-card" id="${esc(rootId)}">
                <div class="rr-card-title">${esc(c.title || '学院岗位核心技能掌握情况')}</div>
                <div class="rr-card-desc">${esc(c.desc || '')}</div>
                <div class="rr-tabs">${inputs}</div>
                <div class="rr-tab-panels">${panels}</div>
                ${script}
            </div>
        `;
    };

    const renderJobMajorDimBar = (ctx, c) => {
        const s = sampleJobGroupStats(ctx, ctx?._report, c);
        const rows = s.majors
            .slice()
            .map(m => ({
                major: String(m.major || ''),
                fitRatio: clamp(Number(m.fitRatio) || 0, 0, 100),
                fitCount: Number(m.fitCount || 0) || 0
            }))
            .sort((a, b) => b.fitRatio - a.fitRatio);
        const bars = rows.map(r => `
            <div style="display:grid;grid-template-columns:160px 1fr 90px;gap:10px;align-items:center;">
                <div style="font-weight:900;color:rgba(17,17,17,.78);">${esc(r.major)}</div>
                <div style="height:12px;border-radius:999px;background:rgba(0,0,0,.08);border:1px solid rgba(0,0,0,.08);overflow:hidden;">
                    <div style="height:100%;width:${r.fitRatio}%;background:linear-gradient(90deg,#6c5dd3,#4d7cff);"></div>
                </div>
                <div style="text-align:right;font-weight:900;color:rgba(17,17,17,.72);">${fmtPct(r.fitRatio)}</div>
            </div>
        `).join('');
        return `
            <div class="rr-card">
                <div class="rr-card-title">${esc(c.title || '各专业岗位技能胜任情况')}</div>
                <div class="rr-card-desc">${esc(c.desc || '')}</div>
                <div style="display:grid;gap:10px;">${bars}</div>
                <div class="rr-mini">按专业在同一条形图中对比胜任比例。</div>
            </div>
        `;
    };

    const renderKpiRow = (items) => `
        <div class="rr-kpis">
            ${items.map(x => `
                <div class="rr-kpi">
                    <div class="rr-kpi-k">${esc(x.k)}</div>
                    <div class="rr-kpi-v">${esc(String(x.v))}</div>
                </div>
            `).join('')}
        </div>
    `;

    const renderList = (rows) => `
        <div class="rr-list">
            ${rows.map(x => `<div class="rr-li"><span class="rr-dot"></span><span class="rr-li-t">${esc(x)}</span></div>`).join('')}
        </div>
    `;

    const renderMiniPie = (segments, seedKey) => {
        const total = segments.reduce((s, x) => s + (Number(x.v) || 0), 0) || 1;
        let a = 0;
        const colors = ['#6c5dd3', '#22c55e', '#f59e0b', '#ef4444', '#06b6d4', '#8b5cf6'];
        const arcs = segments.map((x, i) => {
            const frac = (Number(x.v) || 0) / total;
            const start = a;
            a += frac;
            const large = frac > 0.5 ? 1 : 0;
            const r = 56;
            const cx = 72;
            const cy = 72;
            const ang0 = start * Math.PI * 2 - Math.PI / 2;
            const ang1 = a * Math.PI * 2 - Math.PI / 2;
            const x0 = cx + r * Math.cos(ang0);
            const y0 = cy + r * Math.sin(ang0);
            const x1 = cx + r * Math.cos(ang1);
            const y1 = cy + r * Math.sin(ang1);
            return `<path d="M ${cx} ${cy} L ${x0.toFixed(1)} ${y0.toFixed(1)} A ${r} ${r} 0 ${large} 1 ${x1.toFixed(1)} ${y1.toFixed(1)} Z" fill="${colors[i % colors.length]}"><title>${esc(x.k)}：${esc(String(x.v))}</title></path>`;
        }).join('');
        return `
            <div style="display:flex;gap:12px;align-items:center;flex-wrap:wrap;margin-top:10px;">
                <svg viewBox="0 0 144 144" width="144" height="144" aria-label="饼图示意">
                    <circle cx="72" cy="72" r="62" fill="rgba(0,0,0,.03)" stroke="rgba(0,0,0,.06)"/>
                    ${arcs}
                    <circle cx="72" cy="72" r="34" fill="#fff" stroke="rgba(0,0,0,.06)"/>
                    <text x="72" y="78" text-anchor="middle" font-size="13" font-weight="900" fill="rgba(17,17,17,.75)">${esc(String(total))}</text>
                </svg>
                <div style="display:grid;gap:6px;min-width:220px;">
                    ${segments.map((x, i) => `
                        <div style="display:flex;gap:8px;align-items:center;">
                            <span style="width:10px;height:10px;border-radius:3px;background:${colors[i % colors.length]};display:inline-block;"></span>
                            <span style="font-weight:900;color:rgba(17,17,17,.75);font-size:12px;min-width:84px;">${esc(x.k)}</span>
                            <span style="color:rgba(17,17,17,.55);font-weight:800;font-size:12px;">${esc(String(x.v))}（${fmtPct((Number(x.v) || 0) / total * 100)}）</span>
                        </div>
                    `).join('')}
                </div>
            </div>
        `;
    };

    const sampleHolland = (ctx) => {
        const rng = makeRng(hashNum(`${String(ctx?.seedBase || '')}|holland`));
        const base = [
            { k: 'R', name: '现实型', v: Math.floor(42 + rng() * 48) },
            { k: 'I', name: '研究型', v: Math.floor(42 + rng() * 48) },
            { k: 'A', name: '艺术型', v: Math.floor(42 + rng() * 48) },
            { k: 'S', name: '社会型', v: Math.floor(42 + rng() * 48) },
            { k: 'E', name: '企业型', v: Math.floor(42 + rng() * 48) },
            { k: 'C', name: '常规型', v: Math.floor(42 + rng() * 48) }
        ].map(x => ({ ...x, v: clamp(x.v, 0, 100) }));
        const sorted = base.slice().sort((a, b) => b.v - a.v);
        const top = sorted.slice(0, 3);
        const code = top.map(x => x.k).join('');
        return { base, top, code };
    };

    const renderHollandTag = (ctx, c) => {
        const h = sampleHolland(ctx);
        const tag = h.top.map(x => `${x.name}${x.v}`).join(' / ');
        return `
            <div class="rr-card">
                <div class="rr-card-title">${esc(c.title || '霍兰德性格类型标签')}</div>
                <div class="rr-card-desc">${esc(c.desc || '核心性格类型与总分')}</div>
                ${renderKpiRow([
                    { k: '类型代码', v: h.code },
                    { k: 'Top类型', v: tag },
                    { k: '测评维度', v: labelDim(ctx.dimension) }
                ])}
            </div>
        `;
    };

    const renderHollandRadar = (ctx, c) => {
        const h = sampleHolland(ctx);
        const labels = h.base.map(x => x.k);
        const vals = h.base.map(x => x.v);
        const max = 100;
        const r0 = 58;
        const cx = 120;
        const cy = 90;
        const pts = vals.map((v, i) => {
            const ang = (Math.PI * 2 * i) / vals.length - Math.PI / 2;
            const rr = (v / max) * r0;
            const x = cx + rr * Math.cos(ang);
            const y = cy + rr * Math.sin(ang);
            return `${x.toFixed(1)},${y.toFixed(1)}`;
        }).join(' ');
        const axis = labels.map((k, i) => {
            const ang = (Math.PI * 2 * i) / labels.length - Math.PI / 2;
            const x = cx + (r0 + 18) * Math.cos(ang);
            const y = cy + (r0 + 18) * Math.sin(ang);
            return `<text x="${x.toFixed(1)}" y="${y.toFixed(1)}" text-anchor="middle" font-size="11" font-weight="800" fill="rgba(17,17,17,.55)">${esc(k)}</text>`;
        }).join('');
        return `
            <div class="rr-card">
                <div class="rr-card-title">${esc(c.title || '性格六大维度雷达图')}</div>
                <div class="rr-card-desc">${esc(c.desc || '六类型得分分布')}</div>
                <div class="rr-chart rr-chart--radar">
                    <svg viewBox="0 0 240 180" width="100%" height="100%" aria-label="霍兰德雷达图示意">
                        <g fill="none" stroke="rgba(0,0,0,.08)">
                            <circle cx="${cx}" cy="${cy}" r="18"></circle>
                            <circle cx="${cx}" cy="${cy}" r="36"></circle>
                            <circle cx="${cx}" cy="${cy}" r="54"></circle>
                            ${labels.map((_, i) => {
                                const ang = (Math.PI * 2 * i) / labels.length - Math.PI / 2;
                                const x = cx + r0 * Math.cos(ang);
                                const y = cy + r0 * Math.sin(ang);
                                return `<line x1="${cx}" y1="${cy}" x2="${x.toFixed(1)}" y2="${y.toFixed(1)}"></line>`;
                            }).join('')}
                        </g>
                        <polygon points="${pts}" fill="rgba(108,93,211,.22)" stroke="rgba(108,93,211,.95)" stroke-width="2"></polygon>
                        ${axis}
                    </svg>
                </div>
                <div class="rr-bars">
                    ${h.base.map(x => barRow(`${x.k} ${x.name}`, x.v)).join('')}
                </div>
            </div>
        `;
    };

    const renderAdvantages = (ctx, c) => {
        const h = sampleHolland(ctx);
        const map = {
            R: ['动手能力强', '偏好实践与工具', '执行力强'],
            I: ['善于分析与拆解', '学习能力强', '逻辑严谨'],
            A: ['创意表达能力强', '审美敏感', '敢于尝试'],
            S: ['乐于协作与沟通', '同理心强', '愿意帮助他人'],
            E: ['目标导向', '推进与影响力', '敢于承担责任'],
            C: ['注重规范流程', '细致耐心', '风险意识较强']
        };
        const list = h.top.flatMap(x => map[x.k] || []).slice(0, 6);
        return `
            <div class="rr-card">
                <div class="rr-card-title">${esc(c.title || '个人优势特质')}</div>
                <div class="rr-card-desc">${esc(c.desc || '优势特质列表')}</div>
                ${renderList(list.length ? list : ['优势特质示例 1', '优势特质示例 2', '优势特质示例 3'])}
            </div>
        `;
    };

    const renderImproveTraits = (ctx, c) => `
        <div class="rr-card">
            <div class="rr-card-title">${esc(c.title || '待提升特质')}</div>
            <div class="rr-card-desc">${esc(c.desc || '提升建议')}</div>
            ${renderList([
        '遇到复杂任务时先拆解到可执行的最小步骤',
        '提升复盘习惯：每次练习记录“错因-改法-验证”',
        '加强时间管理：用“番茄钟+清单”控制节奏'
    ])}
        </div>
    `;

    const renderCareer = (ctx, c) => `
        <div class="rr-card">
            <div class="rr-card-title">${esc(c.title || '适配专业/职业推荐')}</div>
            <div class="rr-card-desc">${esc(c.desc || '推荐方向')}</div>
            ${renderList([
        '数据分析 / BI 报表',
        'Web 前端开发',
        '网络安全基础岗位',
        '运营分析 / 增长分析'
    ])}
        </div>
    `;

    const renderHollandText = (ctx, c) => {
        const h = sampleHolland(ctx);
        const top = h.top.map(x => x.name).join('、');
        return `
            <div class="rr-card">
                <div class="rr-card-title">${esc(c.title || '性格综合解读文字')}</div>
                <div class="rr-card-desc">${esc(c.desc || '综合解读')}</div>
                <div class="rr-paragraph">
                    你的性格类型偏向：${esc(top)}。这意味着你在学习与工作中更容易在“清晰目标 + 明确方法 + 可验证结果”的环境中发挥优势。<br>
                    建议：在保持优势的同时，通过阶段性任务训练补齐短板（例如时间管理与复盘能力），以提升稳定性与持续成长能力。
                </div>
            </div>
        `;
    };

    const renderHollandCount = (ctx, c) => {
        const rng = rngOf(ctx, c, 'hollandCount');
        const total = ctx.studentCount || Math.floor(40 + rng() * 18);
        const types = ['RIA', 'RIS', 'SEC', 'IAS', 'ECS', 'RCE'];
        const weights = types.map(() => 0.6 + rng() * 1.6);
        const sum = weights.reduce((s, v) => s + v, 0) || 1;
        const raw = weights.map(w => (w / sum) * total);
        const base = raw.map(x => Math.floor(x));
        let left = total - base.reduce((s, v) => s + v, 0);
        const rem = raw.map((v, i) => ({ i, r: v - base[i] })).sort((a, b) => b.r - a.r);
        for (let i = 0; i < left; i += 1) base[rem[i]?.i ?? 0] += 1;
        const rows = types.map((t, i) => ({ t, n: base[i] || 0 }));
        return `
            <div class="rr-card">
                <div class="rr-card-title">${esc(c.title || '霍兰德六类型人数统计')}</div>
                <div class="rr-card-desc">${esc(c.desc || '人数与占比')}</div>
                ${renderKpiRow([{ k: '统计范围', v: ctx.groupName }, { k: '总人数', v: total }, { k: 'Top类型', v: rows.slice().sort((a, b) => b.n - a.n)[0]?.t || '--' }])}
                <div class="rr-table">
                    <table>
                        <thead><tr><th>类型</th><th style="width:120px;">人数</th><th style="width:120px;">占比</th></tr></thead>
                        <tbody>
                            ${rows.map(r => `<tr><td style="font-weight:900;color:rgba(17,17,17,.78);">${esc(r.t)}</td><td>${r.n}</td><td>${fmtPct((r.n / total) * 100)}</td></tr>`).join('')}
                        </tbody>
                    </table>
                </div>
            </div>
        `;
    };

    const renderHollandBar = (ctx, c) => {
        const rng = rngOf(ctx, c, 'hollandBar');
        const total = ctx.studentCount || Math.floor(40 + rng() * 18);
        const cats = ['R', 'I', 'A', 'S', 'E', 'C'];
        const base = cats.map(() => Math.floor(4 + rng() * 16));
        const sum = base.reduce((s, v) => s + v, 0) || 1;
        const scaled = base.map(v => Math.round((v / sum) * total));
        const max = Math.max(1, ...scaled);
        return `
            <div class="rr-card">
                <div class="rr-card-title">${esc(c.title || '性格类型分布柱状图')}</div>
                <div class="rr-card-desc">${esc(c.desc || '人数对比')}</div>
                <div class="rr-bars">
                    ${cats.map((k, i) => barRow(k, (scaled[i] / max) * 100)).join('')}
                </div>
            </div>
        `;
    };

    const renderHollandPie = (ctx, c) => {
        const rng = rngOf(ctx, c, 'hollandPie');
        const total = ctx.studentCount || Math.floor(40 + rng() * 18);
        const seg = [
            { k: 'R', v: Math.floor(total * (0.12 + rng() * 0.12)) },
            { k: 'I', v: Math.floor(total * (0.12 + rng() * 0.12)) },
            { k: 'A', v: Math.floor(total * (0.10 + rng() * 0.10)) },
            { k: 'S', v: Math.floor(total * (0.14 + rng() * 0.10)) },
            { k: 'E', v: Math.floor(total * (0.14 + rng() * 0.10)) },
            { k: 'C', v: 0 }
        ];
        const rest = total - seg.slice(0, 5).reduce((s, x) => s + x.v, 0);
        seg[5].v = Math.max(0, rest);
        return `
            <div class="rr-card">
                <div class="rr-card-title">${esc(c.title || '性格类型分布饼图')}</div>
                <div class="rr-card-desc">${esc(c.desc || '占比')}</div>
                ${renderMiniPie(seg, ctx.reportTitle)}
            </div>
        `;
    };

    const renderMaskedList = (ctx, c) => {
        const rng = rngOf(ctx, c, 'maskedList');
        const total = Math.min(12, ctx.studentCount || 36);
        const types = ['RIA', 'RIS', 'SEC', 'IAS', 'ECS', 'RCE'];
        const rows = Array.from({ length: total }).map((_, i) => {
            const name = `同学${String(i + 1).padStart(2, '0')}`;
            const t = pickOne(rng, types);
            return { name, t };
        });
        return `
            <div class="rr-card">
                <div class="rr-card-title">${esc(c.title || '学生性格类型列表（脱敏）')}</div>
                <div class="rr-card-desc">${esc(c.desc || '姓名+类型')}</div>
                <div class="rr-table">
                    <table>
                        <thead><tr><th>姓名（脱敏）</th><th style="width:140px;">类型</th></tr></thead>
                        <tbody>
                            ${rows.map(r => `<tr><td>${esc(r.name)}</td><td style="font-weight:900;color:rgba(17,17,17,.78);">${esc(r.t)}</td></tr>`).join('')}
                        </tbody>
                    </table>
                </div>
            </div>
        `;
    };

    const renderClassSummary = (ctx, c) => `
        <div class="rr-card">
            <div class="rr-card-title">${esc(c.title || '班级整体性格特征总结')}</div>
            <div class="rr-card-desc">${esc(c.desc || '总结与建议')}</div>
            <div class="rr-paragraph">
                班级整体更偏向“务实执行 + 规范流程”的学习风格，适合以任务驱动的方式组织训练（清单化目标、可视化进度、阶段复盘）。<br>
                建议：分组安排角色（记录/汇报/执行），并对“沟通协作”与“复盘表达”进行专项训练。
            </div>
        </div>
    `;

    const renderAiComment = (ctx, c) => {
        const cached = String(ctx?.computedTexts?.aiComment || '').trim();
        if (cached) {
            return `
                <div class="rr-card">
                    <div class="rr-card-title">${esc(c.title || 'AI综合点评')}</div>
                    <div class="rr-card-desc">${esc(c.desc || '')}</div>
                    <div class="rr-paragraph" style="white-space:pre-wrap;">${esc(cached)}</div>
                </div>
            `;
        }
        const overall = Math.round(Number(ctx?.jobFit?.overallPct ?? ctx?.jobFit?.fitOverall ?? 0));
        const dims = Array.isArray(ctx?.jobFit?.byDim) ? ctx.jobFit.byDim.slice() : [];
        dims.sort((a, b) => Number(a.pct ?? a.fit ?? 0) - Number(b.pct ?? b.fit ?? 0));
        const weak = dims.slice(0, 2).map(x => String(x?.dim || '').trim()).filter(Boolean);
        const strong = dims.slice(-2).map(x => String(x?.dim || '').trim()).filter(Boolean);
        const a = strong.length
            ? `整体胜任度为 ${overall}%，优势维度主要集中在：${strong.join('、')}。`
            : `整体胜任度为 ${overall}%。`;
        const b = weak.length
            ? `建议：优先围绕 ${weak.join('、')} 做专项训练（错因分类→同类题训练→复盘固化），并用检查清单提升稳定性。`
            : '建议：继续保持稳定输出，按“结论→依据→验证”形成结构化作答习惯。';
        return `
            <div class="rr-card">
                <div class="rr-card-title">${esc(c.title || 'AI综合点评')}</div>
                <div class="rr-card-desc">${esc(c.desc || '')}</div>
                <div class="rr-paragraph">
                    综合评价：${esc(a)}<br>
                    建议：${esc(b)}
                </div>
            </div>
        `;
    };

    const renderRadar = (ctx, c) => {
        const useJob = String(ctx.type) === 'job' && String(ctx.dimension) === 'personal' && Array.isArray(ctx.jobFit?.byDim) && ctx.jobFit.byDim.length >= 3;
        const labels = useJob ? ctx.jobFit.byDim.map(x => String(x.dim || '')) : ['规范', '效率', '质量', '协作', '安全'];
        const values = useJob ? ctx.jobFit.byDim.map(x => Number(x.pct) || 0) : [86, 72, 78, 64, 82];
        const n = Math.max(3, Math.min(6, labels.length));
        const labs = labels.slice(0, n);
        const vals = values.slice(0, n);
        const max = 100;
        const r0 = 58;
        const cx = 120;
        const cy = 90;
        const pts = vals.map((v, i) => {
            const ang = (Math.PI * 2 * i) / n - Math.PI / 2;
            const rr = (clamp(Number(v) || 0, 0, 100) / max) * r0;
            const x = cx + rr * Math.cos(ang);
            const y = cy + rr * Math.sin(ang);
            return `${x.toFixed(1)},${y.toFixed(1)}`;
        }).join(' ');
        const labelEls = labs.map((t, i) => {
            const ang = (Math.PI * 2 * i) / n - Math.PI / 2;
            const x = cx + (r0 + 18) * Math.cos(ang);
            const y = cy + (r0 + 18) * Math.sin(ang);
            return `<text x="${x.toFixed(1)}" y="${y.toFixed(1)}" text-anchor="middle" font-size="11" font-weight="700" fill="rgba(17,17,17,.55)">${esc(t)}</text>`;
        }).join('');
        const axes = labs.map((_, i) => {
            const ang = (Math.PI * 2 * i) / n - Math.PI / 2;
            const x = cx + r0 * Math.cos(ang);
            const y = cy + r0 * Math.sin(ang);
            return `<line x1="${cx}" y1="${cy}" x2="${x.toFixed(1)}" y2="${y.toFixed(1)}"></line>`;
        }).join('');
        const rings = [0.3, 0.6, 0.9].map(k => {
            const rp = r0 * k;
            const p = labs.map((_, i) => {
                const ang = (Math.PI * 2 * i) / n - Math.PI / 2;
                const x = cx + rp * Math.cos(ang);
                const y = cy + rp * Math.sin(ang);
                return `${x.toFixed(1)},${y.toFixed(1)}`;
            }).join(' ');
            return `<polygon points="${p}" />`;
        }).join('');
        return `
            <div class="rr-card">
                <div class="rr-card-title">${esc(c.title || '岗位能力雷达图')}</div>
                <div class="rr-card-desc">${esc(c.desc || '')}</div>
                <div class="rr-chart rr-chart--radar">
                    <svg viewBox="0 0 240 180" width="100%" height="100%" aria-label="雷达图">
                        <g fill="none" stroke="rgba(0,0,0,.08)">
                            ${rings}
                            ${axes}
                        </g>
                        <polygon fill="rgba(108,93,211,.20)" stroke="rgba(108,93,211,.9)" stroke-width="2" points="${pts}"></polygon>
                        ${labelEls}
                    </svg>
                </div>
            </div>
        `;
    };

    const barRow = (name, score) => `
        <div class="rr-bar-row">
            <div class="rr-bar-name">${esc(name)}</div>
            <div class="rr-bar-track"><div class="rr-bar-fill" style="width:${Math.max(0, Math.min(100, score))}%"></div></div>
            <div class="rr-bar-val">${Math.round(score)}</div>
        </div>
    `;

    const renderScoreBars = (ctx, c) => {
        const useJob = String(ctx.type) === 'job' && String(ctx.dimension) === 'personal' && Array.isArray(ctx.jobFit?.byDim) && ctx.jobFit.byDim.length;
        const rows = useJob
            ? ctx.jobFit.byDim.map(x => ({ n: String(x.dim || ''), v: Number(x.pct) || 0 }))
            : [
                { n: '基础操作', v: 86 },
                { n: '规范与流程', v: 72 },
                { n: '质量与细节', v: 78 },
                { n: '效率与快捷键', v: 64 },
                { n: '安全意识', v: 82 }
            ];
        return `
            <div class="rr-card">
                <div class="rr-card-title">${esc(c.title || '各技能维度得分条')}</div>
                <div class="rr-card-desc">${esc(c.desc || '')}</div>
                <div class="rr-bars">
                    ${rows.slice(0, 8).map(r => barRow(r.n, r.v)).join('')}
                </div>
            </div>
        `;
    };

    const renderWrongList = (ctx, c) => {
        const rows = Array.isArray(ctx?._report?.wrongList) ? ctx._report.wrongList : [];
        return `
            <div class="rr-card">
                <div class="rr-card-title">${esc(c.title || '个人错题列表')}</div>
                <div class="rr-card-desc">${esc(c.desc || '')}</div>
                <div class="rr-table">
                    <table>
                        <thead>
                            <tr>
                                <th style="width:70px;">题号</th>
                                <th>题干摘要</th>
                                <th style="width:120px;">关联技能</th>
                                <th style="width:90px;">结果</th>
                            </tr>
                        </thead>
                        <tbody>
                            ${rows.length ? rows.map(r => `
                                <tr>
                                    <td>${r.qno}</td>
                                    <td>${esc(r.t)}</td>
                                    <td>${esc(r.s)}</td>
                                    <td><span class="rr-badge ${r.badge.cls}">${esc(r.badge.text)}</span></td>
                                </tr>
                            `).join('') : `
                                <tr><td colspan="4" style="padding:12px;color:rgba(17,17,17,.55);">暂无错题明细（需要接入“试卷题目+作答明细”才能生成）。</td></tr>
                            `}
                        </tbody>
                    </table>
                </div>
            </div>
        `;
    };

    const renderImprovePlan = (ctx, c) => {
        const cached = String(ctx?.computedTexts?.improvePlan || '').trim();
        if (cached) {
            const parts = cached.split(/\r?\n+/).map(s => s.trim()).filter(Boolean);
            return `
                <div class="rr-card">
                    <div class="rr-card-title">${esc(c.title || '个人提升建议')}</div>
                    <div class="rr-card-desc">${esc(c.desc || '')}</div>
                    <div class="rr-steps">
                        ${(parts.length ? parts : [cached]).map((t, i) => `<div class="rr-step"><span class="n">${i + 1}</span><span class="t">${esc(t)}</span></div>`).join('')}
                    </div>
                </div>
            `;
        }
        const dims = Array.isArray(ctx?.jobFit?.byDim) ? ctx.jobFit.byDim.slice() : [];
        dims.sort((a, b) => Number(a.pct ?? a.fit ?? 0) - Number(b.pct ?? b.fit ?? 0));
        const weak = dims.slice(0, 2).map(x => String(x?.dim || '').trim()).filter(Boolean);
        const steps = [
            weak.length ? `本周：围绕 ${weak.join('、')} 做专项练习，记录错因并输出检查清单。` : '本周：梳理错因分类，建立个人检查清单。',
            '下周：针对错因做同类变式训练，形成“题型→方法→验证”模板并复盘。',
            '第 3 周：进行 2 次模拟测评，目标是稳定性提升（错误率下降、得分波动降低）。'
        ];
        return `
            <div class="rr-card">
                <div class="rr-card-title">${esc(c.title || '个人提升建议')}</div>
                <div class="rr-card-desc">${esc(c.desc || '')}</div>
                <div class="rr-steps">
                    ${steps.map((t, i) => `<div class="rr-step"><span class="n">${i + 1}</span><span class="t">${esc(t)}</span></div>`).join('')}
                </div>
            </div>
        `;
    };

    const renderPrivacy = (ctx, c) => `
        <div class="rr-privacy">
            ${esc(c.desc || '本报告包含学生个人隐私信息，请勿随意传播。')}
        </div>
    `;

    const renderWeakPoint = (ctx, c) => `
        <div class="rr-card">
            <div class="rr-card-title">${esc(c.title || '薄弱知识点/技能点说明')}</div>
            <div class="rr-card-desc">${esc(c.desc || '薄弱分析')}</div>
            ${renderList([
        '异常处理与容错：遇到边界条件时容易遗漏验证步骤',
        '监控与告警：指标口径不一致导致定位效率下降',
        '多选评分规则：容易忽略“漏选部分得分/错选归零”的差异'
    ])}
        </div>
    `;

    const renderResource = (ctx, c) => `
        <div class="rr-card">
            <div class="rr-card-title">${esc(c.title || '学习/练习资源推荐')}</div>
            <div class="rr-card-desc">${esc(c.desc || '推荐资源')}</div>
            <div class="rr-table">
                <table>
                    <thead><tr><th>资源</th><th style="width:120px;">类型</th><th style="width:90px;">难度</th></tr></thead>
                    <tbody>
                        <tr><td>专项题：输入校验与边界处理（20题）</td><td>练习</td><td>基础</td></tr>
                        <tr><td>视频：监控告警体系搭建与口径统一</td><td>课程</td><td>中等</td></tr>
                        <tr><td>手册：多选/填空评分规则设计指南</td><td>文档</td><td>中等</td></tr>
                    </tbody>
                </table>
            </div>
        </div>
    `;

    const renderScoreSummary = (ctx, c) => {
        const series = Array.isArray(ctx?.evalSeries) ? ctx.evalSeries : [];
        const trend = series.length > 1
            ? (() => {
                const labels = series.map(x => fmtMd(x.time));
                const avg = series.map(x => Number(x.avgScore || 0));
                const hi = Math.max(...avg);
                const lo = Math.min(...avg);
                const pad = Math.max(6, Math.round((hi - lo) * 0.18));
                return `
                    <div style="margin-top:10px;border:1px solid rgba(0,0,0,.08);border-radius:14px;background:rgba(0,0,0,.02);padding:10px;">
                        <div style="font-weight:900;color:rgba(17,17,17,.76);margin-bottom:8px;">平均分趋势</div>
                        <div style="height:180px;">${renderLineSvg({ labels, values: avg, color: '#6c5dd3', yMin: lo - pad, yMax: hi + pad, height: 180 })}</div>
                    </div>
                `;
            })()
            : '';
        return `
            <div class="rr-card">
                <div class="rr-card-title">${esc(c.title || '班级平均分/最高分/最低分')}</div>
                <div class="rr-card-desc">${esc(c.desc || '整体成绩')}</div>
                ${renderKpiRow([
                    { k: '群体', v: ctx.groupName },
                    { k: '平均分', v: ctx.avgScore },
                    { k: '最高分', v: ctx.maxScore },
                    { k: '最低分', v: ctx.minScore }
                ])}
                ${trend}
            </div>
        `;
    };

    const renderPassRate = (ctx, c) => {
        const series = Array.isArray(ctx?.evalSeries) ? ctx.evalSeries : [];
        const trend = series.length > 1
            ? (() => {
                const labels = series.map(x => fmtMd(x.time));
                const pass = series.map(x => Number(x.passRate || 0));
                const ex = series.map(x => Number(x.excellentRate || 0));
                return `
                    <div style="margin-top:10px;border:1px solid rgba(0,0,0,.08);border-radius:14px;background:rgba(0,0,0,.02);padding:10px;">
                        <div style="font-weight:900;color:rgba(17,17,17,.76);margin-bottom:8px;">及格率 / 优秀率时间对比</div>
                        <div style="height:190px;">${renderGroupedBarSvg({ labels, aName: '及格率', aValues: pass, aColor: '#6c5dd3', bName: '优秀率', bValues: ex, bColor: '#22c55e', height: 190 })}</div>
                    </div>
                `;
            })()
            : '';
        return `
            <div class="rr-card">
                <div class="rr-card-title">${esc(c.title || '班级平均分/及格率/优秀率')}</div>
                <div class="rr-card-desc">${esc(c.desc || '班级指标')}</div>
                ${renderKpiRow([
                    { k: '平均分', v: ctx.avgScore },
                    { k: '及格率', v: fmtPct(ctx.passRate) },
                    { k: '优秀率', v: fmtPct(ctx.excellentRate) }
                ])}
                ${series.length > 1 ? '' : `
                    <div class="rr-bars">
                        ${barRow('及格率', ctx.passRate)}
                        ${barRow('优秀率', ctx.excellentRate)}
                    </div>
                `}
                ${trend}
            </div>
        `;
    };

    const renderScoreDist = (ctx, c) => {
        const rng = rngOf(ctx, c, 'scoreDist');
        const total = ctx.studentCount || 48;
        const bins = [
            { k: '0–59', w: 0.9 + rng() * 0.8 },
            { k: '60–69', w: 1.0 + rng() * 0.9 },
            { k: '70–79', w: 1.2 + rng() * 0.9 },
            { k: '80–89', w: 1.1 + rng() * 0.8 },
            { k: '90–100', w: 0.7 + rng() * 0.7 }
        ];
        const sum = bins.reduce((s, x) => s + x.w, 0) || 1;
        const raw = bins.map(b => (b.w / sum) * total);
        const base = raw.map(v => Math.floor(v));
        let left = total - base.reduce((s, v) => s + v, 0);
        const rem = raw.map((v, i) => ({ i, r: v - base[i] })).sort((a, b) => b.r - a.r);
        for (let i = 0; i < left; i += 1) base[rem[i]?.i ?? 0] += 1;
        const rows = bins.map((b, i) => ({ label: b.k, n: base[i] || 0 }));
        const max = Math.max(1, ...rows.map(x => x.n));
        return `
            <div class="rr-card">
                <div class="rr-card-title">${esc(c.title || '班级分数段分布')}</div>
                <div class="rr-card-desc">${esc(c.desc || '分布统计')}</div>
                <div class="rr-bars">
                    ${rows.map(r => barRow(r.label, (r.n / max) * 100)).join('')}
                </div>
                <div class="rr-table">
                    <table>
                        <thead><tr><th>分数段</th><th style="width:120px;">人数</th><th style="width:120px;">占比</th></tr></thead>
                        <tbody>
                            ${rows.map(r => `<tr><td style="font-weight:900;color:rgba(17,17,17,.78);">${esc(r.label)}</td><td>${r.n}</td><td>${fmtPct((r.n / total) * 100)}</td></tr>`).join('')}
                        </tbody>
                    </table>
                </div>
            </div>
        `;
    };

    const renderClassRadar = (ctx, c) => {
        const rng = rngOf(ctx, c, 'classRadar');
        const dims = ['规范', '效率', '质量', '协作', '安全'];
        const values = dims.map(() => clamp(Math.floor(52 + rng() * 40), 0, 100));
        const max = 100;
        const r0 = 58;
        const cx = 120;
        const cy = 90;
        const pts = values.map((v, i) => {
            const ang = (Math.PI * 2 * i) / values.length - Math.PI / 2;
            const rr = (v / max) * r0;
            const x = cx + rr * Math.cos(ang);
            const y = cy + rr * Math.sin(ang);
            return `${x.toFixed(1)},${y.toFixed(1)}`;
        }).join(' ');
        return `
            <div class="rr-card">
                <div class="rr-card-title">${esc(c.title || '班级整体能力雷达图')}</div>
                <div class="rr-card-desc">${esc(c.desc || '平均分布')}</div>
                <div class="rr-chart rr-chart--radar">
                    <svg viewBox="0 0 240 180" width="100%" height="100%" aria-label="班级雷达图示意">
                        <g fill="none" stroke="rgba(0,0,0,.08)">
                            <polygon points="120,20 196,60 176,140 64,140 44,60"></polygon>
                            <polygon points="120,44 176,74 160,128 80,128 64,74"></polygon>
                            <polygon points="120,68 156,88 144,116 96,116 84,88"></polygon>
                            ${dims.map((_, i) => {
                                const ang = (Math.PI * 2 * i) / dims.length - Math.PI / 2;
                                const x = cx + r0 * Math.cos(ang);
                                const y = cy + r0 * Math.sin(ang);
                                return `<line x1="${cx}" y1="${cy}" x2="${x.toFixed(1)}" y2="${y.toFixed(1)}"></line>`;
                            }).join('')}
                        </g>
                        <polygon fill="rgba(108,93,211,.20)" stroke="rgba(108,93,211,.9)" stroke-width="2" points="${pts}"></polygon>
                        <g fill="rgba(17,17,17,.55)" font-size="11" font-weight="700">
                            <text x="112" y="16">规范</text>
                            <text x="200" y="64">效率</text>
                            <text x="178" y="154">质量</text>
                            <text x="54" y="154">协作</text>
                            <text x="18" y="64">安全</text>
                        </g>
                    </svg>
                </div>
                <div class="rr-bars">
                    ${dims.map((n, i) => barRow(n, values[i])).join('')}
                </div>
            </div>
        `;
    };

    const renderWrongTop = (ctx, c) => {
        const rng = rngOf(ctx, c, 'wrongTop10');
        const pools = [
            '输入校验与边界条件处理的正确方式…',
            '多选题评分规则（漏选/错选）口径…',
            '监控告警阈值设定与噪声控制…',
            '日志字段规范与链路追踪落地…',
            'SQL 聚合与分组的常见错误…',
            '数据可视化图表选择与误用…',
            '权限与鉴权边界的判定规则…',
            '文件导出格式与编码问题排查…',
            '异常重试策略与幂等设计…',
            '接口分页/排序的性能与正确性…',
            '缓存一致性与过期策略…',
            '指标口径与埋点一致性检查…'
        ];
        const used = new Set();
        const pickStem = () => {
            for (let i = 0; i < 20; i += 1) {
                const t = pools[Math.floor(rng() * pools.length)] || pools[0];
                if (!used.has(t)) {
                    used.add(t);
                    return t;
                }
            }
            return pools[0];
        };
        const rows = Array.from({ length: 10 }).map((_, i) => {
            const qid = Math.floor(1 + rng() * 30);
            const base = 72 - i * 3.6 + (rng() - 0.5) * 6;
            const rate = clamp(Math.round(base), 12, 92);
            return { qid, stem: pickStem(), rate };
        }).sort((a, b) => b.rate - a.rate);
        return `
            <div class="rr-card">
                <div class="rr-card-title">${esc(c.title || '高频错题Top10')}</div>
                <div class="rr-card-desc">${esc(c.desc || '高频错题')}</div>
                <div class="rr-table">
                    <table>
                        <thead><tr><th style="width:70px;">题号</th><th>题干摘要</th><th style="width:90px;">错误率</th></tr></thead>
                        <tbody>
                            ${rows.map(r => `<tr><td style="font-weight:900;color:rgba(17,17,17,.78);">${r.qid}</td><td>${esc(r.stem)}</td><td>${fmtPct(r.rate)}</td></tr>`).join('')}
                        </tbody>
                    </table>
                </div>
            </div>
        `;
    };

    const renderClassWeak = (ctx, c) => `
        <div class="rr-card">
            <div class="rr-card-title">${esc(c.title || '班级共性薄弱技能')}</div>
            <div class="rr-card-desc">${esc(c.desc || '共性短板')}</div>
            ${renderList([
        '规范：命名/格式/提交流程不一致导致返工',
        '质量：边界条件覆盖不足，缺少回归验证',
        '效率：缺少工具化/自动化意识，重复劳动偏多'
    ])}
        </div>
    `;

    const renderTeachAdvice = (ctx, c) => {
        // 需求文档 5.1.3：报告内容不再使用“固定占位文案”，优先使用后端统计结果（questionStats/jobFit 等）生成。
        const qs = Array.isArray(ctx?.questionStats) ? ctx.questionStats.slice() : [];
        qs.sort((a, b) => Number(b.wrongRate || 0) - Number(a.wrongRate || 0));
        const top = qs.slice(0, 3).map(x => String(x?.title || x?.questionId || '').trim()).filter(Boolean);
        const focus = top.length ? `围绕 Top 错题（${top.join('、')}）做讲评与同类变式训练。` : '围绕高频错因做讲评与同类变式训练（按题型/技能点归类）。';
        const steps = [
            `每周 1 次“错题回炉”：${focus}`,
            '建立“规范清单”：命名/提交/检查项标准化，并要求作答前自检。',
            '引入过程指标：完成率、得分分布、薄弱维度变化，形成“训练→复测→复盘”闭环。'
        ];
        return `
            <div class="rr-card">
                <div class="rr-card-title">${esc(c.title || '班级整体教学/训练建议')}</div>
                <div class="rr-card-desc">${esc(c.desc || '教学建议')}</div>
                <div class="rr-steps">
                    ${steps.map((t, i) => `<div class="rr-step"><span class="n">${i + 1}</span><span class="t">${esc(t)}</span></div>`).join('')}
                </div>
            </div>
        `;
    };

    const renderPersonalScoreRank = (ctx, c) => {
        const series = Array.isArray(ctx?.evalSeries) ? ctx.evalSeries : [];
        const usable = series.filter(x => Number.isFinite(Number(x.personalScore)));
        const latest = usable[usable.length - 1] || null;
        const rng = rngOf(ctx, c, 'rank');
        const rank = latest?.personalRank != null ? Math.max(1, Math.round(Number(latest.personalRank))) : Math.floor(1 + rng() * 38);
        const total = latest?.personalTotal != null ? Math.max(1, Math.round(Number(latest.personalTotal))) : Math.floor(40 + rng() * 15);
        const score = latest?.personalScore != null ? clamp(Math.round(Number(latest.personalScore)), 0, 100) : clamp(ctx.avgScore + Math.floor(8 + rng() * 18), 0, 100);
        const trend = usable.length > 1
            ? (() => {
                const labels = usable.map(x => fmtMd(x.time));
                const vals = usable.map(x => Number(x.personalScore || 0));
                const lo = Math.min(...vals);
                const hi = Math.max(...vals);
                const pad = Math.max(6, Math.round((hi - lo) * 0.18));
                return `
                    <div style="margin-top:10px;border:1px solid rgba(0,0,0,.08);border-radius:14px;background:rgba(0,0,0,.02);padding:10px;">
                        <div style="font-weight:900;color:rgba(17,17,17,.76);margin-bottom:8px;">个人总分趋势</div>
                        <div style="height:180px;">${renderLineSvg({ labels, values: vals, color: '#6c5dd3', yMin: lo - pad, yMax: hi + pad, height: 180 })}</div>
                    </div>
                `;
            })()
            : '';
        return `
            <div class="rr-card">
                <div class="rr-card-title">${esc(c.title || '个人总分/排名/班级均分')}</div>
                <div class="rr-card-desc">${esc(c.desc || '个人分数信息')}</div>
                ${renderKpiRow([
        { k: '个人总分', v: score },
        { k: '班级均分', v: ctx.avgScore },
        { k: '班级排名', v: `${rank}/${total}` }
    ])}
                ${trend}
            </div>
        `;
    };

    const renderPersonalWrong = (ctx, c) => `
        <div class="rr-card">
            <div class="rr-card-title">${esc(c.title || '个人错题/错题解析')}</div>
            <div class="rr-card-desc">${esc(c.desc || '错题解析')}</div>
            ${renderWrongList(ctx, { ...c, title: c.title || '个人错题/错题解析' })}
        </div>
    `;

    const renderPersonalAdvice = (ctx, c) => `
        <div class="rr-card">
            <div class="rr-card-title">${esc(c.title || '个人学习建议')}</div>
            <div class="rr-card-desc">${esc(c.desc || '学习建议')}</div>
            ${renderList([
        '每天 15 分钟专项训练：边界条件/异常处理',
        '每周 1 次模拟测评：控制节奏并复盘错因',
        '建立错题本：错因分类（理解/粗心/规则）并做同类题'
    ])}
        </div>
    `;

    const renderClassWrong = (ctx, c) => `
        <div class="rr-card">
            <div class="rr-card-title">${esc(c.title || '班级高频错题')}</div>
            <div class="rr-card-desc">${esc(c.desc || '高频错题')}</div>
            ${renderWrongTop(ctx, { ...c, title: c.title || '班级高频错题' })}
        </div>
    `;

    const renderClassStudy = (ctx, c) => `
        <div class="rr-card">
            <div class="rr-card-title">${esc(c.title || '班级整体学情分析')}</div>
            <div class="rr-card-desc">${esc(c.desc || '学情分析')}</div>
            <div class="rr-paragraph">
                班级整体掌握情况呈“中间集中、两端分散”特征：中间层学生数量最多，但上层拔高与下层补弱仍需分层推进。<br>
                建议：按分数段制定训练包（基础/提升/冲刺），并用阶段测评跟踪提升曲线。
            </div>
        </div>
    `;

    const renderGeneric = (ctx, c) => {
        const chart = String(c?.chart || 'auto');
        const hint = (() => {
            if (chart === 'radar') {
                const rng = rngOf(ctx, c, 'genericRadar');
                const dims = ['A', 'B', 'C', 'D', 'E'];
                const values = dims.map(() => clamp(Math.floor(52 + rng() * 40), 0, 100));
                const max = 100;
                const r0 = 58;
                const cx = 120;
                const cy = 90;
                const pts = values.map((v, i) => {
                    const ang = (Math.PI * 2 * i) / values.length - Math.PI / 2;
                    const rr = (v / max) * r0;
                    const x = cx + rr * Math.cos(ang);
                    const y = cy + rr * Math.sin(ang);
                    return `${x.toFixed(1)},${y.toFixed(1)}`;
                }).join(' ');
                return `
                    <div class="rr-chart rr-chart--radar">
                        <svg viewBox="0 0 240 180" width="100%" height="100%" aria-label="雷达图示意">
                            <g fill="none" stroke="rgba(0,0,0,.08)">
                                <polygon points="120,20 196,60 176,140 64,140 44,60"></polygon>
                                <polygon points="120,44 176,74 160,128 80,128 64,74"></polygon>
                                <polygon points="120,68 156,88 144,116 96,116 84,88"></polygon>
                            </g>
                            <polygon fill="rgba(108,93,211,.20)" stroke="rgba(108,93,211,.9)" stroke-width="2" points="${pts}"></polygon>
                        </svg>
                    </div>
                `;
            }
            if (chart === 'bar') {
                const rng = rngOf(ctx, c, 'genericBar');
                const rows = ['维度1', '维度2', '维度3', '维度4', '维度5'].map(n => ({ n, v: clamp(Math.floor(52 + rng() * 40), 0, 100) }));
                return `<div class="rr-bars">${rows.map(r => barRow(r.n, r.v)).join('')}</div>`;
            }
            if (chart === 'pie') {
                const rng = rngOf(ctx, c, 'genericPie');
                const seg = [
                    { k: 'A', v: Math.floor(10 + rng() * 28) },
                    { k: 'B', v: Math.floor(10 + rng() * 28) },
                    { k: 'C', v: Math.floor(10 + rng() * 28) },
                    { k: 'D', v: Math.floor(10 + rng() * 28) }
                ];
                return renderMiniPie(seg, `${ctx.seedBase}|${c.defId || ''}|${c.id || ''}`);
            }
            return `<div class="rr-tip">组件ID：${esc(c.defId || '')} · 图表：${esc(chart)}</div>`;
        })();
        return `
            <div class="rr-card">
                <div class="rr-card-title">${esc(c.title || '组件')}</div>
                <div class="rr-card-desc">${esc(c.desc || '示例数据渲染')}</div>
                ${hint}
            </div>
        `;
    };

    const renderByDefId = (ctx, c) => {
        const id = String(c?.defId || '');
        if (id === 'header') return renderHeader(ctx, c);
        if (id === 'hollandTag') return renderHollandTag(ctx, c);
        if (id === 'hollandRadar') return renderHollandRadar(ctx, c);
        if (id === 'advantages') return renderAdvantages(ctx, c);
        if (id === 'improve') return renderImproveTraits(ctx, c);
        if (id === 'career') return renderCareer(ctx, c);
        if (id === 'hollandText') return renderHollandText(ctx, c);
        if (id === 'hollandCount') return renderHollandCount(ctx, c);
        if (id === 'hollandBar') return renderHollandBar(ctx, c);
        if (id === 'hollandPie') return renderHollandPie(ctx, c);
        if (id === 'maskedList') return renderMaskedList(ctx, c);
        if (id === 'classSummary') return renderClassSummary(ctx, c);
        if (id === 'jobFitGauge') return renderJobFitGauge(ctx, c);
        if (id === 'jobFitRank') return renderJobFitRank(ctx, c);
        if (id === 'aiComment') return renderAiComment(ctx, c);
        if (id === 'jobRadar') return renderRadar(ctx, c);
        if (id === 'scoreBars') return renderScoreBars(ctx, c);
        if (id === 'wrongList') return renderWrongList(ctx, c);
        if (id === 'weakPoint') return renderWeakPoint(ctx, c);
        if (id === 'improvePlan') return renderImprovePlan(ctx, c);
        if (id === 'resource') return renderResource(ctx, c);
        if (id === 'scoreDist') return renderScoreDist(ctx, c);
        if (id === 'scoreSummary') return renderScoreSummary(ctx, c);
        if (id === 'classRadar') return renderClassRadar(ctx, c);
        if (id === 'wrongTop') return renderWrongTop(ctx, c);
        if (id === 'classWeak') return renderClassWeak(ctx, c);
        if (id === 'teachAdvice') return renderTeachAdvice(ctx, c);
        if (id === 'jobMajorFit') return renderJobMajorFitTable(ctx, c);
        if (id === 'jobCoreSkill') return renderJobCoreSkillTabs(ctx, c);
        if (id === 'jobCollegePostFit') return renderJobCollegePostFitTable(ctx, c);
        if (id === 'jobMajorDim') return renderJobMajorDimBar(ctx, c);
        if (id === 'personalScoreRank') return renderPersonalScoreRank(ctx, c);
        if (id === 'personalWrong') return renderPersonalWrong(ctx, c);
        if (id === 'personalAdvice') return renderPersonalAdvice(ctx, c);
        if (id === 'passRate') return renderPassRate(ctx, c);
        if (id === 'classWrong') return renderClassWrong(ctx, c);
        if (id === 'classStudy') return renderClassStudy(ctx, c);
        if (id === 'privacy') return renderPrivacy(ctx, c);
        return renderGeneric(ctx, c);
    };

    const renderFromComponents = ({ report, components, componentIds }) => {
        const ctx = sampleCtx(report);
        const base = Array.isArray(components) ? components : [];
        const visible = base.filter(c => !c?.hidden);
        const pickIds = Array.isArray(componentIds) ? new Set(componentIds.map(String)) : null;
        const list = pickIds ? visible.filter(c => pickIds.has(String(c.id || ''))) : visible;
        const trend = renderTrendCard(ctx);
        const introOrder = ['header', 'jobFitGauge', 'jobFitRank', 'aiComment'];
        const introSet = new Set(introOrder);
        const intro = introOrder.flatMap(defId => list.filter(c => String(c?.defId || '') === defId));
        const introIds = new Set(intro.map(x => String(x?.id || '')));
        const rest = list.filter(c => !introIds.has(String(c?.id || '')));
        return `
            <div class="rr-wrap">
                <div class="rr-meta">${esc(labelType(ctx.type))} · ${esc(labelDim(ctx.dimension))}</div>
                <div class="rr-grid">
                    ${intro.map(c => renderByDefId(ctx, c)).join('')}
                    ${trend}
                    ${(rest.length ? rest.map(c => renderByDefId(ctx, c)).join('') : '') || '<div class="rr-empty">暂无可渲染组件。</div>'}
                </div>
            </div>
        `;
    };

    window.ReportRenderer = {
        renderFromComponents
    };
})();
