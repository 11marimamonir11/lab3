"use strict";

document.addEventListener("DOMContentLoaded", () => {
    const modal = document.getElementById("clearModal");
    if (modal) {
        document.getElementById("openClear").addEventListener("click", () => {
            modal.hidden = false;
        });
        document.getElementById("cancelClear").addEventListener("click", () => {
            modal.hidden = true;
        });
        document.addEventListener("keydown", (event) => {
            if (event.key === "Escape") {
                modal.hidden = true;
            }
        });
    }

    const table = document.getElementById("changedPoints");
    if (table) {
        table.addEventListener("click", (event) => {
            const row = event.target.closest("tr[data-point]");
            if (!row) {
                return;
            }
            document.querySelectorAll(".selected").forEach((el) => el.classList.remove("selected"));
            row.classList.add("selected");
            document.getElementById(`point-${row.dataset.point}`).classList.add("selected");
        });
    }
});