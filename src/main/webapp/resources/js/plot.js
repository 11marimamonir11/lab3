"use strict";

const Lab3Plot = (() => {
    const SCALE = 30;
    const ORIGIN = 200;
    const ALLOWED_Y = [-5, -4, -3, -2, -1, 0, 1, 2, 3];
    const ALLOWED_R = [1, 1.5, 2, 2.5, 3];
    const SVG_NS = "http://www.w3.org/2000/svg";

    function toMath(svgX, svgY) {
        return { x: (svgX - ORIGIN) / SCALE, y: (ORIGIN - svgY) / SCALE };
    }

    function toSvg(x, y) {
        return { x: ORIGIN + x * SCALE, y: ORIGIN - y * SCALE };
    }

    function snapY(rawY) {
        return ALLOWED_Y.reduce((best, y) => (Math.abs(y - rawY) < Math.abs(best - rawY) ? y : best));
    }

    function roundX(x) {
        return Math.round(x * 1000) / 1000 + 0;
    }

    function clickToPoint(svgX, svgY, r) {
        if (!ALLOWED_R.includes(r)) {
            return { error: "Сначала выберите R: точка не отправлена." };
        }
        const raw = toMath(svgX, svgY);
        const x = roundX(raw.x);
        if (x < -3 || x > 3) {
            return { error: "X должен быть от -3 до 3 (внутри пунктирной рамки)." };
        }
        return { x, y: snapY(raw.y), rawY: raw.y };
    }

    function shapes(r) {
        const R = r * SCALE;
        const H = R / 2;
        return {
            circle: `M 0 0 L ${H} 0 A ${H} ${H} 0 0 0 0 ${-H} Z`,
            rectangle: { x: -H, y: 0, width: H, height: R },
            triangle: `M 0 0 L ${-H} 0 L 0 ${-H} Z`
        };
    }

    let lastMessage = "";

    function selectedR() {
        const scope = document.getElementById("pointForm") || document;
        const checked = scope.querySelector('input[type="radio"]:checked');
        const r = checked ? Number(checked.value) : NaN;
        return ALLOWED_R.includes(r) ? r : null;
    }

    function svgEl(name, attrs, text) {
        const el = document.createElementNS(SVG_NS, name);
        Object.entries(attrs).forEach(([k, v]) => el.setAttribute(k, v));
        if (text !== undefined) {
            el.textContent = text;
        }
        return el;
    }

    function drawArea(svg, r) {
        const s = shapes(r ?? 2);
        svg.classList.toggle("no-r", r === null);
        svg.querySelector(".circle").setAttribute("d", s.circle);
        svg.querySelector(".triangle").setAttribute("d", s.triangle);
        const rect = svg.querySelector(".rectangle");
        Object.entries(s.rectangle).forEach(([k, v]) => rect.setAttribute(k, v));
    }

    function drawTicks(svg, r) {
        const g = svg.querySelector(".ticks");
        g.replaceChildren();
        for (let i = -6; i <= 6; i++) {
            if (i !== 0) {
                const p = toSvg(i, i);
                g.append(svgEl("line", { x1: p.x, y1: 197, x2: p.x, y2: 203 }));
                g.append(svgEl("line", { x1: 197, y1: p.y, x2: 203, y2: p.y }));
            }
        }
        const labels = r === null
            ? []
            : [[-r, "-R"], [-r / 2, "-R/2"], [r / 2, "R/2"], [r, "R"]];
        labels.forEach(([v, name]) => {
            const p = toSvg(v, v);
            g.append(svgEl("text", { x: p.x - 8, y: 216 }, name));
            g.append(svgEl("text", { x: 206, y: p.y + 4 }, name));
        });
    }

    function showMessage(text) {
        lastMessage = text;
        const message = document.getElementById("plotMessage");
        if (message) {
            message.textContent = text;
        }
    }

    function drawPoints(svg) {
        const group = svg.querySelector(".points");
        const data = svg.parentElement.querySelector(".plot-points");
        group.replaceChildren();
        if (!data) {
            return;
        }
        data.querySelectorAll("span").forEach((item) => {
            const p = toSvg(Number(item.dataset.x), Number(item.dataset.y));
            const last = item.dataset.last === "true";
            const result = item.dataset.hit === "true" ? "hit" : "miss";
            group.append(svgEl("circle", {
                cx: p.x, cy: p.y, r: last ? 7 : 4, class: `point ${result}${last ? " last" : ""}`
            }));
        });
    }

    function draw() {
        showMessage(lastMessage);
        document.querySelectorAll("svg.plot").forEach((svg) => {
            const r = selectedR();
            drawArea(svg, r);
            drawTicks(svg, r);
            drawPoints(svg);
        });
    }

    function onPlotClick(event) {
        const svg = event.target instanceof Element ? event.target.closest("svg.plot") : null;
        if (!svg || !document.getElementById("pointForm")) {
            return;
        }
        const matrix = svg.getScreenCTM();
        if (!matrix) {
            return;
        }
        const p = new DOMPoint(event.clientX, event.clientY).matrixTransform(matrix.inverse());
        const point = clickToPoint(p.x, p.y, selectedR());
        if (point.error) {
            showMessage(point.error);
            return;
        }
        showMessage(point.y === Math.round(point.rawY * 1000) / 1000
            ? `Отправлено: X = ${point.x}, Y = ${point.y}.`
            : `Клик в Y = ${point.rawY.toFixed(2)}, отправлено ближайшее допустимое Y = ${point.y}.`);
        document.getElementById("pointForm:x").value = String(point.x);
        document.getElementById("pointForm:y:select").value = String(point.y);
        Lab3.submitFromGraph();
    }

    if (typeof document !== "undefined") {
        document.addEventListener("click", onPlotClick);
        document.addEventListener("change", (event) => {
            if (event.target.matches('input[type="radio"]')) {
                draw();
            }
        });
        document.addEventListener("DOMContentLoaded", () => {
            draw();
            if (window.faces) {
                faces.ajax.addOnEvent((data) => {
                    if (data.status === "success") {
                        draw();
                    }
                });
            }
        });
    }

    return { toMath, toSvg, snapY, roundX, clickToPoint, shapes, draw };
})();

if (typeof module !== "undefined") {
    module.exports = Lab3Plot;
}