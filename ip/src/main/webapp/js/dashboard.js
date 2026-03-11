(function () {
    const ctx = document.body.dataset.contextPath || "";
    const role = document.body.dataset.role || "";
    const isAdminView = role.toUpperCase() === "ADMIN";

    const binSelect = document.getElementById("binId");
    const binTableBody = document.querySelector("#binTable tbody");
    const wasteEntryForm = document.getElementById("wasteEntryForm");
    const entryMessage = document.getElementById("entryMessage");
    const addBinForm = document.getElementById("addBinForm");
    const addBinMessage = document.getElementById("addBinMessage");
    const filterQuery = document.getElementById("filterQuery");
    const filterCategory = document.getElementById("filterCategory");
    const editBinPanel = document.getElementById("editBinPanel");
    const editBinForm = document.getElementById("editBinForm");
    const editBinMessage = document.getElementById("editBinMessage");
    const cancelEditBtn = document.getElementById("cancelEditBtn");
    const logoutBtn = document.getElementById("logoutBtn");

    let allBins = [];

    function fmtDate(ts) {
        if (!ts) return "-";
        return new Date(ts).toLocaleString();
    }

    async function apiGet(path) {
        const res = await fetch(`${ctx}${path}`);
        if (res.status === 401) {
            window.location.href = `${ctx}/login.jsp`;
            return null;
        }
        return res.json();
    }

    async function loadSummary() {
        const data = await apiGet("/api/dashboard-summary");
        if (!data || !data.success) return;
        const s = data.summary;
        document.getElementById("totalEntriesToday").textContent = s.totalEntriesToday;
        document.getElementById("binsOverLimit").textContent = s.binsOverLimit;
        document.getElementById("unresolvedAlerts").textContent = s.unresolvedAlerts;
        document.getElementById("sumBio").textContent = Number(s.categorySummary.BIO_DEGRADABLE).toFixed(2);
        document.getElementById("sumPlastic").textContent = Number(s.categorySummary.PLASTIC).toFixed(2);
        document.getElementById("sumPaper").textContent = Number(s.categorySummary.PAPER).toFixed(2);
        document.getElementById("sumMetal").textContent = Number(s.categorySummary.METAL).toFixed(2);
    }

    async function loadBins() {
        const data = await apiGet("/api/bin-status");
        if (!data || !data.success) return;
        allBins = data.bins || [];

        if (binSelect) {
            binSelect.innerHTML = "";
        }

        allBins.forEach((b) => {
            if (binSelect) {
                const opt = document.createElement("option");
                opt.value = b.binId;
                opt.textContent = `${b.binCode} (${b.category}) - ${b.location}`;
                binSelect.appendChild(opt);
            }
        });

        renderBins();
    }

    function renderBins() {
        if (!binTableBody) return;
        const q = filterQuery ? filterQuery.value.trim().toLowerCase() : "";
        const selectedCategory = filterCategory ? filterCategory.value : "";

        const filteredBins = allBins.filter((b) => {
            const byCategory = !selectedCategory || b.category === selectedCategory;
            if (!byCategory) return false;
            if (!q) return true;
            return b.binCode.toLowerCase().includes(q) || b.location.toLowerCase().includes(q);
        });

        binTableBody.innerHTML = "";

        if (!filteredBins.length) {
            const tr = document.createElement("tr");
            const colspan = isAdminView ? 8 : 6;
            tr.innerHTML = `<td colspan="${colspan}">No bins found for current filter.</td>`;
            binTableBody.appendChild(tr);
            return;
        }

        filteredBins.forEach((b) => {
            const tr = document.createElement("tr");
            if (isAdminView) {
                tr.innerHTML = `
                    <td>${b.binCode}</td>
                    <td>${b.location}</td>
                    <td>${b.category}</td>
                    <td>${Number(b.capacityKg).toFixed(2)}</td>
                    <td>${Number(b.currentFillPercent).toFixed(2)}</td>
                    <td>${Number(b.capacityLimitPercent).toFixed(2)}</td>
                    <td class="status-${b.status}">${b.status}</td>
                    <td>
                        <div class="table-actions">
                            <button type="button" class="table-btn" data-action="edit" data-bin-id="${b.binId}">Edit</button>
                            <button type="button" class="table-btn danger" data-action="delete" data-bin-id="${b.binId}">Delete</button>
                        </div>
                    </td>
                `;
            } else {
                tr.innerHTML = `
                    <td>${b.binCode}</td>
                    <td>${b.location}</td>
                    <td>${b.category}</td>
                    <td>${Number(b.currentFillPercent).toFixed(2)}</td>
                    <td>${Number(b.capacityLimitPercent).toFixed(2)}</td>
                    <td class="status-${b.status}">${b.status}</td>
                `;
            }
            binTableBody.appendChild(tr);
        });
    }

    function openEditBin(binId) {
        const bin = allBins.find((b) => Number(b.binId) === Number(binId));
        if (!bin || !editBinPanel || !editBinForm) return;

        document.getElementById("editBinId").value = bin.binId;
        document.getElementById("editBinCode").value = bin.binCode;
        document.getElementById("editLocation").value = bin.location;
        document.getElementById("editCategory").value = bin.category;
        document.getElementById("editCapacityKg").value = Number(bin.capacityKg).toFixed(2);
        document.getElementById("editCapacityLimitPercent").value = Number(bin.capacityLimitPercent).toFixed(2);
        if (editBinMessage) {
            editBinMessage.textContent = "";
        }
        editBinPanel.hidden = false;
    }

    async function deleteBin(binId) {
        const confirmed = window.confirm("Delete this bin? This will fail if records/alerts are linked.");
        if (!confirmed) return;

        const payload = new URLSearchParams();
        payload.set("binId", String(binId));

        const res = await fetch(`${ctx}/api/bins/delete`, {
            method: "POST",
            headers: {"Content-Type": "application/x-www-form-urlencoded"},
            body: payload.toString()
        });
        const data = await res.json();
        if (!res.ok || !data.success) {
            window.alert(data.message || "Failed to delete bin.");
            return;
        }

        if (editBinPanel && !editBinPanel.hidden) {
            const editingBinId = document.getElementById("editBinId").value;
            if (Number(editingBinId) === Number(binId)) {
                editBinPanel.hidden = true;
                editBinForm.reset();
            }
        }

        await refreshAll();
    }

    async function loadRecords() {
        const data = await apiGet("/api/waste-records?limit=10");
        if (!data || !data.success) return;
        const tbody = document.querySelector("#recordsTable tbody");
        tbody.innerHTML = "";
        data.records.forEach((r) => {
            const tr = document.createElement("tr");
            tr.innerHTML = `
                <td>${fmtDate(r.recordedAt)}</td>
                <td>${r.binCode}</td>
                <td>${r.category}</td>
                <td>${Number(r.weightKg).toFixed(2)}</td>
                <td>${Number(r.fillPercent).toFixed(2)}</td>
                <td>${r.staffName}</td>
            `;
            tbody.appendChild(tr);
        });
    }

    async function loadAlerts() {
        const data = await apiGet("/api/alerts?limit=10&unresolvedOnly=true");
        if (!data || !data.success) return;
        const list = document.getElementById("alertsList");
        list.innerHTML = "";
        if (!data.alerts.length) {
            const li = document.createElement("li");
            li.textContent = "No active alerts.";
            list.appendChild(li);
            return;
        }
        data.alerts.forEach((a) => {
            const li = document.createElement("li");
            li.innerHTML = `<strong>${a.alertType}</strong> [${a.severity}] - ${a.message} <br><small>${fmtDate(a.createdAt)}</small>`;
            list.appendChild(li);
        });
    }

    async function refreshAll() {
        await Promise.all([loadSummary(), loadBins(), loadRecords(), loadAlerts()]);
    }

    if (wasteEntryForm) {
        wasteEntryForm.addEventListener("submit", async (e) => {
            e.preventDefault();
            entryMessage.textContent = "";

            const category = document.getElementById("category").value;
            const weightKg = parseFloat(document.getElementById("weightKg").value);
            const fillPercent = parseFloat(document.getElementById("fillPercent").value);

            if (!["BIO_DEGRADABLE", "PLASTIC", "PAPER", "METAL"].includes(category)) {
                entryMessage.textContent = "Invalid category.";
                return;
            }
            if (isNaN(weightKg) || weightKg <= 0 || isNaN(fillPercent) || fillPercent < 0 || fillPercent > 100) {
                entryMessage.textContent = "Invalid weight/fill values.";
                return;
            }

            const payload = new URLSearchParams(new FormData(wasteEntryForm));
            const res = await fetch(`${ctx}/api/waste-entry`, {
                method: "POST",
                headers: {"Content-Type": "application/x-www-form-urlencoded"},
                body: payload.toString()
            });
            const data = await res.json();
            entryMessage.textContent = data.message || (res.ok ? "Saved." : "Failed.");
            if (res.ok && data.success) {
                wasteEntryForm.reset();
                await refreshAll();
            }
        });
    }

    if (addBinForm) {
        addBinForm.addEventListener("submit", async (e) => {
            e.preventDefault();
            if (addBinMessage) {
                addBinMessage.textContent = "";
            }

            const binCode = document.getElementById("binCode").value.trim();
            const location = document.getElementById("location").value.trim();
            const category = document.getElementById("binCategory").value;
            const capacityKg = parseFloat(document.getElementById("capacityKg").value);
            const capacityLimitPercent = parseFloat(document.getElementById("capacityLimitPercent").value);

            if (!binCode || !location || !["BIO_DEGRADABLE", "PLASTIC", "PAPER", "METAL"].includes(category)) {
                if (addBinMessage) {
                    addBinMessage.textContent = "Invalid bin details.";
                }
                return;
            }
            if (!/^[A-Za-z]{3}-[A-Za-z0-9]{2,6}$/.test(binCode)) {
                if (addBinMessage) {
                    addBinMessage.textContent = "Bin code format must look like BIO-A1.";
                }
                return;
            }
            if (isNaN(capacityKg) || capacityKg <= 0 || isNaN(capacityLimitPercent) || capacityLimitPercent <= 0 || capacityLimitPercent > 100) {
                if (addBinMessage) {
                    addBinMessage.textContent = "Invalid capacity/limit values.";
                }
                return;
            }

            const payload = new URLSearchParams(new FormData(addBinForm));
            const res = await fetch(`${ctx}/api/bins`, {
                method: "POST",
                headers: {"Content-Type": "application/x-www-form-urlencoded"},
                body: payload.toString()
            });
            const data = await res.json();
            if (addBinMessage) {
                addBinMessage.textContent = data.message || (res.ok ? "Bin added." : "Failed to add bin.");
            }
            if (res.ok && data.success) {
                addBinForm.reset();
                document.getElementById("capacityLimitPercent").value = "85";
                await refreshAll();
            }
        });
    }

    if (filterQuery) {
        filterQuery.addEventListener("input", renderBins);
    }

    if (filterCategory) {
        filterCategory.addEventListener("change", renderBins);
    }

    if (binTableBody && isAdminView) {
        binTableBody.addEventListener("click", async (e) => {
            const target = e.target;
            if (!(target instanceof HTMLElement)) return;

            const action = target.dataset.action;
            const binId = target.dataset.binId;
            if (!action || !binId) return;

            if (action === "edit") {
                openEditBin(binId);
            } else if (action === "delete") {
                await deleteBin(binId);
            }
        });
    }

    if (editBinForm) {
        editBinForm.addEventListener("submit", async (e) => {
            e.preventDefault();
            if (editBinMessage) {
                editBinMessage.textContent = "";
            }

            const location = document.getElementById("editLocation").value.trim();
            const category = document.getElementById("editCategory").value;
            const capacityKg = parseFloat(document.getElementById("editCapacityKg").value);
            const capacityLimitPercent = parseFloat(document.getElementById("editCapacityLimitPercent").value);
            if (!location || !["BIO_DEGRADABLE", "PLASTIC", "PAPER", "METAL"].includes(category)) {
                if (editBinMessage) {
                    editBinMessage.textContent = "Invalid bin details.";
                }
                return;
            }
            if (isNaN(capacityKg) || capacityKg <= 0 || isNaN(capacityLimitPercent) || capacityLimitPercent <= 0 || capacityLimitPercent > 100) {
                if (editBinMessage) {
                    editBinMessage.textContent = "Invalid capacity/limit values.";
                }
                return;
            }

            const payload = new URLSearchParams(new FormData(editBinForm));
            const res = await fetch(`${ctx}/api/bins/update`, {
                method: "POST",
                headers: {"Content-Type": "application/x-www-form-urlencoded"},
                body: payload.toString()
            });
            const data = await res.json();
            if (editBinMessage) {
                editBinMessage.textContent = data.message || (res.ok ? "Bin updated." : "Failed to update bin.");
            }

            if (res.ok && data.success) {
                await refreshAll();
            }
        });
    }

    if (cancelEditBtn) {
        cancelEditBtn.addEventListener("click", () => {
            if (editBinPanel) {
                editBinPanel.hidden = true;
            }
            if (editBinForm) {
                editBinForm.reset();
            }
            if (editBinMessage) {
                editBinMessage.textContent = "";
            }
        });
    }

    logoutBtn.addEventListener("click", async () => {
        await fetch(`${ctx}/api/logout`, {method: "POST"});
        window.location.href = `${ctx}/login.jsp`;
    });

    refreshAll();
    setInterval(refreshAll, 15000);
})();
