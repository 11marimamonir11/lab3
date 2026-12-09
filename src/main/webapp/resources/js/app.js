"use strict";

const Lab3 = (() => {
    function meta(name) {
        return document.querySelector(`meta[name="${name}"]`).content;
    }

    function showError(text) {
        document.getElementById("clientError").textContent = text;
        return text === "";
    }

    function validateForm(form) {
        const xInput = document.getElementById("pointForm:x");
        const text = xInput.value.trim().replace(",", ".");
        const x = Number(text);
        if (!/^[-+]?\d+(\.\d+)?$/.test(text) || x < -3 || x > 3) {
            return showError("X должен быть числом от -3 до 3.");
        }
        xInput.value = text;
        if (document.getElementById("pointForm:y:select").value === "") {
            return showError("Выберите Y.");
        }
        if (!form.querySelector('input[name="pointForm:r"]:checked')) {
            return showError("Выберите R.");
        }
        return showError("");
    }

    function submitFromGraph() {
        document.getElementById("pointForm:checkButton").click();
    }

    function refresh() {
        if (typeof window.refreshHistory === "function") {
            window.refreshHistory();
        }
    }

    let batchKey = null;

    function newKey() {
        const bytes = crypto.getRandomValues(new Uint8Array(16));
        return Array.from(bytes, (b) => b.toString(16).padStart(2, "0")).join("");
    }

    async function uploadBatch() {
        const output = document.getElementById("batchResult");
        const file = document.getElementById("batchFile").files[0];
        if (!file) {
            output.textContent = "Сначала выберите JSON-файл.";
            return;
        }
        const body = await file.text();
        try {
            const points = JSON.parse(body).points;
            if (!Array.isArray(points) || points.length < 1 || points.length > 500) {
                output.textContent = "В файле должен быть массив \"points\" от 1 до 500 элементов.";
                return;
            }
        } catch {
            output.textContent = "Файл не является корректным JSON.";
            return;
        }
        batchKey = batchKey ?? newKey();
        const response = await fetch(`${meta("context-path")}/api/check`, {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                "X-CSRF-Token": meta("csrf-token"),
                "Idempotency-Key": batchKey
            },
            body
        });
        const answer = await response.json();
        if (!response.ok) {
            output.textContent = `Ошибка ${response.status}: ${answer.error}`;
            return;
        }
        const hits = answer.results.filter((r) => r.hit).length;
        const replay = response.headers.get("Idempotent-Replayed") ? " (уже было сохранено ранее)" : "";
        output.textContent = `Проверено точек: ${answer.count}, попаданий: ${hits}, промахов: ${answer.count - hits}${replay}.`;
        refresh();
    }

    let delay = 1000;
    let connectedBefore = false;

    function connect() {
        const protocol = location.protocol === "https:" ? "wss" : "ws";
        const socket = new WebSocket(`${protocol}://${location.host}${meta("context-path")}/ws/history`);
        socket.onopen = () => {
            delay = 1000;
        };
        socket.onmessage = (event) => {
            if (event.data !== "connected") {
                refresh();
                return;
            }
            if (connectedBefore) {
                refresh();
            }
            connectedBefore = true;
        };
        socket.onclose = (event) => {
            if (event.code === 1008) {
                location.href = `${meta("context-path")}/login.xhtml`;
                return;
            }
            setTimeout(connect, delay);
            delay = Math.min(delay * 2, 30000);
        };
    }

    document.addEventListener("DOMContentLoaded", () => {
        document.getElementById("batchFile").addEventListener("change", () => {
            batchKey = null;
        });
        document.getElementById("batchButton").addEventListener("click", () => {
            uploadBatch().catch(() => {
                document.getElementById("batchResult").textContent = "Ошибка сети, попробуйте ещё раз.";
            });
        });
        connect();
    });

    return { validateForm, submitFromGraph };
})();
