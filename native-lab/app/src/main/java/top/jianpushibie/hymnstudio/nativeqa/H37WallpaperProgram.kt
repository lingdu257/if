package top.jianpushibie.hymnstudio.nativeqa

import kotlin.math.*

// Deterministic native Kotlin generated from locked H37 artwork math; no JS runtime.
// Source function section SHA-256: 1d18035a294c110455b4cae6d84eb2b5dac913fdb962892037867803fd922bb0
internal object H37WallpaperProgram {
    private fun fillSkyGradient(cv: BgCanvas, w: Double, h: Double, hexArr: List<String?>, posArr: List<Double>, slantX: Double = 0.0) {
        var p = BgPaint((BgPaint.ANTI_ALIAS_FLAG or BgPaint.DITHER_FLAG))
        p.setShader(makeLinear((w * (if (truthy(slantX)) slantX else 0.0)), 0.0, ((w * (1.0 - (if (truthy(slantX)) slantX else 0.0))) * 0.25), h, hexArr, null, posArr))
        cv.drawRect(0.0, 0.0, w, h, p)
    }
    private fun drawGlow(cv: BgCanvas, cx: Double, cy: Double, rx: Double, ry: Double, hex: String?, alphaMax: Double, midStop: Double = 0.48) {
        var p = BgPaint((BgPaint.ANTI_ALIAS_FLAG or BgPaint.DITHER_FLAG))
        p.setShader(makeRadial(0.0, 0.0, 1.0, listOf(hex, hex, hex), listOf(alphaMax, jsRound((alphaMax * 0.42)), 0.0), listOf(0.0, (if (truthy(midStop)) midStop else 0.48), 1.0)))
        cv.save()
        cv.translate(cx, cy)
        cv.scale(max(1.0, rx), max(1.0, ry))
        cv.drawCircle(0.0, 0.0, 1.0, p)
        cv.restore()
    }
    private fun drawGodRays(cv: BgCanvas, w: Double, h: Double, ox: Double, oy: Double, angleDeg: Double, rayCount: Double, spreadDeg: Double, length: Double, widthBase: Double, hex: String?, alpha: Double, seed: Double) {
        var rng = seededRng(seed)
        var p = BgPaint((BgPaint.ANTI_ALIAS_FLAG or BgPaint.DITHER_FLAG))
        p.setMaskFilter(BgBlur(max(8.0, (widthBase * 0.32)), BgBlur.Blur.NORMAL))
        run {
            var i = 0.0
            while (truthy((i < rayCount))) {
                var frac = (if (truthy((rayCount > 1.0))) ((i / (rayCount - 1.0)) - 0.5) else 0.0)
                var ang = ((((angleDeg + (frac * spreadDeg)) + ((rng() - 0.5) * 4.0)) * PI) / 180.0)
                var len = (length * (0.76 + (rng() * 0.32)))
                var rw = (widthBase * (0.65 + (rng() * 0.70)))
                var ex = (ox + (cos(ang) * len))
                var ey = (oy + (sin(ang) * len))
                var nx = (-sin(ang))
                var ny = cos(ang)
                var path = BgPath()
                path.moveTo((ox - ((nx * rw) * 0.22)), (oy - ((ny * rw) * 0.22)))
                path.lineTo((ox + ((nx * rw) * 0.22)), (oy + ((ny * rw) * 0.22)))
                path.lineTo((ex + ((nx * rw) * 1.15)), (ey + ((ny * rw) * 1.15)))
                path.lineTo((ex - ((nx * rw) * 1.15)), (ey - ((ny * rw) * 1.15)))
                path.close()
                var aRay = jsRound((alpha * (0.55 + (rng() * 0.45))))
                p.setShader(makeLinear(ox, oy, ex, ey, listOf(hex, hex, hex), listOf(aRay, jsRound((aRay * 0.46)), 0.0), listOf(0.0, 0.42, 1.0)))
                cv.drawPath(path, p)
                i += 1.0
            }
        }
        p.setMaskFilter(null)
        p.setShader(null)
        var dp = BgPaint(BgPaint.ANTI_ALIAS_FLAG)
        var unit = (min(w, h) / 420.0)
        run {
            var d = 0.0
            while (truthy((d < 26.0))) {
                var angD = (((angleDeg + (((rng() - 0.5) * spreadDeg) * 1.1)) * PI) / 180.0)
                var dist = (length * (0.12 + (rng() * 0.72)))
                var px = ((ox + (cos(angD) * dist)) + (((rng() - 0.5) * widthBase) * 1.2))
                var py = ((oy + (sin(angD) * dist)) + (((rng() - 0.5) * widthBase) * 0.8))
                setHex(dp, hex, jsRound((alpha * (0.5 + (rng() * 0.7)))))
                cv.drawCircle(px, py, ((0.8 + (rng() * 1.6)) * unit), dp)
                d += 1.0
            }
        }
    }
    private fun drawStarField(cv: BgCanvas, w: Double, h: Double, count: Double, seed: Double, hexA: String?, hexB: String?, maxAlpha: Double, yMaxRatio: Double = 0.78) {
        var rng = seededRng(seed)
        var p = BgPaint(BgPaint.ANTI_ALIAS_FLAG)
        var yLim = (h * (if (truthy(yMaxRatio)) yMaxRatio else 0.78))
        var unit = (min(w, h) / 420.0)
        run {
            var i = 0.0
            while (truthy((i < count))) {
                var x = (rng() * w)
                var y = (jsPow(rng(), 0.85) * yLim)
                var r = ((0.55 + (jsPow(rng(), 2.2) * 2.1)) * unit)
                var a = jsRound(((maxAlpha * (0.30 + (0.70 * rng()))) * (1.0 - ((y / yLim) * 0.28))))
                var col = (if (truthy((truthy(((i % 4.0) == 0.0)) && truthy(hexB)))) hexB else hexA)
                setHex(p, col, a)
                cv.drawCircle(x, y, r, p)
                if (truthy(((i % 9.0) == 0.0))) {
                    var gl = (r * 5.2)
                    p.setStyle(BgPaint.Style.STROKE)
                    p.setStrokeWidth(max(0.7, (0.75 * unit)))
                    setHex(p, col, jsRound((a * 0.75)))
                    cv.drawLine((x - gl), y, (x + gl), y, p)
                    cv.drawLine(x, (y - gl), x, (y + gl), p)
                    p.setStyle(BgPaint.Style.FILL)
                    setHex(p, col, jsRound((a * 0.25)))
                    cv.drawCircle(x, y, (r * 3.0), p)
                }
                i += 1.0
            }
        }
    }
    private fun drawAuroraCurtain(cv: BgCanvas, w: Double, h: Double, yBase: Double, amp: Double, thickness: Double, hexBottom: String?, hexTop: String?, alpha: Double, seed: Double) {
        var rng = seededRng(seed)
        var phase = (rng() * 6.28)
        var steps = 42.0
        var xs = mutableListOf<Double>()
        var ys = mutableListOf<Double>()
        run {
            var i = 0.0
            while (truthy((i <= steps))) {
                var u = (i / steps)
                xs.add((u * w))
                ys.add(((yBase + (sin((((u * PI) * 2.0) + phase)) * amp)) + (cos((((u * PI) * 3.9) - (phase * 0.7))) * (amp * 0.34))))
                i += 1.0
            }
        }
        var body = BgPath()
        body.moveTo(xs[(0.0).toInt()], ys[(0.0).toInt()])
        run {
            var k = 1.0
            while (truthy((k <= steps))) {
                body.lineTo(xs[(k).toInt()], ys[(k).toInt()])
                k += 1.0
            }
        }
        run {
            var j = steps
            while (truthy((j >= 0.0))) {
                var env = (0.36 + (0.64 * sin(((j / steps) * PI))))
                body.lineTo(xs[(j).toInt()], (ys[(j).toInt()] - (thickness * env)))
                j -= 1.0
            }
        }
        body.close()
        var p = BgPaint((BgPaint.ANTI_ALIAS_FLAG or BgPaint.DITHER_FLAG))
        p.setShader(makeLinear(0.0, (yBase + amp), 0.0, ((yBase - thickness) - amp), listOf(hexBottom, hexTop, hexTop), listOf(alpha, jsRound((alpha * 0.55)), 0.0), listOf(0.0, 0.45, 1.0)))
        p.setMaskFilter(BgBlur(max(6.0, (thickness * 0.16)), BgBlur.Blur.NORMAL))
        cv.drawPath(body, p)
        var rp = BgPaint(BgPaint.ANTI_ALIAS_FLAG)
        rp.setStyle(BgPaint.Style.STROKE)
        rp.setStrokeCap(BgPaint.Cap.ROUND)
        run {
            var s = 2.0
            while (truthy((s < (steps - 1.0)))) {
                var u2 = (s / steps)
                var rayH = ((thickness * (0.55 + (0.55 * sin((u2 * PI))))) * (0.65 + (rng() * 0.45)))
                rp.setStrokeWidth(max(1.2, ((w / steps) * 0.65)))
                rp.setShader(makeLinear(xs[(s).toInt()], ys[(s).toInt()], xs[(s).toInt()], (ys[(s).toInt()] - rayH), listOf(hexBottom, hexTop), listOf(jsRound((alpha * 0.52)), 0.0), listOf(0.0, 1.0)))
                cv.drawLine(xs[(s).toInt()], ys[(s).toInt()], xs[(s).toInt()], (ys[(s).toInt()] - rayH), rp)
                s += 2.0
            }
        }
        var ridge = BgPath()
        ridge.moveTo(xs[(0.0).toInt()], ys[(0.0).toInt()])
        run {
            var m = 1.0
            while (truthy((m <= steps))) {
                ridge.lineTo(xs[(m).toInt()], ys[(m).toInt()])
                m += 1.0
            }
        }
        var lp = BgPaint(BgPaint.ANTI_ALIAS_FLAG)
        lp.setStyle(BgPaint.Style.STROKE)
        lp.setStrokeWidth(max(1.4, (thickness * 0.055)))
        lp.setShader(makeLinear(0.0, yBase, w, yBase, listOf(hexBottom, "#FFFFFF", hexTop), listOf(0.0, min(230.0, jsRound((alpha * 0.95))), 0.0), listOf(0.0, 0.5, 1.0)))
        lp.setMaskFilter(BgBlur(max(2.0, (thickness * 0.05)), BgBlur.Blur.NORMAL))
        cv.drawPath(ridge, lp)
    }
    private fun drawWaterSurface(cv: BgCanvas, w: Double, h: Double, waterY: Double, topHex: String?, botHex: String?, highlightHex: String?, alpha: Double, seed: Double) {
        var rng = seededRng(seed)
        var p = BgPaint((BgPaint.ANTI_ALIAS_FLAG or BgPaint.DITHER_FLAG))
        p.setShader(makeLinear(0.0, waterY, 0.0, h, listOf(topHex, botHex), listOf(alpha, min(255.0, (alpha + 30.0))), listOf(0.0, 1.0)))
        cv.drawRect(0.0, waterY, w, h, p)
        var hp = BgPaint(BgPaint.ANTI_ALIAS_FLAG)
        hp.setStyle(BgPaint.Style.STROKE)
        hp.setStrokeWidth(max(1.0, (h * 0.0018)))
        hp.setShader(makeLinear(0.0, waterY, w, waterY, listOf(highlightHex, highlightHex, highlightHex), listOf(0.0, jsRound((alpha * 0.45)), 0.0), listOf(0.0, 0.5, 1.0)))
        cv.drawLine(0.0, waterY, w, waterY, hp)
        var wp = BgPaint(BgPaint.ANTI_ALIAS_FLAG)
        wp.setStyle(BgPaint.Style.STROKE)
        wp.setStrokeCap(BgPaint.Cap.ROUND)
        var wh = max(1.0, (h - waterY))
        run {
            var i = 0.0
            while (truthy((i < 28.0))) {
                var depth = jsPow(rng(), 1.4)
                var ry = (waterY + ((depth * wh) * 0.92))
                var rLen = ((w * (0.04 + (depth * 0.22))) * (0.6 + (rng() * 0.8)))
                var rx = (w * (0.12 + (rng() * 0.76)))
                wp.setStrokeWidth(max(0.8, ((0.9 + (depth * 2.2)) * (w / 540.0))))
                setHex(wp, highlightHex, jsRound(((24.0 + ((1.0 - depth) * 76.0)) * (0.5 + (rng() * 0.5)))))
                cv.drawLine((rx - (rLen * 0.5)), ry, (rx + (rLen * 0.5)), ry, wp)
                i += 1.0
            }
        }
    }
    private fun drawMountainRange(cv: BgCanvas, w: Double, h: Double, yBase: Double, heightAmp: Double, hexTop: String?, hexBot: String?, alpha: Double, seed: Double, jagged: Boolean, ridgeHex: String? = null, mistHex: String? = null) {
        var rng = seededRng(seed)
        var segs = (if (truthy(jagged)) 22.0 else 14.0)
        var pts = mutableListOf<List<Double>>()
        run {
            var i = 0.0
            while (truthy((i <= segs))) {
                var u = (i / segs)
                var x = (u * w)
                var macro = ((sin((((u * PI) * (if (truthy(jagged)) 2.6 else 1.5)) + (rng() * 0.8))) * heightAmp) * 0.58)
                var detail = (((rng() - 0.44) * heightAmp) * (if (truthy(jagged)) 0.62 else 0.26))
                pts.add(listOf(x, ((yBase - abs(macro)) + detail)))
                i += 1.0
            }
        }
        var path = BgPath()
        var ridgePath = BgPath()
        path.moveTo(0.0, h)
        path.lineTo(pts[(0.0).toInt()][(0.0).toInt()], pts[(0.0).toInt()][(1.0).toInt()])
        ridgePath.moveTo(pts[(0.0).toInt()][(0.0).toInt()], pts[(0.0).toInt()][(1.0).toInt()])
        run {
            var j = 1.0
            while (truthy((j < pts.size.toDouble()))) {
                if (truthy(jagged)) {
                    path.lineTo(pts[(j).toInt()][(0.0).toInt()], pts[(j).toInt()][(1.0).toInt()])
                    ridgePath.lineTo(pts[(j).toInt()][(0.0).toInt()], pts[(j).toInt()][(1.0).toInt()])
                } else {
                    var mx = ((pts[((j - 1.0)).toInt()][(0.0).toInt()] + pts[(j).toInt()][(0.0).toInt()]) * 0.5)
                    var my = ((pts[((j - 1.0)).toInt()][(1.0).toInt()] + pts[(j).toInt()][(1.0).toInt()]) * 0.5)
                    path.quadTo(pts[((j - 1.0)).toInt()][(0.0).toInt()], pts[((j - 1.0)).toInt()][(1.0).toInt()], mx, my)
                    ridgePath.quadTo(pts[((j - 1.0)).toInt()][(0.0).toInt()], pts[((j - 1.0)).toInt()][(1.0).toInt()], mx, my)
                }
                j += 1.0
            }
        }
        path.lineTo(w, h)
        path.close()
        var p = BgPaint((BgPaint.ANTI_ALIAS_FLAG or BgPaint.DITHER_FLAG))
        p.setShader(makeLinear(0.0, (yBase - heightAmp), 0.0, min(h, (yBase + (heightAmp * 1.4))), listOf(hexTop, hexBot), listOf(alpha, min(255.0, (alpha + 28.0))), listOf(0.0, 1.0)))
        cv.drawPath(path, p)
        if (truthy(ridgeHex)) {
            var hp = BgPaint(BgPaint.ANTI_ALIAS_FLAG)
            hp.setStyle(BgPaint.Style.STROKE)
            hp.setStrokeWidth(max(1.0, (min(w, h) * 0.0026)))
            setHex(hp, ridgeHex, min(185.0, jsRound((alpha * 0.58))))
            cv.drawPath(ridgePath, hp)
        }
        if (truthy(mistHex)) {
            var mp = BgPaint(BgPaint.ANTI_ALIAS_FLAG)
            mp.setShader(makeLinear(0.0, (yBase - (heightAmp * 0.12)), 0.0, min(h, (yBase + (heightAmp * 0.72))), listOf(mistHex, mistHex, mistHex), listOf(0.0, jsRound((alpha * 0.36)), 0.0), listOf(0.0, 0.5, 1.0)))
            cv.drawRect(0.0, (yBase - (heightAmp * 0.12)), w, min(h, (yBase + (heightAmp * 0.72))), mp)
        }
    }
    private fun drawCathedralRose(cv: BgCanvas, cx: Double, cy: Double, r: Double, lineHex: String?, fillHexA: String?, fillHexB: String?, alpha: Double) {
        if (truthy((truthy(fillHexA) && truthy(fillHexB)))) {
            var fp = BgPaint(BgPaint.ANTI_ALIAS_FLAG)
            run {
                var k = 0.0
                while (truthy((k < 12.0))) {
                    var a0 = ((PI / 6.0) * k)
                    var px = (cx + ((cos(a0) * r) * 0.72))
                    var py = (cy + ((sin(a0) * r) * 0.72))
                    setHex(fp, (if (truthy(((k % 2.0) == 0.0))) fillHexA else fillHexB), jsRound((alpha * 0.36)))
                    cv.drawCircle(px, py, (r * 0.15), fp)
                    k += 1.0
                }
            }
        }
        var p = BgPaint(BgPaint.ANTI_ALIAS_FLAG)
        p.setStyle(BgPaint.Style.STROKE)
        setHex(p, lineHex, alpha)
        var sw = max(1.1, (r * 0.011))
        p.setStrokeWidth((sw * 1.6))
        cv.drawCircle(cx, cy, r, p)
        p.setStrokeWidth(sw)
        cv.drawCircle(cx, cy, (r * 0.88), p)
        cv.drawCircle(cx, cy, (r * 0.56), p)
        cv.drawCircle(cx, cy, (r * 0.26), p)
        run {
            var i = 0.0
            while (truthy((i < 12.0))) {
                var a = ((PI / 6.0) * i)
                cv.drawLine((cx + ((cos(a) * r) * 0.26)), (cy + ((sin(a) * r) * 0.26)), (cx + (cos(a) * r)), (cy + (sin(a) * r)), p)
                var mx = (cx + ((cos((a + (PI / 12.0))) * r) * 0.72))
                var my = (cy + ((sin((a + (PI / 12.0))) * r) * 0.72))
                cv.drawCircle(mx, my, (r * 0.10), p)
                var ix = (cx + ((cos((a + (PI / 12.0))) * r) * 0.41))
                var iy = (cy + ((sin((a + (PI / 12.0))) * r) * 0.41))
                cv.drawCircle(ix, iy, (r * 0.06), p)
                i += 1.0
            }
        }
    }
    private fun drawCloudSea(cv: BgCanvas, w: Double, h: Double, yBase: Double, lightHex: String?, shadowHex: String?, alpha: Double, seed: Double) {
        var rng = seededRng(seed)
        var p = BgPaint(BgPaint.ANTI_ALIAS_FLAG)
        p.setMaskFilter(BgBlur(max(10.0, (w * 0.025)), BgBlur.Blur.NORMAL))
        run {
            var i = 0.0
            while (truthy((i < 14.0))) {
                var cx = (((i / 13.0) * w) + (((rng() - 0.5) * w) * 0.12))
                var cy = (yBase + (((rng() - 0.4) * h) * 0.075))
                var rx = (w * (0.14 + (rng() * 0.17)))
                var ry = (h * (0.048 + (rng() * 0.056)))
                if (truthy(shadowHex)) {
                    setHex(p, shadowHex, jsRound((alpha * 0.65)))
                    cv.drawOval(BgRect((cx - rx), (cy - (ry * 0.65)), (cx + rx), (cy + (ry * 1.15))), p)
                }
                setHex(p, lightHex, jsRound((alpha * (0.72 + (rng() * 0.28)))))
                cv.drawOval(BgRect((cx - (rx * 0.92)), (cy - ry), (cx + (rx * 0.92)), (cy + (ry * 0.72))), p)
                i += 1.0
            }
        }
    }
    private fun drawFineBamboo(cv: BgCanvas, w: Double, h: Double, hex: String?, alpha: Double, seed: Double) {
        var rng = seededRng(seed)
        var p = BgPaint(BgPaint.ANTI_ALIAS_FLAG)
        p.setStyle(BgPaint.Style.STROKE)
        p.setStrokeCap(BgPaint.Cap.ROUND)
        var stalks = listOf(Stalk(x0 = (w * 1.04), y0 = (h * 0.30), x1 = (w * 0.62), y1 = ((-h) * 0.02), sw = max(2.4, (w * 0.0075))), Stalk(x0 = (w * 1.02), y0 = (h * 0.44), x1 = (w * 0.78), y1 = (h * 0.02), sw = max(1.8, (w * 0.005))), Stalk(x0 = ((-w) * 0.03), y0 = (h * 0.74), x1 = (w * 0.24), y1 = (h * 1.03), sw = max(2.1, (w * 0.006))))
        run {
            var s = 0.0
            while (truthy((s < stalks.size.toDouble()))) {
                var st = stalks[(s).toInt()]
                setHex(p, hex, jsRound((alpha * 0.88)))
                p.setStrokeWidth(st.sw)
                cv.drawLine(st.x0, st.y0, st.x1, st.y1, p)
                var lp = BgPaint(BgPaint.ANTI_ALIAS_FLAG)
                lp.setStyle(BgPaint.Style.FILL)
                run {
                    var k = 0.0
                    while (truthy((k < 10.0))) {
                        var t = (0.14 + ((k / 10.0) * 0.78))
                        var bx = (st.x0 + ((st.x1 - st.x0) * t))
                        var by = (st.y0 + ((st.y1 - st.y0) * t))
                        var ang = ((if (truthy((s == 2.0))) (-0.85) else 2.15) + ((rng() - 0.5) * 1.4))
                        var len = (w * (0.09 + (rng() * 0.095)))
                        var leaf = BgPath()
                        var ex = (bx + (cos(ang) * len))
                        var ey = (by + (sin(ang) * len))
                        var nx = (((-sin(ang)) * len) * 0.15)
                        var ny = ((cos(ang) * len) * 0.15)
                        leaf.moveTo(bx, by)
                        leaf.quadTo((((bx + ex) * 0.5) + nx), (((by + ey) * 0.5) + ny), ex, ey)
                        leaf.quadTo((((bx + ex) * 0.5) - nx), (((by + ey) * 0.5) - ny), bx, by)
                        leaf.close()
                        setHex(lp, hex, jsRound((alpha * (0.55 + (rng() * 0.45)))))
                        cv.drawPath(leaf, lp)
                        k += 1.0
                    }
                }
                s += 1.0
            }
        }
    }
    private fun drawPlumBranch(cv: BgCanvas, w: Double, h: Double, branchHex: String?, blossomHex: String?, coreHex: String?, alpha: Double, seed: Double) {
        var rng = seededRng(seed)
        var bp = BgPaint(BgPaint.ANTI_ALIAS_FLAG)
        bp.setStyle(BgPaint.Style.STROKE)
        bp.setStrokeCap(BgPaint.Cap.ROUND)
        setHex(bp, branchHex, jsRound((alpha * 0.92)))
        var path = BgPath()
        path.moveTo((w * 1.03), (h * 0.18))
        path.cubicTo((w * 0.84), (h * 0.22), (w * 0.76), (h * 0.11), (w * 0.58), (h * 0.15))
        path.cubicTo((w * 0.48), (h * 0.17), (w * 0.42), (h * 0.10), (w * 0.34), (h * 0.12))
        bp.setStrokeWidth(max(2.6, (w * 0.008)))
        cv.drawPath(path, bp)
        var twig = BgPath()
        twig.moveTo((w * 0.75), (h * 0.15))
        twig.quadTo((w * 0.68), (h * 0.24), (w * 0.54), (h * 0.25))
        twig.moveTo((w * 0.88), (h * 0.19))
        twig.quadTo((w * 0.82), (h * 0.29), (w * 0.76), (h * 0.33))
        bp.setStrokeWidth(max(1.5, (w * 0.0045)))
        cv.drawPath(twig, bp)
        var spots = listOf(listOf(0.86, 0.17, 1.0), listOf(0.78, 0.14, 0.85), listOf(0.68, 0.13, 1.1), listOf(0.58, 0.15, 0.92), listOf(0.46, 0.13, 0.80), listOf(0.36, 0.12, 0.72), listOf(0.64, 0.23, 0.95), listOf(0.55, 0.25, 0.78), listOf(0.81, 0.27, 0.88), listOf(0.76, 0.32, 0.70), listOf(0.72, 0.18, 0.65))
        var fp = BgPaint(BgPaint.ANTI_ALIAS_FLAG)
        run {
            var i = 0.0
            while (truthy((i < spots.size.toDouble()))) {
                var fx = (w * spots[(i).toInt()][(0.0).toInt()])
                var fy = (h * spots[(i).toInt()][(1.0).toInt()])
                var fr = ((w * 0.017) * spots[(i).toInt()][(2.0).toInt()])
                setHex(fp, blossomHex, jsRound((alpha * (0.76 + (rng() * 0.22)))))
                run {
                    var k = 0.0
                    while (truthy((k < 5.0))) {
                        var a = ((((PI * 2.0) / 5.0) * k) + (i * 0.4))
                        cv.drawCircle((fx + ((cos(a) * fr) * 0.72)), (fy + ((sin(a) * fr) * 0.72)), (fr * 0.56), fp)
                        k += 1.0
                    }
                }
                setHex(fp, coreHex, jsRound((alpha * 0.9)))
                cv.drawCircle(fx, fy, (fr * 0.24), fp)
                i += 1.0
            }
        }
    }
    private fun drawPineForest(cv: BgCanvas, w: Double, h: Double, yBase: Double, hex: String?, alpha: Double, seed: Double) {
        var rng = seededRng(seed)
        var p = BgPaint(BgPaint.ANTI_ALIAS_FLAG)
        setHex(p, hex, alpha)
        var count = 28.0
        run {
            var i = 0.0
            while (truthy((i < count))) {
                var tx = (((i / (count - 1.0)) * w) + (((rng() - 0.5) * (w / count)) * 0.85))
                var th = (h * (0.065 + (rng() * 0.115)))
                var tw = (th * (0.36 + (rng() * 0.16)))
                var topY = (yBase - th)
                var tree = BgPath()
                tree.moveTo(tx, topY)
                tree.lineTo((tx - (tw * 0.52)), (topY + (th * 0.34)))
                tree.lineTo((tx - (tw * 0.24)), (topY + (th * 0.32)))
                tree.lineTo((tx - (tw * 0.78)), (topY + (th * 0.66)))
                tree.lineTo((tx - (tw * 0.38)), (topY + (th * 0.64)))
                tree.lineTo((tx - tw), (yBase + (h * 0.12)))
                tree.lineTo((tx + tw), (yBase + (h * 0.12)))
                tree.lineTo((tx + (tw * 0.38)), (topY + (th * 0.64)))
                tree.lineTo((tx + (tw * 0.78)), (topY + (th * 0.66)))
                tree.lineTo((tx + (tw * 0.24)), (topY + (th * 0.32)))
                tree.lineTo((tx + (tw * 0.52)), (topY + (th * 0.34)))
                tree.close()
                cv.drawPath(tree, p)
                i += 1.0
            }
        }
        cv.drawRect(0.0, (yBase + (h * 0.03)), w, h, p)
    }
    private fun drawLonelyBoat(cv: BgCanvas, cx: Double, cy: Double, scaleW: Double, hex: String?, alpha: Double) {
        var p = BgPaint(BgPaint.ANTI_ALIAS_FLAG)
        setHex(p, hex, alpha)
        var hull = BgPath()
        hull.moveTo((cx - (scaleW * 0.5)), cy)
        hull.quadTo(cx, (cy + (scaleW * 0.16)), (cx + (scaleW * 0.52)), (cy - (scaleW * 0.02)))
        hull.lineTo((cx + (scaleW * 0.36)), (cy + (scaleW * 0.13)))
        hull.lineTo((cx - (scaleW * 0.38)), (cy + (scaleW * 0.13)))
        hull.close()
        cv.drawPath(hull, p)
        cv.drawOval(BgRect((cx - (scaleW * 0.18)), (cy - (scaleW * 0.14)), (cx + (scaleW * 0.16)), (cy + (scaleW * 0.06))), p)
        setHex(p, hex, jsRound((alpha * 0.26)))
        cv.drawOval(BgRect((cx - (scaleW * 0.48)), (cy + (scaleW * 0.16)), (cx + (scaleW * 0.48)), (cy + (scaleW * 0.28))), p)
    }
    private fun applyCraftFinish(cv: BgCanvas, w: Double, h: Double, mode: String?, seed: Double) {
        var rng = seededRng(seed)
        var p = BgPaint(BgPaint.ANTI_ALIAS_FLAG)
        var unit = (min(w, h) / 480.0)
        if (truthy((mode == "paper"))) {
            p.setStyle(BgPaint.Style.STROKE)
            p.setStrokeWidth(max(0.7, (0.8 * unit)))
            run {
                var i = 0.0
                while (truthy((i < 65.0))) {
                    var fx = (rng() * w)
                    var fy = (rng() * h)
                    var fl = ((8.0 + (rng() * 22.0)) * unit)
                    var fa = (rng() * PI)
                    setHex(p, (if (truthy(((i % 2.0) == 0.0))) "#A89270" else "#FFFFFF"), jsRound((14.0 + (rng() * 18.0))))
                    cv.drawLine(fx, fy, (fx + (cos(fa) * fl)), (fy + (sin(fa) * fl)), p)
                    i += 1.0
                }
            }
            p.setStyle(BgPaint.Style.FILL)
        } else {
            if (truthy((mode == "dark"))) {
                p.setShader(makeRadial((w * 0.5), (h * 0.48), (max(w, h) * 0.72), listOf("#000000", "#000000", "#000000"), listOf(0.0, 12.0, 82.0), listOf(0.0, 0.58, 1.0)))
                cv.drawRect(0.0, 0.0, w, h, p)
                p.setShader(null)
            } else {
                if (truthy((mode == "light"))) {
                    p.setShader(makeRadial((w * 0.5), (h * 0.48), (max(w, h) * 0.75), listOf("#FFFFFF", "#C8D8F0", "#9AB4DC"), listOf(0.0, 10.0, 42.0), listOf(0.0, 0.62, 1.0)))
                    cv.drawRect(0.0, 0.0, w, h, p)
                    p.setShader(null)
                }
            }
        }
    }
    fun paintThemeWallpaper(themeKey: String?, v: Double, w: Double, h: Double, cv: BgCanvas) {
        var p = BgPaint((BgPaint.ANTI_ALIAS_FLAG or BgPaint.DITHER_FLAG))
        if (truthy((themeKey == "cyber"))) {
            if (truthy((v == 0.0))) {
                fillSkyGradient(cv, w, h, listOf("#041221", "#0A2238", "#07182B"), listOf(0.0, 0.52, 1.0))
                drawGlow(cv, (w * 0.50), (h * 0.22), (w * 0.88), (h * 0.34), "#14B8A6", 112.0)
                drawAuroraCurtain(cv, w, h, (h * 0.28), (h * 0.055), (h * 0.20), "#2DD4BF", "#38BDF8", 178.0, 102.0)
                drawAuroraCurtain(cv, w, h, (h * 0.36), (h * 0.048), (h * 0.16), "#818CF8", "#22D3EE", 145.0, 103.0)
                drawStarField(cv, w, h, 80.0, 101.0, "#E0F2FE", "#93C5FD", 220.0, 0.68)
                drawMountainRange(cv, w, h, (h * 0.76), (h * 0.10), "#194362", "#091B2C", 228.0, 104.0, true, "#5EEAD4", "#14B8A6")
                drawWaterSurface(cv, w, h, (h * 0.78), "#0C2940", "#05121F", "#5EEAD4", 235.0, 105.0)
                drawGlow(cv, (w * 0.48), (h * 0.86), (w * 0.68), (h * 0.12), "#2DD4BF", 92.0)
            } else {
                if (truthy((v == 1.0))) {
                    fillSkyGradient(cv, w, h, listOf("#030B1A", "#0B1B36", "#050E1E"), listOf(0.0, 0.50, 1.0))
                    drawGlow(cv, (w * 0.20), (h * 0.18), (w * 0.70), (h * 0.36), "#38BDF8", 122.0)
                    drawGlow(cv, (w * 0.82), (h * 0.74), (w * 0.70), (h * 0.36), "#7C3AED", 118.0)
                    var mw = BgPaint(BgPaint.ANTI_ALIAS_FLAG)
                    mw.setShader(makeLinear(0.0, (h * 0.04), w, (h * 0.92), listOf("#0A192F", "#38BDF8", "#A78BFA", "#2DD4BF", "#0A192F"), listOf(0.0, 108.0, 98.0, 76.0, 0.0), listOf(0.0, 0.28, 0.54, 0.78, 1.0)))
                    mw.setMaskFilter(BgBlur(max(14.0, (w * 0.048)), BgBlur.Blur.NORMAL))
                    cv.save()
                    cv.rotate((-28.0), (w * 0.5), (h * 0.5))
                    cv.drawOval(BgRect(((-w) * 0.28), (h * 0.30), (w * 1.28), (h * 0.60)), mw)
                    cv.restore()
                    drawStarField(cv, w, h, 160.0, 111.0, "#F0F9FF", "#C4B5FD", 242.0, 0.95)
                    drawMountainRange(cv, w, h, (h * 0.91), (h * 0.06), "#102844", "#040A15", 238.0, 112.0, true, "#60A5FA")
                } else {
                    if (truthy((v == 2.0))) {
                        fillSkyGradient(cv, w, h, listOf("#061629", "#0F2B47", "#061322"), listOf(0.0, 0.48, 1.0))
                        drawGlow(cv, (w * 0.78), (h * 0.15), (w * 0.56), (w * 0.56), "#7DD3FC", 128.0)
                        drawGlow(cv, (w * 0.78), (h * 0.15), (w * 0.24), (w * 0.24), "#E0F2FE", 168.0)
                        setHex(p, "#F8FAFC", 245.0)
                        cv.drawCircle((w * 0.78), (h * 0.15), (w * 0.066), p)
                        drawStarField(cv, w, h, 72.0, 121.0, "#E0F2FE", "#BAE6FD", 210.0, 0.62)
                        drawMountainRange(cv, w, h, (h * 0.74), (h * 0.12), "#2A6088", "#0E2942", 210.0, 122.0, true, "#BAE6FD")
                        drawMountainRange(cv, w, h, (h * 0.82), (h * 0.08), "#19405E", "#071625", 238.0, 123.0, true, "#7DD3FC")
                        drawWaterSurface(cv, w, h, (h * 0.84), "#0C273F", "#040F1C", "#BAE6FD", 235.0, 124.0)
                        drawGlow(cv, (w * 0.76), (h * 0.90), (w * 0.34), (h * 0.08), "#E0F2FE", 105.0)
                    } else {
                        if (truthy((v == 3.0))) {
                            fillSkyGradient(cv, w, h, listOf("#071326", "#112545", "#091529"), listOf(0.0, 0.50, 1.0))
                            drawGlow(cv, (w * 0.50), (h * 0.19), (w * 0.78), (h * 0.34), "#38BDF8", 118.0)
                            drawGodRays(cv, w, h, (w * 0.50), (h * 0.18), 90.0, 5.0, 48.0, (h * 0.72), (w * 0.09), "#7DD3FC", 56.0, 131.0)
                            drawCathedralRose(cv, (w * 0.50), (h * 0.19), (w * 0.42), "#93C5FD", "#38BDF8", "#818CF8", 96.0)
                            drawCathedralRose(cv, (w * 0.50), (h * 0.89), (w * 0.44), "#A5B4FC", "#2DD4BF", "#6366F1", 72.0)
                        } else {
                            if (truthy((v == 4.0))) {
                                fillSkyGradient(cv, w, h, listOf("#05101F", "#0C1F36", "#050E1B"), listOf(0.0, 0.52, 1.0))
                                drawGlow(cv, (w * 0.85), (h * 0.11), (w * 0.64), (h * 0.32), "#38BDF8", 96.0)
                                drawGlow(cv, (w * 0.16), (h * 0.84), (w * 0.66), (h * 0.28), "#14B8A6", 108.0)
                                p.setStyle(BgPaint.Style.STROKE)
                                p.setStrokeCap(BgPaint.Cap.ROUND)
                                var cx4 = (w * 0.85)
                                var cy4 = (h * 0.11)
                                run {
                                    var ri = 1.0
                                    while (truthy((ri <= 24.0))) {
                                        var rr = ((w * 0.062) * ri)
                                        setHex(p, (if (truthy(((ri % 4.0) == 0.0))) "#FDE68A" else (if (truthy(((ri % 3.0) == 0.0))) "#A5B4FC" else (if (truthy(((ri % 2.0) == 0.0))) "#5EEAD4" else "#7DD3FC"))), max(36.0, (140.0 - (ri * 3.5))))
                                        p.setStrokeWidth(max(1.0, ((1.2 + ((ri % 3.0) * 0.45)) * (w / 480.0))))
                                        cv.drawArc(BgRect((cx4 - rr), (cy4 - rr), (cx4 + rr), (cy4 + rr)), (88.0 + ((ri * 17.0) % 52.0)), (68.0 + ((ri * 23.0) % 64.0)), false, p)
                                        ri += 1.0
                                    }
                                }
                                p.setStyle(BgPaint.Style.FILL)
                                drawMountainRange(cv, w, h, (h * 0.88), (h * 0.08), "#143550", "#050E1A", 242.0, 142.0, true, "#5EEAD4")
                            } else {
                                if (truthy((v == 5.0))) {
                                    fillSkyGradient(cv, w, h, listOf("#0A2038", "#163B5E", "#0B1E33"), listOf(0.0, 0.46, 1.0))
                                    drawGlow(cv, (w * 0.50), (h * 0.08), (w * 0.92), (h * 0.34), "#38BDF8", 132.0)
                                    drawGodRays(cv, w, h, (w * 0.50), ((-h) * 0.04), 90.0, 5.0, 58.0, (h * 0.65), (w * 0.10), "#BAE6FD", 52.0, 155.0)
                                    drawCloudSea(cv, w, h, (h * 0.77), "#7DD3FC", "#0F2942", 95.0, 151.0)
                                    drawCloudSea(cv, w, h, (h * 0.87), "#38BDF8", "#0A1E33", 118.0, 152.0)
                                    drawCloudSea(cv, w, h, (h * 0.95), "#E0F2FE", "#1D4ED8", 125.0, 154.0)
                                    drawStarField(cv, w, h, 52.0, 153.0, "#E0F2FE", "#93C5FD", 195.0, 0.52)
                                } else {
                                    if (truthy((v == 6.0))) {
                                        fillSkyGradient(cv, w, h, listOf("#041526", "#0D2D49", "#051424"), listOf(0.0, 0.50, 1.0))
                                        drawGlow(cv, (w * 0.50), (h * 0.24), (w * 0.74), (h * 0.36), "#22D3EE", 136.0)
                                        drawGodRays(cv, w, h, (w * 0.50), (h * 0.14), 92.0, 6.0, 44.0, (h * 0.80), (w * 0.08), "#67E8F9", 62.0, 161.0)
                                        var arch = BgPath()
                                        arch.moveTo(0.0, 0.0)
                                        arch.lineTo(w, 0.0)
                                        arch.lineTo(w, (h * 0.42))
                                        arch.cubicTo((w * 0.88), (h * 0.16), (w * 0.74), (h * 0.08), (w * 0.50), (h * 0.07))
                                        arch.cubicTo((w * 0.26), (h * 0.08), (w * 0.12), (h * 0.16), 0.0, (h * 0.42))
                                        arch.close()
                                        p.setShader(makeLinear(0.0, 0.0, 0.0, (h * 0.42), listOf("#04101E", "#123C5C"), listOf(242.0, 195.0), listOf(0.0, 1.0)))
                                        cv.drawPath(arch, p)
                                        p.setShader(null)
                                        drawWaterSurface(cv, w, h, (h * 0.83), "#0A2B45", "#04101E", "#67E8F9", 232.0, 162.0)
                                    } else {
                                        fillSkyGradient(cv, w, h, listOf("#051324", "#0C253D", "#061424"), listOf(0.0, 0.52, 1.0))
                                        drawAuroraCurtain(cv, w, h, (h * 0.25), (h * 0.048), (h * 0.16), "#2DD4BF", "#60A5FA", 155.0, 171.0)
                                        drawStarField(cv, w, h, 78.0, 172.0, "#E0F2FE", "#93C5FD", 215.0, 0.68)
                                        var lx = (w * 0.80)
                                        var ly = (h * 0.74)
                                        drawGodRays(cv, w, h, lx, (ly - (h * 0.065)), 194.0, 2.0, 10.0, (w * 0.82), (h * 0.036), "#FEF08A", 92.0, 173.0)
                                        drawGlow(cv, lx, (ly - (h * 0.065)), (w * 0.12), (w * 0.12), "#FEF08A", 145.0)
                                        var tower = BgPath()
                                        tower.moveTo((lx - (w * 0.014)), (ly - (h * 0.06)))
                                        tower.lineTo((lx + (w * 0.014)), (ly - (h * 0.06)))
                                        tower.lineTo((lx + (w * 0.024)), (ly + (h * 0.04)))
                                        tower.lineTo((lx - (w * 0.024)), (ly + (h * 0.04)))
                                        tower.close()
                                        setHex(p, "#071728", 242.0)
                                        cv.drawPath(tower, p)
                                        setHex(p, "#FEF9C3", 245.0)
                                        cv.drawCircle(lx, (ly - (h * 0.064)), (w * 0.012), p)
                                        drawMountainRange(cv, w, h, (h * 0.78), (h * 0.07), "#11304B", "#061424", 238.0, 174.0, true, "#5EEAD4")
                                        drawWaterSurface(cv, w, h, (h * 0.79), "#0A233A", "#040E1A", "#7DD3FC", 238.0, 175.0)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            applyCraftFinish(cv, w, h, "dark", (190.0 + v))
        } else {
            if (truthy((themeKey == "oled"))) {
                if (truthy((v == 0.0))) {
                    fillSkyGradient(cv, w, h, listOf("#070210", "#110522", "#030108"), listOf(0.0, 0.50, 1.0))
                    drawAuroraCurtain(cv, w, h, (h * 0.25), (h * 0.052), (h * 0.16), "#EC4899", "#8B5CF6", 185.0, 201.0)
                    drawAuroraCurtain(cv, w, h, (h * 0.82), (h * 0.046), (h * 0.14), "#22D3EE", "#C084FC", 160.0, 202.0)
                    drawStarField(cv, w, h, 68.0, 203.0, "#FCE7F3", "#A5F3FC", 210.0, 0.90)
                } else {
                    if (truthy((v == 1.0))) {
                        fillSkyGradient(cv, w, h, listOf("#080210", "#160524", "#04010A"), listOf(0.0, 0.50, 1.0))
                        drawGlow(cv, (w * 0.22), (h * 0.18), (w * 0.76), (h * 0.36), "#EC4899", 148.0)
                        drawGlow(cv, (w * 0.80), (h * 0.78), (w * 0.72), (h * 0.36), "#7C3AED", 142.0)
                        drawGlow(cv, (w * 0.50), (h * 0.46), (w * 0.56), (h * 0.26), "#F472B6", 88.0)
                        drawStarField(cv, w, h, 140.0, 211.0, "#FCE7F3", "#DDD6FE", 238.0, 0.96)
                    } else {
                        if (truthy((v == 2.0))) {
                            fillSkyGradient(cv, w, h, listOf("#06030C", "#0F071A", "#030107"), listOf(0.0, 0.50, 1.0))
                            drawGlow(cv, (w * 0.84), (h * 0.14), (w * 0.56), (h * 0.28), "#FF6FB5", 125.0)
                            drawGlow(cv, (w * 0.16), (h * 0.86), (w * 0.56), (h * 0.28), "#22D3EE", 118.0)
                            p.setStyle(BgPaint.Style.STROKE)
                            p.setStrokeCap(BgPaint.Cap.ROUND)
                            var prismCols = listOf("#FF6FB5", "#C084FC", "#22D3EE", "#FBBF24")
                            run {
                                var pi = 0.0
                                while (truthy((pi < 4.0))) {
                                    setHex(p, prismCols[(pi).toInt()], 160.0)
                                    p.setStrokeWidth(max(2.6, (w * 0.0085)))
                                    cv.drawLine(((w * 0.50) + (pi * (w * 0.032))), 0.0, w, ((h * 0.34) + (pi * (h * 0.028))), p)
                                    cv.drawLine(0.0, ((h * 0.66) + (pi * (h * 0.028))), ((w * 0.50) + (pi * (w * 0.032))), h, p)
                                    pi += 1.0
                                }
                            }
                            p.setStyle(BgPaint.Style.FILL)
                            drawStarField(cv, w, h, 46.0, 221.0, "#FEF08A", "#FBCFE8", 185.0, 0.94)
                        } else {
                            if (truthy((v == 3.0))) {
                                fillSkyGradient(cv, w, h, listOf("#06020E", "#120624", "#040109"), listOf(0.0, 0.50, 1.0))
                                var rng3 = seededRng(231.0)
                                var bokehCols = listOf("#FF6FB5", "#8B5CF6", "#22D3EE", "#F472B6", "#FBBF24")
                                run {
                                    var bi = 0.0
                                    while (truthy((bi < 26.0))) {
                                        var bx = (rng3() * w)
                                        var by = (rng3() * h)
                                        var br = (w * (0.055 + (rng3() * 0.12)))
                                        drawGlow(cv, bx, by, br, br, bokehCols[((bi % bokehCols.size.toDouble())).toInt()], 112.0, 0.65)
                                        bi += 1.0
                                    }
                                }
                                p.setStyle(BgPaint.Style.STROKE)
                                p.setStrokeWidth(max(0.8, (w * 0.002)))
                                run {
                                    var rd = 0.0
                                    while (truthy((rd < 22.0))) {
                                        var rx = (rng3() * w)
                                        var ry = ((rng3() * h) * 0.85)
                                        var rl = (h * (0.03 + (rng3() * 0.06)))
                                        setHex(p, "#FFFFFF", jsRound((22.0 + (rng3() * 32.0))))
                                        cv.drawLine(rx, ry, rx, (ry + rl), p)
                                        rd += 1.0
                                    }
                                }
                                p.setStyle(BgPaint.Style.FILL)
                            } else {
                                if (truthy((v == 4.0))) {
                                    fillSkyGradient(cv, w, h, listOf("#04010C", "#0E0522", "#020107"), listOf(0.0, 0.50, 1.0))
                                    drawGlow(cv, (w * 0.50), (h * 0.18), (w * 0.68), (h * 0.26), "#A855F7", 120.0)
                                    p.setStyle(BgPaint.Style.STROKE)
                                    run {
                                        var oi = 1.0
                                        while (truthy((oi <= 10.0))) {
                                            setHex(p, (if (truthy(((oi % 2.0) == 0.0))) "#FF6FB5" else "#38BDF8"), max(38.0, (130.0 - (oi * 8.0))))
                                            p.setStrokeWidth(max(1.2, (w * 0.0036)))
                                            cv.drawOval(BgRect(((w * 0.5) - ((w * 0.105) * oi)), ((h * 0.18) - ((h * 0.036) * oi)), ((w * 0.5) + ((w * 0.105) * oi)), ((h * 0.18) + ((h * 0.036) * oi))), p)
                                            oi += 1.0
                                        }
                                    }
                                    p.setStyle(BgPaint.Style.FILL)
                                    drawStarField(cv, w, h, 88.0, 241.0, "#F5D0FE", "#BAE6FD", 222.0, 0.94)
                                } else {
                                    if (truthy((v == 5.0))) {
                                        fillSkyGradient(cv, w, h, listOf("#090316", "#18082E", "#06020F"), listOf(0.0, 0.50, 1.0))
                                        drawGlow(cv, (w * 0.50), (h * 0.10), (w * 0.90), (h * 0.34), "#A855F7", 142.0)
                                        drawGlow(cv, (w * 0.50), (h * 0.90), (w * 0.90), (h * 0.32), "#EC4899", 128.0)
                                        drawCloudSea(cv, w, h, (h * 0.83), "#C084FC", "#4C1D95", 102.0, 251.0)
                                        drawCloudSea(cv, w, h, (h * 0.92), "#F472B6", "#701A75", 92.0, 252.0)
                                    } else {
                                        if (truthy((v == 6.0))) {
                                            fillSkyGradient(cv, w, h, listOf("#05020D", "#120624", "#04010A"), listOf(0.0, 0.50, 1.0))
                                            drawGodRays(cv, w, h, (w * 0.50), (h * 0.15), 90.0, 5.0, 46.0, (h * 0.78), (w * 0.08), "#EC4899", 62.0, 261.0)
                                            drawCathedralRose(cv, (w * 0.50), (h * 0.18), (w * 0.40), "#F472B6", "#A855F7", "#22D3EE", 105.0)
                                            drawWaterSurface(cv, w, h, (h * 0.84), "#150728", "#05010B", "#FF6FB5", 228.0, 262.0)
                                        } else {
                                            fillSkyGradient(cv, w, h, listOf("#07050A", "#120D18", "#050307"), listOf(0.0, 0.50, 1.0))
                                            drawGlow(cv, (w * 0.22), (h * 0.20), (w * 0.58), (h * 0.30), "#F59E0B", 78.0)
                                            drawGlow(cv, (w * 0.80), (h * 0.82), (w * 0.60), (h * 0.30), "#EC4899", 88.0)
                                            var rng7 = seededRng(271.0)
                                            p.setStyle(BgPaint.Style.STROKE)
                                            p.setStrokeCap(BgPaint.Cap.ROUND)
                                            run {
                                                var vi = 0.0
                                                while (truthy((vi < 6.0))) {
                                                    var vp = BgPath()
                                                    var sx = ((rng7() * w) * 0.3)
                                                    var sy = (h * (0.08 + (vi * 0.16)))
                                                    vp.moveTo(sx, sy)
                                                    run {
                                                        var st = 1.0
                                                        while (truthy((st <= 6.0))) {
                                                            sx += (w * (0.14 + (rng7() * 0.08)))
                                                            sy += (((rng7() - 0.48) * h) * 0.12)
                                                            vp.lineTo(sx, sy)
                                                            st += 1.0
                                                        }
                                                    }
                                                    p.setStrokeWidth(max(2.6, (w * 0.008)))
                                                    setHex(p, (if (truthy(((vi % 2.0) == 0.0))) "#F59E0B" else "#EC4899"), 46.0)
                                                    cv.drawPath(vp, p)
                                                    p.setStrokeWidth(max(1.1, (w * 0.003)))
                                                    setHex(p, (if (truthy(((vi % 2.0) == 0.0))) "#FDE68A" else "#FBCFE8"), 168.0)
                                                    cv.drawPath(vp, p)
                                                    vi += 1.0
                                                }
                                            }
                                            p.setStyle(BgPaint.Style.FILL)
                                            drawStarField(cv, w, h, 44.0, 272.0, "#FDE68A", "#FBCFE8", 175.0, 0.94)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                applyCraftFinish(cv, w, h, "dark", (290.0 + v))
            } else {
                if (truthy((themeKey == "paper"))) {
                    fillSkyGradient(cv, w, h, listOf("#FBF4E7", "#F3E7D1", "#E7D5B6"), listOf(0.0, 0.54, 1.0))
                    if (truthy((v == 0.0))) {
                        drawGlow(cv, (w * 0.78), (h * 0.14), (w * 0.36), (w * 0.36), "#E07A48", 95.0)
                        setHex(p, "#D25634", 155.0)
                        cv.drawCircle((w * 0.78), (h * 0.14), (w * 0.066), p)
                        drawMountainRange(cv, w, h, (h * 0.68), (h * 0.10), "#BBA88A", "#DFD2BC", 165.0, 301.0, false, "#F7EBD6", "#FBF4E7")
                        drawMountainRange(cv, w, h, (h * 0.77), (h * 0.08), "#938063", "#CBBAA0", 198.0, 302.0, false, "#EDE0C8", "#F3E7D1")
                        drawMountainRange(cv, w, h, (h * 0.85), (h * 0.06), "#695842", "#A99577", 225.0, 303.0, false, "#DECBA9")
                        drawWaterSurface(cv, w, h, (h * 0.87), "#E8DAC0", "#D6C3A3", "#FFF8EC", 215.0, 304.0)
                        drawLonelyBoat(cv, (w * 0.32), (h * 0.90), (w * 0.16), "#5C4B38", 185.0)
                    } else {
                        if (truthy((v == 1.0))) {
                            drawGlow(cv, (w * 0.18), (h * 0.16), (w * 0.64), (h * 0.30), "#E5A14B", 86.0)
                            drawGlow(cv, (w * 0.84), (h * 0.84), (w * 0.60), (h * 0.28), "#D48832", 78.0)
                            var rngP = seededRng(311.0)
                            run {
                                var gi = 0.0
                                while (truthy((gi < 98.0))) {
                                    var gx = (rngP() * w)
                                    var gy = (rngP() * h)
                                    var gs = ((1.8 + (rngP() * 6.2)) * (w / 460.0))
                                    setHex(p, (if (truthy(((gi % 2.0) == 0.0))) "#C98924" else "#E8B952"), jsRound((92.0 + (rngP() * 105.0))))
                                    cv.save()
                                    cv.rotate((rngP() * 90.0), gx, gy)
                                    cv.drawRect((gx - gs), (gy - (gs * 0.56)), (gx + gs), (gy + (gs * 0.56)), p)
                                    cv.restore()
                                    gi += 1.0
                                }
                            }
                            var sSz = (w * 0.068)
                            setHex(p, "#B83B28", 135.0)
                            cv.drawRoundRect(BgRect((w * 0.85), (h * 0.86), ((w * 0.85) + sSz), ((h * 0.86) + sSz)), (sSz * 0.15), (sSz * 0.15), p)
                            p.setStyle(BgPaint.Style.STROKE)
                            p.setStrokeWidth(max(1.2, (sSz * 0.08)))
                            setHex(p, "#FBF4E7", 190.0)
                            cv.drawRoundRect(BgRect(((w * 0.85) + (sSz * 0.16)), ((h * 0.86) + (sSz * 0.16)), ((w * 0.85) + (sSz * 0.84)), ((h * 0.86) + (sSz * 0.84))), (sSz * 0.08), (sSz * 0.08), p)
                            p.setStyle(BgPaint.Style.FILL)
                        } else {
                            if (truthy((v == 2.0))) {
                                drawGlow(cv, (w * 0.50), (h * 0.16), (w * 0.78), (h * 0.30), "#8FB2A7", 82.0)
                                drawGlow(cv, (w * 0.50), (h * 0.86), (w * 0.78), (h * 0.28), "#C9B08A", 84.0)
                                var rngC = seededRng(321.0)
                                p.setStyle(BgPaint.Style.STROKE)
                                p.setStrokeWidth(max(1.1, (w * 0.0026)))
                                setHex(p, "#998260", 118.0)
                                var nodes = mutableListOf<List<Double>>()
                                run {
                                    var ni = 0.0
                                    while (truthy((ni < 34.0))) {
                                        nodes.add(listOf((rngC() * w), (rngC() * h)))
                                        ni += 1.0
                                    }
                                }
                                run {
                                    var a = 0.0
                                    while (truthy((a < nodes.size.toDouble()))) {
                                        run {
                                            var b = (a + 1.0)
                                            while (truthy((b < nodes.size.toDouble()))) {
                                                var dx = (nodes[(a).toInt()][(0.0).toInt()] - nodes[(b).toInt()][(0.0).toInt()])
                                                var dy = (nodes[(a).toInt()][(1.0).toInt()] - nodes[(b).toInt()][(1.0).toInt()])
                                                if (truthy((((dx * dx) + (dy * dy)) < ((w * w) * 0.145)))) {
                                                    cv.drawLine(nodes[(a).toInt()][(0.0).toInt()], nodes[(a).toInt()][(1.0).toInt()], nodes[(b).toInt()][(0.0).toInt()], nodes[(b).toInt()][(1.0).toInt()], p)
                                                }
                                                b += 1.0
                                            }
                                        }
                                        a += 1.0
                                    }
                                }
                                p.setStyle(BgPaint.Style.FILL)
                            } else {
                                if (truthy((v == 3.0))) {
                                    drawGlow(cv, (w * 0.82), (h * 0.16), (w * 0.54), (h * 0.28), "#88A684", 74.0)
                                    drawFineBamboo(cv, w, h, "#465843", 142.0, 331.0)
                                    drawMountainRange(cv, w, h, (h * 0.89), (h * 0.06), "#BDA98A", "#DFD2B8", 168.0, 332.0, false, "#F7EBD6")
                                } else {
                                    if (truthy((v == 4.0))) {
                                        drawGlow(cv, (w * 0.82), (h * 0.14), (w * 0.52), (h * 0.24), "#D45D3A", 78.0)
                                        drawGlow(cv, (w * 0.16), (h * 0.84), (w * 0.58), (h * 0.24), "#C29B66", 82.0)
                                        p.setStyle(BgPaint.Style.STROKE)
                                        p.setStrokeWidth(max(1.3, (w * 0.003)))
                                        run {
                                            var li = 0.0
                                            while (truthy((li < 5.0))) {
                                                var lp = BgPath()
                                                run {
                                                    var sx = 0.0
                                                    while (truthy((sx <= 28.0))) {
                                                        var u = (sx / 28.0)
                                                        var lx = (u * w)
                                                        var ly = (((h * 0.80) + ((li - 2.0) * (h * 0.013))) + (sin((((u * PI) * 2.2) + (li * 0.14))) * (h * 0.028)))
                                                        if (truthy((sx == 0.0))) {
                                                            lp.moveTo(lx, ly)
                                                        } else {
                                                            lp.lineTo(lx, ly)
                                                        }
                                                        sx += 1.0
                                                    }
                                                }
                                                setHex(p, "#7A6243", 118.0)
                                                cv.drawPath(lp, p)
                                                li += 1.0
                                            }
                                        }
                                        p.setStyle(BgPaint.Style.FILL)
                                    } else {
                                        if (truthy((v == 5.0))) {
                                            drawGlow(cv, (w * 0.50), (h * 0.12), (w * 0.90), (h * 0.30), "#E07A48", 104.0)
                                            drawCloudSea(cv, w, h, (h * 0.22), "#F5CBA7", "#D98850", 78.0, 353.0)
                                            drawMountainRange(cv, w, h, (h * 0.78), (h * 0.07), "#A88868", "#D4B898", 180.0, 354.0, false, "#FCE8D5")
                                            drawWaterSurface(cv, w, h, (h * 0.80), "#E3C19C", "#CBA378", "#FFF2DF", 225.0, 355.0)
                                            drawGlow(cv, (w * 0.50), (h * 0.86), (w * 0.55), (h * 0.10), "#E07A48", 92.0)
                                        } else {
                                            if (truthy((v == 6.0))) {
                                                drawGlow(cv, (w * 0.72), (h * 0.16), (w * 0.62), (h * 0.28), "#F2C6B8", 74.0)
                                                drawPlumBranch(cv, w, h, "#4A3C31", "#C84B31", "#F5D061", 195.0, 361.0)
                                                drawMountainRange(cv, w, h, (h * 0.88), (h * 0.07), "#C8B9A2", "#E6DBC8", 172.0, 362.0, false, "#FFFFFF")
                                            } else {
                                                drawGlow(cv, (w * 0.26), (h * 0.14), (w * 0.60), (h * 0.26), "#8FA89F", 72.0)
                                                drawMountainRange(cv, w, h, (h * 0.74), (h * 0.08), "#7D918A", "#C4CFC8", 168.0, 371.0, false, "#F3EFE6", "#F7F0E4")
                                                drawWaterSurface(cv, w, h, (h * 0.77), "#D9D6C9", "#C5C0B0", "#FFFFFF", 220.0, 372.0)
                                                drawLonelyBoat(cv, (w * 0.68), (h * 0.85), (w * 0.22), "#3E4A47", 195.0)
                                                p.setStyle(BgPaint.Style.STROKE)
                                                p.setStrokeWidth(max(0.7, (w * 0.0018)))
                                                var rngR = seededRng(373.0)
                                                run {
                                                    var r7 = 0.0
                                                    while (truthy((r7 < 36.0))) {
                                                        var rx7 = (rngR() * w)
                                                        var ry7 = ((rngR() * h) * 0.80)
                                                        var rl7 = (h * (0.04 + (rngR() * 0.06)))
                                                        setHex(p, "#6F7F7A", jsRound((28.0 + (rngR() * 34.0))))
                                                        cv.drawLine(rx7, ry7, (rx7 - (rl7 * 0.18)), (ry7 + rl7), p)
                                                        r7 += 1.0
                                                    }
                                                }
                                                p.setStyle(BgPaint.Style.FILL)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    applyCraftFinish(cv, w, h, "paper", (390.0 + v))
                } else {
                    if (truthy((themeKey == "white"))) {
                        fillSkyGradient(cv, w, h, listOf("#F4F8FF", "#E9F1FE", "#DCE8FA"), listOf(0.0, 0.52, 1.0))
                        if (truthy((v == 0.0))) {
                            drawGlow(cv, (w * 0.78), (h * 0.14), (w * 0.68), (h * 0.30), "#60A5FA", 118.0)
                            drawGodRays(cv, w, h, (w * 0.78), (h * 0.06), 118.0, 4.0, 34.0, (h * 0.68), (w * 0.09), "#FFFFFF", 82.0, 404.0)
                            drawCloudSea(cv, w, h, (h * 0.78), "#FFFFFF", "#BFDBFE", 225.0, 401.0)
                            drawCloudSea(cv, w, h, (h * 0.88), "#FFFFFF", "#93C5FD", 232.0, 402.0)
                        } else {
                            if (truthy((v == 1.0))) {
                                drawGlow(cv, (w * 0.16), (h * 0.16), (w * 0.68), (h * 0.32), "#60A5FA", 122.0)
                                drawGlow(cv, (w * 0.86), (h * 0.22), (w * 0.62), (h * 0.30), "#A78BFA", 115.0)
                                drawGlow(cv, (w * 0.22), (h * 0.86), (w * 0.66), (h * 0.30), "#5EEAD4", 112.0)
                                drawGlow(cv, (w * 0.84), (h * 0.84), (w * 0.62), (h * 0.28), "#F472B6", 88.0)
                            } else {
                                if (truthy((v == 2.0))) {
                                    drawAuroraCurtain(cv, w, h, (h * 0.24), (h * 0.048), (h * 0.15), "#3B82F6", "#A78BFA", 108.0, 421.0)
                                    drawAuroraCurtain(cv, w, h, (h * 0.88), (h * 0.042), (h * 0.13), "#06B6D4", "#C084FC", 98.0, 422.0)
                                } else {
                                    if (truthy((v == 3.0))) {
                                        drawGlow(cv, (w * 0.50), (h * 0.12), (w * 0.86), (h * 0.28), "#93C5FD", 122.0)
                                        drawMountainRange(cv, w, h, (h * 0.76), (h * 0.10), "#9BB8E3", "#C7D9F3", 188.0, 431.0, true, "#FFFFFF", "#EFF6FF")
                                        drawMountainRange(cv, w, h, (h * 0.86), (h * 0.075), "#789CD2", "#B2C8EC", 212.0, 432.0, true, "#FFFFFF")
                                    } else {
                                        if (truthy((v == 4.0))) {
                                            drawGlow(cv, (w * 0.50), (h * 0.16), (w * 0.78), (h * 0.30), "#93C5FD", 112.0)
                                            drawGodRays(cv, w, h, (w * 0.50), (h * 0.14), 90.0, 5.0, 44.0, (h * 0.68), (w * 0.09), "#FFFFFF", 78.0, 441.0)
                                            drawCathedralRose(cv, (w * 0.50), (h * 0.18), (w * 0.42), "#6366F1", "#93C5FD", "#C4B5FD", 86.0)
                                            drawCathedralRose(cv, (w * 0.50), (h * 0.90), (w * 0.44), "#3B82F6", "#A5F3FC", "#A5B4FC", 64.0)
                                        } else {
                                            if (truthy((v == 5.0))) {
                                                drawGlow(cv, (w * 0.22), (h * 0.16), (w * 0.65), (h * 0.28), "#60A5FA", 98.0)
                                                p.setStyle(BgPaint.Style.STROKE)
                                                run {
                                                    var wi = 0.0
                                                    while (truthy((wi < 8.0))) {
                                                        var wp = BgPath()
                                                        run {
                                                            var s = 0.0
                                                            while (truthy((s <= 28.0))) {
                                                                var u = (s / 28.0)
                                                                var wx = (u * w)
                                                                var wy = ((h * (0.09 + (wi * 0.025))) + ((sin((((u * PI) * 1.9) + (wi * 0.22))) * h) * 0.05))
                                                                if (truthy((s == 0.0))) {
                                                                    wp.moveTo(wx, wy)
                                                                } else {
                                                                    wp.lineTo(wx, wy)
                                                                }
                                                                s += 1.0
                                                            }
                                                        }
                                                        setHex(p, (if (truthy(((wi % 2.0) == 0.0))) "#3B82F6" else "#8B5CF6"), 94.0)
                                                        p.setStrokeWidth(max(1.8, (w * 0.0046)))
                                                        cv.drawPath(wp, p)
                                                        wi += 1.0
                                                    }
                                                }
                                                p.setStyle(BgPaint.Style.FILL)
                                                drawCloudSea(cv, w, h, (h * 0.88), "#FFFFFF", "#BFDBFE", 222.0, 451.0)
                                            } else {
                                                if (truthy((v == 6.0))) {
                                                    fillSkyGradient(cv, w, h, listOf("#EBF5FF", "#F5FAFF", "#DCEEFF"), listOf(0.0, 0.50, 1.0))
                                                    drawGlow(cv, (w * 0.50), (h * 0.22), (w * 0.78), (h * 0.26), "#38BDF8", 92.0)
                                                    drawCloudSea(cv, w, h, (h * 0.26), "#FFFFFF", "#BAE6FD", 175.0, 461.0)
                                                    drawWaterSurface(cv, w, h, (h * 0.74), "#A7D8F5", "#7ABCE8", "#FFFFFF", 215.0, 462.0)
                                                } else {
                                                    drawGlow(cv, (w * 0.24), (h * 0.16), (w * 0.62), (h * 0.28), "#38BDF8", 96.0)
                                                    drawGlow(cv, (w * 0.80), (h * 0.84), (w * 0.60), (h * 0.28), "#818CF8", 92.0)
                                                    var rngD = seededRng(471.0)
                                                    run {
                                                        var di = 0.0
                                                        while (truthy((di < 18.0))) {
                                                            var dx7 = (rngD() * w)
                                                            var dy7 = (rngD() * h)
                                                            var dr7 = (w * (0.035 + (rngD() * 0.075)))
                                                            drawGlow(cv, dx7, dy7, dr7, dr7, "#FFFFFF", 145.0, 0.62)
                                                            p.setStyle(BgPaint.Style.STROKE)
                                                            p.setStrokeWidth(max(1.0, (dr7 * 0.06)))
                                                            setHex(p, "#93C5FD", 76.0)
                                                            cv.drawCircle(dx7, dy7, (dr7 * 0.82), p)
                                                            p.setStyle(BgPaint.Style.FILL)
                                                            di += 1.0
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        applyCraftFinish(cv, w, h, "light", (490.0 + v))
                    } else {
                        if (truthy((themeKey == "forest"))) {
                            fillSkyGradient(cv, w, h, listOf("#05191B", "#0A2829", "#041214"), listOf(0.0, 0.50, 1.0))
                            if (truthy((v == 0.0))) {
                                drawGlow(cv, (w * 0.24), (h * 0.12), (w * 0.74), (h * 0.34), "#34D399", 125.0)
                                drawGodRays(cv, w, h, (w * 0.18), ((-h) * 0.04), 62.0, 5.0, 34.0, (h * 0.82), (w * 0.09), "#A7F3D0", 62.0, 503.0)
                                drawPineForest(cv, w, h, (h * 0.80), "#0E3934", 195.0, 501.0)
                                drawPineForest(cv, w, h, (h * 0.88), "#05191A", 242.0, 504.0)
                                drawCloudSea(cv, w, h, (h * 0.90), "#5EEAA8", "#06201E", 82.0, 502.0)
                            } else {
                                if (truthy((v == 1.0))) {
                                    drawGlow(cv, (w * 0.78), (h * 0.14), (w * 0.50), (w * 0.50), "#6EE7B7", 122.0)
                                    setHex(p, "#ECFDF5", 238.0)
                                    cv.drawCircle((w * 0.78), (h * 0.14), (w * 0.064), p)
                                    drawStarField(cv, w, h, 78.0, 511.0, "#D1FAE5", "#A7F3D0", 210.0, 0.62)
                                    drawPineForest(cv, w, h, (h * 0.78), "#113F3A", 198.0, 512.0)
                                    drawWaterSurface(cv, w, h, (h * 0.82), "#092926", "#041214", "#6EE7B7", 235.0, 514.0)
                                    drawGlow(cv, (w * 0.78), (h * 0.88), (w * 0.32), (h * 0.08), "#A7F3D0", 96.0)
                                } else {
                                    if (truthy((v == 2.0))) {
                                        drawGlow(cv, (w * 0.18), (h * 0.82), (w * 0.68), (h * 0.32), "#10B981", 122.0)
                                        drawGlow(cv, (w * 0.82), (h * 0.18), (w * 0.62), (h * 0.28), "#2DD4BF", 108.0)
                                        drawStarField(cv, w, h, 88.0, 521.0, "#FEF08A", "#A7F3D0", 235.0, 0.94)
                                        drawWaterSurface(cv, w, h, (h * 0.84), "#082927", "#041314", "#FEF08A", 220.0, 522.0)
                                    } else {
                                        if (truthy((v == 3.0))) {
                                            drawAuroraCurtain(cv, w, h, (h * 0.26), (h * 0.05), (h * 0.17), "#34D399", "#2DD4BF", 168.0, 531.0)
                                            drawAuroraCurtain(cv, w, h, (h * 0.35), (h * 0.042), (h * 0.13), "#A7F3D0", "#38BDF8", 118.0, 533.0)
                                            drawMountainRange(cv, w, h, (h * 0.77), (h * 0.09), "#11423E", "#061A1C", 225.0, 532.0, true, "#6EE7B7")
                                            drawWaterSurface(cv, w, h, (h * 0.79), "#092B29", "#041315", "#5EEAA8", 238.0, 534.0)
                                            drawGlow(cv, (w * 0.50), (h * 0.88), (w * 0.70), (h * 0.10), "#34D399", 98.0)
                                        } else {
                                            if (truthy((v == 4.0))) {
                                                drawGlow(cv, (w * 0.80), (h * 0.16), (w * 0.64), (h * 0.30), "#10B981", 108.0)
                                                drawFineBamboo(cv, w, h, "#34D399", 128.0, 541.0)
                                                drawCloudSea(cv, w, h, (h * 0.86), "#2DD4BF", "#062120", 92.0, 542.0)
                                            } else {
                                                if (truthy((v == 5.0))) {
                                                    drawStarField(cv, w, h, 140.0, 551.0, "#A7F3D0", "#FEF08A", 230.0, 0.90)
                                                    drawGlow(cv, (w * 0.50), (h * 0.16), (w * 0.78), (h * 0.28), "#10B981", 112.0)
                                                    drawPineForest(cv, w, h, (h * 0.88), "#041214", 242.0, 552.0)
                                                } else {
                                                    if (truthy((v == 6.0))) {
                                                        drawGlow(cv, (w * 0.50), (h * 0.20), (w * 0.70), (h * 0.30), "#2DD4BF", 108.0)
                                                        drawMountainRange(cv, w, h, (h * 0.64), (h * 0.10), "#113F3A", "#06191B", 232.0, 561.0, true, "#5EEAA8")
                                                        var wf = BgPaint(BgPaint.ANTI_ALIAS_FLAG)
                                                        wf.setShader(makeLinear(0.0, (h * 0.56), 0.0, (h * 0.86), listOf("#A7F3D0", "#FFFFFF", "#5EEAA8"), listOf(0.0, 148.0, 22.0), listOf(0.0, 0.45, 1.0)))
                                                        wf.setMaskFilter(BgBlur(max(4.0, (w * 0.015)), BgBlur.Blur.NORMAL))
                                                        cv.drawRect((w * 0.43), (h * 0.56), (w * 0.57), (h * 0.86), wf)
                                                        drawCloudSea(cv, w, h, (h * 0.84), "#A7F3D0", "#0C3330", 125.0, 562.0)
                                                        drawWaterSurface(cv, w, h, (h * 0.85), "#0B3330", "#041416", "#A7F3D0", 235.0, 563.0)
                                                    } else {
                                                        drawGlow(cv, (w * 0.32), (h * 0.16), (w * 0.72), (h * 0.30), "#6EE7B7", 112.0)
                                                        drawWaterSurface(cv, w, h, (h * 0.76), "#0B302D", "#041416", "#A7F3D0", 232.0, 571.0)
                                                        p.setStyle(BgPaint.Style.STROKE)
                                                        p.setStrokeCap(BgPaint.Cap.ROUND)
                                                        var rngR7 = seededRng(572.0)
                                                        run {
                                                            var r8 = 0.0
                                                            while (truthy((r8 < 26.0))) {
                                                                var rx8 = (rngR7() * w)
                                                                var rh8 = (h * (0.10 + (rngR7() * 0.14)))
                                                                var bend = (((rngR7() - 0.3) * w) * 0.06)
                                                                var rp8 = BgPath()
                                                                rp8.moveTo(rx8, h)
                                                                rp8.quadTo((rx8 + (bend * 0.4)), (h - (rh8 * 0.55)), (rx8 + bend), (h - rh8))
                                                                p.setStrokeWidth(max(1.2, (w * 0.0032)))
                                                                setHex(p, "#031011", 235.0)
                                                                cv.drawPath(rp8, p)
                                                                r8 += 1.0
                                                            }
                                                        }
                                                        p.setStyle(BgPaint.Style.FILL)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            applyCraftFinish(cv, w, h, "dark", (590.0 + v))
                        } else {
                            fillSkyGradient(cv, w, h, listOf("#28160D", "#1E110A", "#130A06"), listOf(0.0, 0.50, 1.0))
                            if (truthy((v == 0.0))) {
                                drawGlow(cv, (w * 0.50), (h * 0.16), (w * 0.86), (h * 0.34), "#F59E0B", 145.0)
                                setHex(p, "#FDE68A", 215.0)
                                cv.drawCircle((w * 0.50), (h * 0.16), (w * 0.072), p)
                                drawWaterSurface(cv, w, h, (h * 0.76), "#3D1D0D", "#160A05", "#FCD34D", 238.0, 601.0)
                                drawGlow(cv, (w * 0.50), (h * 0.84), (w * 0.62), (h * 0.14), "#F59E0B", 132.0)
                            } else {
                                if (truthy((v == 1.0))) {
                                    drawGlow(cv, (w * 0.50), (h * 0.16), (w * 0.80), (h * 0.32), "#F59E0B", 132.0)
                                    drawGodRays(cv, w, h, (w * 0.50), (h * 0.14), 90.0, 5.0, 44.0, (h * 0.72), (w * 0.09), "#FDE68A", 56.0, 611.0)
                                    drawCathedralRose(cv, (w * 0.50), (h * 0.18), (w * 0.42), "#FBBF24", "#F59E0B", "#EA580C", 96.0)
                                    drawGlow(cv, (w * 0.50), (h * 0.90), (w * 0.78), (h * 0.28), "#EA580C", 122.0)
                                } else {
                                    if (truthy((v == 2.0))) {
                                        drawGlow(cv, (w * 0.16), (h * 0.16), (w * 0.64), (h * 0.30), "#F59E0B", 118.0)
                                        drawGlow(cv, (w * 0.84), (h * 0.84), (w * 0.58), (h * 0.28), "#D97706", 110.0)
                                        p.setStyle(BgPaint.Style.STROKE)
                                        var vcx = (w * 0.86)
                                        var vcy = (h * 0.86)
                                        run {
                                            var gi2 = 1.0
                                            while (truthy((gi2 <= 22.0))) {
                                                setHex(p, (if (truthy(((gi2 % 3.0) == 0.0))) "#FBBF24" else "#B45309"), 78.0)
                                                p.setStrokeWidth(max(1.1, (w * 0.003)))
                                                cv.drawCircle(vcx, vcy, ((w * 0.055) * gi2), p)
                                                gi2 += 1.0
                                            }
                                        }
                                        p.setStyle(BgPaint.Style.FILL)
                                    } else {
                                        if (truthy((v == 3.0))) {
                                            drawGlow(cv, (w * 0.20), (h * 0.15), (w * 0.70), (h * 0.32), "#EA580C", 128.0)
                                            drawGodRays(cv, w, h, (w * 0.18), (h * 0.04), 60.0, 4.0, 32.0, (h * 0.74), (w * 0.09), "#FCD34D", 54.0, 633.0)
                                            drawMountainRange(cv, w, h, (h * 0.78), (h * 0.10), "#75381C", "#28130A", 208.0, 631.0, false, "#F59E0B", "#EA580C")
                                            drawMountainRange(cv, w, h, (h * 0.88), (h * 0.07), "#4D2311", "#170B06", 238.0, 632.0, false, "#FBBF24")
                                        } else {
                                            if (truthy((v == 4.0))) {
                                                drawGlow(cv, (w * 0.50), (h * 0.90), (w * 0.90), (h * 0.38), "#EA580C", 155.0)
                                                drawGlow(cv, (w * 0.50), (h * 0.95), (w * 0.58), (h * 0.24), "#FBBF24", 142.0)
                                                drawStarField(cv, w, h, 76.0, 641.0, "#FDE68A", "#FDBA74", 220.0, 0.95)
                                            } else {
                                                if (truthy((v == 5.0))) {
                                                    drawGlow(cv, (w * 0.24), (h * 0.16), (w * 0.58), (h * 0.26), "#F59E0B", 98.0)
                                                    drawStarField(cv, w, h, 118.0, 651.0, "#FEF3C7", "#FDE68A", 228.0, 0.72)
                                                    drawMountainRange(cv, w, h, (h * 0.78), (h * 0.075), "#824D2A", "#2B170C", 205.0, 652.0, false, "#FCD34D")
                                                    drawMountainRange(cv, w, h, (h * 0.88), (h * 0.055), "#59331B", "#1B0E08", 238.0, 653.0, false, "#F59E0B")
                                                } else {
                                                    if (truthy((v == 6.0))) {
                                                        fillSkyGradient(cv, w, h, listOf("#381312", "#26120B", "#140A06"), listOf(0.0, 0.50, 1.0))
                                                        drawGlow(cv, (w * 0.50), (h * 0.14), (w * 0.92), (h * 0.34), "#F97316", 142.0)
                                                        drawCloudSea(cv, w, h, (h * 0.76), "#FDBA74", "#9A3412", 118.0, 661.0)
                                                        drawCloudSea(cv, w, h, (h * 0.87), "#FB923C", "#7C2D12", 132.0, 662.0)
                                                        drawCloudSea(cv, w, h, (h * 0.95), "#FDE68A", "#9A3412", 115.0, 663.0)
                                                    } else {
                                                        drawGlow(cv, (w * 0.74), (h * 0.16), (w * 0.74), (h * 0.32), "#F59E0B", 132.0)
                                                        drawStarField(cv, w, h, 52.0, 671.0, "#FEF08A", "#FDBA74", 195.0, 0.85)
                                                        drawMountainRange(cv, w, h, (h * 0.86), (h * 0.05), "#6E431E", "#24140A", 232.0, 672.0, false, "#FCD34D")
                                                        p.setStyle(BgPaint.Style.STROKE)
                                                        p.setStrokeCap(BgPaint.Cap.ROUND)
                                                        var rngW = seededRng(673.0)
                                                        run {
                                                            var wi7 = 0.0
                                                            while (truthy((wi7 < 32.0))) {
                                                                var wx7 = ((wi7 / 31.0) * w)
                                                                var wh7 = (h * (0.09 + (rngW() * 0.11)))
                                                                var sway = (w * (0.025 + (rngW() * 0.035)))
                                                                var wp7 = BgPath()
                                                                wp7.moveTo(wx7, h)
                                                                wp7.quadTo((wx7 + (sway * 0.5)), (h - (wh7 * 0.55)), (wx7 + sway), (h - wh7))
                                                                p.setStrokeWidth(max(1.3, (w * 0.0036)))
                                                                setHex(p, (if (truthy(((wi7 % 2.0) == 0.0))) "#F59E0B" else "#D97706"), jsRound((135.0 + (rngW() * 90.0))))
                                                                cv.drawPath(wp7, p)
                                                                wi7 += 1.0
                                                            }
                                                        }
                                                        p.setStyle(BgPaint.Style.FILL)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            applyCraftFinish(cv, w, h, "dark", (690.0 + v))
                        }
                    }
                }
            }
        }
    }
}
