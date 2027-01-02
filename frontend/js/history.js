
/* Prediction history page — MySQL */
import { getHistory, deletePrediction } from "./app.js";

(function () {
  document.addEventListener("DOMContentLoaded", () => {
    injectIcons();
    loadHistory();
  });

  function injectIcons() {
    const iconFn = window.dermaIcon;
    if (!iconFn) return;

    document.querySelectorAll("[data-icon]").forEach(el => {
      el.innerHTML = iconFn(el.getAttribute("data-icon"));

      const svg = el.querySelector("svg");

      if (svg) {
        svg.style.width = el.classList.contains("brand-mark") ? "22px" : "1em";
        svg.style.height = el.classList.contains("brand-mark") ? "22px" : "1em";

        if (!el.classList.contains("brand-mark")) {
          svg.style.display = "inline-block";
          svg.style.verticalAlign = "middle";
        }
      }
    });

    document.querySelectorAll("[data-icon-html]").forEach(el => {
      const name = el.getAttribute("data-icon-html") === "menu"
        ? "grid"
        : el.getAttribute("data-icon-html");

      el.innerHTML = iconFn(name);
    });
  }

  async function loadHistory() {
    const pill = document.getElementById("source-pill");
    const wrap = document.getElementById("history-wrap");
    const empty = document.getElementById("history-empty");
    const tbody = document.getElementById("history-tbody");

    const { data, source, error } = await getHistory();

    if (source === "error") {
      pill.innerHTML =
        window.dermaIcon("alert") + " Could not load history";

      empty.style.display = "";
      empty.querySelector("h3").textContent =
        "History could not be loaded";

      empty.querySelector("p").textContent =
        error || "Please try again later.";

      return;
    }

    pill.innerHTML =
      window.dermaIcon("checkCircle") +
      " Connected to MySQL database";

    if (!data.length) {
      wrap.style.display = "none";
      empty.style.display = "";

      empty.querySelector("h3").textContent =
        "No saved predictions yet";

      empty.querySelector("p").textContent =
        "Your saved prediction records will appear here.";

      return;
    }

    empty.style.display = "none";
    wrap.style.display = "";

    tbody.innerHTML = data.map(row => {
      const d = new Date(row.created_at);

      const dateStr = isNaN(d.getTime()) ? "—" : d.toLocaleString(undefined, {
        year: "numeric",
        month: "short",
        day: "numeric",
        hour: "2-digit",
        minute: "2-digit"
      });

      const conf = Number(row.confidence_score);

      const confStr = isNaN(conf)
        ? "—"
        : (conf <= 1
            ? (conf * 100).toFixed(2) + "%"
            : conf.toFixed(2));

      const patient = row.patient_name
        ? '<span style="font-weight:600;color:var(--navy-800)">' +
          escapeHtml(row.patient_name) +
          "</span>" +
          '<small style="display:block;color:var(--ink-300)">' +
          escapeHtml(String(row.patient_age ?? "—")) +
          " · " +
          escapeHtml(row.patient_gender ?? "—") +
          "</small>"
        : '<span style="color:var(--ink-300)">—</span>';

      return "<tr>" +
        "<td>" + escapeHtml(dateStr) + "</td>" +
        "<td>" + patient + "</td>" +
        '<td class="class-cell">' +
          escapeHtml(row.predicted_class || "—") +
        "</td>" +
        '<td><span class="conf-pill">' +
          escapeHtml(confStr) +
        "</span></td>" +
        '<td style="text-align:right">' +
          '<button class="delete-btn" data-id="' +
          escapeHtml(String(row.id)) +
          '" aria-label="Delete record">' +
          window.dermaIcon("trash") +
          "</button>" +
        "</td>" +
      "</tr>";
    }).join("");

    tbody.querySelectorAll(".delete-btn").forEach(btn => {
      btn.addEventListener("click", async () => {
        btn.disabled = true;

        const res = await deletePrediction(
          btn.getAttribute("data-id")
        );

        if (res.ok) {
          await loadHistory();
        } else {
          btn.disabled = false;

          alert(
            res.reason ||
            "Could not delete this record. Please try again."
          );
        }
      });
    });
  }

  function escapeHtml(s) {
    return String(s ?? "").replace(/[&<>"']/g, c => ({
      "&": "&amp;",
      "<": "&lt;",
      ">": "&gt;",
      '"': "&quot;",
      "'": "&#39;"
    }[c]));
  }
})();
