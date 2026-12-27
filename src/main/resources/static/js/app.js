// HealthConnect — frontend logic. Vanilla JS, fetch()/async-await, no framework.

const state = {
  doctors: [],
  activeDoctor: null,
  selectedSlot: null,
};

const el = (id) => document.getElementById(id);

async function api(path, options) {
  const res = await fetch(path, {
    headers: { "Content-Type": "application/json" },
    ...options,
  });
  const isJson = res.headers.get("content-type")?.includes("application/json");
  const body = isJson ? await res.json() : null;
  if (!res.ok) {
    const message = body?.error || "Something went wrong. Please try again.";
    const err = new Error(message);
    err.status = res.status;
    err.fields = body?.fields;
    throw err;
  }
  return body;
}

/* ---------------- doctor list ---------------- */

async function loadDoctors(specialty) {
  const grid = el("doctor-grid");
  grid.innerHTML = `<p class="loading-note">Loading doctors&hellip;</p>`;
  try {
    const query = specialty ? `?specialty=${encodeURIComponent(specialty)}` : "";
    const doctors = await api(`/api/doctors${query}`);
    state.doctors = doctors;
    renderDoctors(doctors);
    if (!specialty) populateSpecialtyFilter(doctors);
  } catch (e) {
    grid.innerHTML = `<p class="loading-note">Couldn't load doctors: ${e.message}</p>`;
  }
}

function populateSpecialtyFilter(doctors) {
  const select = el("specialty-filter");
  const specialties = [...new Set(doctors.map((d) => d.specialty))].sort();
  for (const s of specialties) {
    const opt = document.createElement("option");
    opt.value = s;
    opt.textContent = s;
    select.appendChild(opt);
  }
}

function renderDoctors(doctors) {
  const grid = el("doctor-grid");
  if (doctors.length === 0) {
    grid.innerHTML = `<p class="loading-note">No doctors match that specialty right now.</p>`;
    return;
  }
  grid.innerHTML = "";
  for (const doc of doctors) {
    const card = document.createElement("article");
    card.className = "doctor-card";
    card.innerHTML = `
      <span class="specialty-tag">${escapeHtml(doc.specialty)}</span>
      <h3>${escapeHtml(doc.name)}</h3>
      <p class="doctor-contact">${escapeHtml(doc.email)}</p>
      <button class="btn btn-primary" data-doctor-id="${doc.id}">Book appointment</button>
    `;
    card.querySelector("button").addEventListener("click", () => openBookingPanel(doc));
    grid.appendChild(card);
  }
}

el("specialty-filter").addEventListener("change", (e) => loadDoctors(e.target.value));

/* ---------------- booking panel ---------------- */

function openBookingPanel(doctor) {
  state.activeDoctor = doctor;
  state.selectedSlot = null;

  el("booking-view").hidden = false;
  el("ticket-view").hidden = true;
  el("booking-error").hidden = true;
  el("booking-form").reset();
  el("slot-grid").innerHTML = `<p class="muted-note">Choose a date to see open slots.</p>`;

  el("booking-doctor-specialty").textContent = doctor.specialty;
  el("booking-doctor-name").textContent = doctor.name;

  const dateInput = el("appt-date");
  const today = new Date().toISOString().split("T")[0];
  dateInput.min = today;
  dateInput.value = "";

  el("booking-overlay").hidden = false;
  document.body.style.overflow = "hidden";
}

function closeBookingPanel() {
  el("booking-overlay").hidden = true;
  document.body.style.overflow = "";
}

el("panel-close").addEventListener("click", closeBookingPanel);
el("booking-overlay").addEventListener("click", (e) => {
  if (e.target.id === "booking-overlay") closeBookingPanel();
});
el("book-another").addEventListener("click", closeBookingPanel);

el("appt-date").addEventListener("change", async (e) => {
  const date = e.target.value;
  const slotGrid = el("slot-grid");
  state.selectedSlot = null;
  if (!date) return;
  slotGrid.innerHTML = `<p class="muted-note">Loading open slots&hellip;</p>`;
  try {
    const data = await api(`/api/doctors/${state.activeDoctor.id}/slots?date=${date}`);
    renderSlots(data.availableSlots);
  } catch (e) {
    slotGrid.innerHTML = `<p class="muted-note">Couldn't load slots: ${e.message}</p>`;
  }
});

function renderSlots(slots) {
  const slotGrid = el("slot-grid");
  if (!slots || slots.length === 0) {
    slotGrid.innerHTML = `<p class="muted-note">No open slots that day &mdash; try another date.</p>`;
    return;
  }
  slotGrid.innerHTML = "";
  for (const slot of slots) {
    const btn = document.createElement("button");
    btn.type = "button";
    btn.className = "slot-btn";
    btn.textContent = formatSlot(slot);
    btn.addEventListener("click", () => {
      state.selectedSlot = slot;
      slotGrid.querySelectorAll(".slot-btn").forEach((b) => b.classList.remove("selected"));
      btn.classList.add("selected");
    });
    slotGrid.appendChild(btn);
  }
}

function formatSlot(slot) {
  const [h, m] = slot.split(":").map(Number);
  const period = h >= 12 ? "PM" : "AM";
  const hour12 = h % 12 === 0 ? 12 : h % 12;
  return `${hour12}:${String(m).padStart(2, "0")} ${period}`;
}

el("booking-form").addEventListener("submit", async (e) => {
  e.preventDefault();
  const errorBox = el("booking-error");
  errorBox.hidden = true;

  if (!state.selectedSlot) {
    errorBox.textContent = "Please pick a time slot first.";
    errorBox.hidden = false;
    return;
  }

  const payload = {
    doctorId: state.activeDoctor.id,
    patientName: el("patient-name").value,
    patientEmail: el("patient-email").value,
    patientPhone: el("patient-phone").value || null,
    patientAge: el("patient-age").value ? Number(el("patient-age").value) : null,
    appointmentDate: el("appt-date").value,
    timeSlot: state.selectedSlot,
  };

  const confirmBtn = el("confirm-btn");
  confirmBtn.disabled = true;
  confirmBtn.textContent = "Booking…";

  try {
    const appointment = await api("/api/appointments", {
      method: "POST",
      body: JSON.stringify(payload),
    });
    showTicket(appointment);
  } catch (err) {
    errorBox.textContent = err.message;
    errorBox.hidden = false;
    if (err.status === 409) {
      // Slot was taken between load and submit — refresh the list.
      el("appt-date").dispatchEvent(new Event("change"));
    }
  } finally {
    confirmBtn.disabled = false;
    confirmBtn.textContent = "Confirm appointment";
  }
});

function showTicket(appointment) {
  el("booking-view").hidden = true;
  el("ticket-view").hidden = false;

  el("ticket-doctor").textContent = appointment.doctor.name;
  el("ticket-specialty").textContent = appointment.doctor.specialty;
  el("ticket-date").textContent = appointment.appointmentDate;
  el("ticket-time").textContent = formatSlot(appointment.timeSlot);
  el("ticket-patient").textContent = appointment.patient.name;
  el("ticket-code").textContent = `APT-${String(appointment.id).padStart(6, "0")}`;
}

/* ---------------- lookup by email ---------------- */

el("lookup-form").addEventListener("submit", async (e) => {
  e.preventDefault();
  const email = el("lookup-email").value;
  const results = el("lookup-results");
  results.innerHTML = `<p class="loading-note">Looking up appointments&hellip;</p>`;
  try {
    const appointments = await api(`/api/appointments/lookup?email=${encodeURIComponent(email)}`);
    renderLookupResults(appointments);
  } catch (err) {
    results.innerHTML = `<p class="loading-note">${err.message}</p>`;
  }
});

function renderLookupResults(appointments) {
  const results = el("lookup-results");
  if (appointments.length === 0) {
    results.innerHTML = `<p class="loading-note">No appointments on file for that email.</p>`;
    return;
  }
  results.innerHTML = "";
  for (const appt of appointments) {
    const row = document.createElement("div");
    row.className = "appt-row";
    const isBooked = appt.status === "BOOKED";
    row.innerHTML = `
      <div>
        <strong>${escapeHtml(appt.doctor.name)}</strong>
        <div class="appt-meta">${appt.appointmentDate} &middot; ${formatSlot(appt.timeSlot)}</div>
      </div>
      <div style="display:flex; align-items:center; gap:12px;">
        <span class="status-pill ${isBooked ? "booked" : "cancelled"}">${appt.status}</span>
        ${isBooked ? `<button class="cancel-link" data-id="${appt.id}">Cancel</button>` : ""}
      </div>
    `;
    if (isBooked) {
      row.querySelector(".cancel-link").addEventListener("click", async () => {
        await api(`/api/appointments/${appt.id}/cancel`, { method: "PUT" });
        el("lookup-form").dispatchEvent(new Event("submit"));
      });
    }
    results.appendChild(row);
  }
}

/* ---------------- utilities ---------------- */

function escapeHtml(str) {
  const div = document.createElement("div");
  div.textContent = str ?? "";
  return div.innerHTML;
}

/* ---------------- manage doctors (admin) ---------------- */

let editingDoctorId = null;

async function loadDoctorAdminList() {
  const body = el("doctor-admin-body");
  try {
    const doctors = await api("/api/doctors");
    renderDoctorAdminList(doctors);
  } catch (e) {
    body.innerHTML = `<tr><td colspan="5" class="loading-note">Couldn't load doctors: ${e.message}</td></tr>`;
  }
}

function renderDoctorAdminList(doctors) {
  const body = el("doctor-admin-body");
  if (doctors.length === 0) {
    body.innerHTML = `<tr><td colspan="5" class="loading-note">No doctors yet.</td></tr>`;
    return;
  }
  body.innerHTML = "";
  for (const doc of doctors) {
    const row = document.createElement("tr");
    row.innerHTML = `
      <td><strong>${escapeHtml(doc.name)}</strong></td>
      <td>${escapeHtml(doc.specialty)}</td>
      <td>${escapeHtml(doc.email)}</td>
      <td class="slots-count">${doc.availableSlots.length}</td>
      <td>
        <div class="admin-row-actions">
          <button type="button" class="edit-link" data-edit="${doc.id}">Edit</button>
          <button type="button" class="remove-link" data-remove="${doc.id}">Remove</button>
        </div>
      </td>
    `;
    row.querySelector("[data-edit]").addEventListener("click", () => openDoctorForm(doc));
    row.querySelector("[data-remove]").addEventListener("click", async () => {
      if (!confirm(`Remove ${doc.name}?`)) return;
      try {
        await api(`/api/doctors/${doc.id}`, { method: "DELETE" });
        loadDoctorAdminList();
        loadDoctors(); // keep the public-facing grid in sync
      } catch (e) {
        alert(e.message);
      }
    });
    body.appendChild(row);
  }
}

function openDoctorForm(doctor) {
  editingDoctorId = doctor ? doctor.id : null;
  el("doctor-form-mode").textContent = doctor ? "Edit doctor" : "New doctor";
  el("doctor-form-submit").textContent = doctor ? "Save changes" : "Add doctor";
  el("doctor-form-error").hidden = true;

  el("d-name").value = doctor ? doctor.name : "";
  el("d-specialty").value = doctor ? doctor.specialty : "";
  el("d-email").value = doctor ? doctor.email : "";
  el("d-phone").value = doctor ? (doctor.phone || "") : "";
  el("d-slots").value = doctor ? doctor.availableSlots.join(", ") : "";

  el("doctor-form").hidden = false;
  el("add-doctor-toggle").hidden = true;
  el("doctor-form").scrollIntoView({ behavior: "smooth", block: "nearest" });
}

function closeDoctorForm() {
  editingDoctorId = null;
  el("doctor-form").hidden = true;
  el("add-doctor-toggle").hidden = false;
  el("doctor-form").reset();
}

el("add-doctor-toggle").addEventListener("click", () => openDoctorForm(null));
el("doctor-form-cancel").addEventListener("click", closeDoctorForm);

el("doctor-form").addEventListener("submit", async (e) => {
  e.preventDefault();
  const errorBox = el("doctor-form-error");
  errorBox.hidden = true;

  const slots = el("d-slots").value
    .split(",")
    .map((s) => s.trim())
    .filter(Boolean);

  const payload = {
    name: el("d-name").value,
    specialty: el("d-specialty").value,
    email: el("d-email").value,
    phone: el("d-phone").value || null,
    availableSlots: slots,
  };

  try {
    if (editingDoctorId) {
      await api(`/api/doctors/${editingDoctorId}`, { method: "PUT", body: JSON.stringify(payload) });
    } else {
      await api("/api/doctors", { method: "POST", body: JSON.stringify(payload) });
    }
    closeDoctorForm();
    loadDoctorAdminList();
    loadDoctors();
  } catch (err) {
    errorBox.textContent = err.message;
    errorBox.hidden = false;
  }
});

/* ---------------- init ---------------- */

loadDoctors();
loadDoctorAdminList();
