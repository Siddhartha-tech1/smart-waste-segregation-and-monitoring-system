<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    if (session.getAttribute("userId") == null || !"ADMIN".equalsIgnoreCase((String) session.getAttribute("role"))) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }
%>
<!DOCTYPE html>
<html>
<head>
    <title>Admin Dashboard - Smart Waste Monitoring</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link rel="stylesheet" href="<%=request.getContextPath()%>/css/styles.css">
</head>
<body data-context-path="<%=request.getContextPath()%>" data-role="<%=session.getAttribute("role")%>">
<header class="topbar">
    <div>
        <h2>Admin Dashboard</h2>
        <p>Welcome, <%=session.getAttribute("fullName")%> (ADMIN)</p>
    </div>
    <button id="logoutBtn" class="danger">Logout</button>
</header>

<main class="container">
    <section class="panel">
        <h3>Add New Bin</h3>
        <form id="addBinForm" class="grid-form">
            <div>
                <label for="binCode">Bin Code</label>
                <input id="binCode" name="binCode" type="text" maxlength="30" pattern="[A-Za-z]{3}-[A-Za-z0-9]{2,6}" placeholder="e.g., BIO-C3" required>
            </div>
            <div>
                <label for="location">Location</label>
                <input id="location" name="location" type="text" maxlength="150" placeholder="e.g., Science Block" required>
            </div>
            <div>
                <label for="binCategory">Category</label>
                <select id="binCategory" name="category" required>
                    <option value="BIO_DEGRADABLE">Bio-degradable</option>
                    <option value="PLASTIC">Plastic</option>
                    <option value="PAPER">Paper</option>
                    <option value="METAL">Metal</option>
                </select>
            </div>
            <div>
                <label for="capacityKg">Capacity (kg)</label>
                <input id="capacityKg" name="capacityKg" type="number" step="0.01" min="0.01" required>
            </div>
            <div>
                <label for="capacityLimitPercent">Safe Limit (%)</label>
                <input id="capacityLimitPercent" name="capacityLimitPercent" type="number" step="0.01" min="0.01" max="100" value="85" required>
            </div>
            <div class="full">
                <button type="submit">Add Bin</button>
                <p id="addBinMessage" class="message"></p>
            </div>
        </form>
    </section>

    <section class="panel stats">
        <h3>Campus Overview</h3>
        <div class="cards">
            <div class="card"><span>Total Entries Today</span><strong id="totalEntriesToday">0</strong></div>
            <div class="card"><span>Bins Over Limit</span><strong id="binsOverLimit">0</strong></div>
            <div class="card"><span>Unresolved Alerts</span><strong id="unresolvedAlerts">0</strong></div>
        </div>
        <div class="summary-grid">
            <div>Bio-degradable: <strong id="sumBio">0</strong> kg</div>
            <div>Plastic: <strong id="sumPlastic">0</strong> kg</div>
            <div>Paper: <strong id="sumPaper">0</strong> kg</div>
            <div>Metal: <strong id="sumMetal">0</strong> kg</div>
        </div>
    </section>

    <section class="panel">
        <h3>Bin Capacity Status</h3>
        <form id="binFilterForm" class="grid-form">
            <div>
                <label for="filterQuery">Search Bin / Location</label>
                <input id="filterQuery" type="text" placeholder="Type code or location">
            </div>
            <div>
                <label for="filterCategory">Filter Category</label>
                <select id="filterCategory">
                    <option value="">All</option>
                    <option value="BIO_DEGRADABLE">Bio-degradable</option>
                    <option value="PLASTIC">Plastic</option>
                    <option value="PAPER">Paper</option>
                    <option value="METAL">Metal</option>
                </select>
            </div>
        </form>
        <table id="binTable">
            <thead>
            <tr>
                <th>Bin</th><th>Location</th><th>Category</th><th>Capacity (kg)</th><th>Fill %</th><th>Limit %</th><th>Status</th><th>Actions</th>
            </tr>
            </thead>
            <tbody></tbody>
        </table>
    </section>

    <section class="panel" id="editBinPanel" hidden>
        <h3>Edit Bin</h3>
        <form id="editBinForm" class="grid-form">
            <input id="editBinId" name="binId" type="hidden">
            <div>
                <label for="editBinCode">Bin Code</label>
                <input id="editBinCode" type="text" disabled>
            </div>
            <div>
                <label for="editLocation">Location</label>
                <input id="editLocation" name="location" type="text" maxlength="150" required>
            </div>
            <div>
                <label for="editCategory">Category</label>
                <select id="editCategory" name="category" required>
                    <option value="BIO_DEGRADABLE">Bio-degradable</option>
                    <option value="PLASTIC">Plastic</option>
                    <option value="PAPER">Paper</option>
                    <option value="METAL">Metal</option>
                </select>
            </div>
            <div>
                <label for="editCapacityKg">Capacity (kg)</label>
                <input id="editCapacityKg" name="capacityKg" type="number" step="0.01" min="0.01" required>
            </div>
            <div>
                <label for="editCapacityLimitPercent">Safe Limit (%)</label>
                <input id="editCapacityLimitPercent" name="capacityLimitPercent" type="number" step="0.01" min="0.01" max="100" required>
            </div>
            <div class="full inline-actions">
                <button type="submit">Update Bin</button>
                <button id="cancelEditBtn" type="button" class="secondary">Cancel</button>
            </div>
            <div class="full">
                <p id="editBinMessage" class="message"></p>
            </div>
        </form>
    </section>

    <section class="panel">
        <h3>Recent Waste Logs</h3>
        <table id="recordsTable">
            <thead>
            <tr>
                <th>Time</th><th>Bin</th><th>Category</th><th>Weight</th><th>Fill %</th><th>Staff</th>
            </tr>
            </thead>
            <tbody></tbody>
        </table>
    </section>

    <section class="panel">
        <h3>Alert Notifications</h3>
        <ul id="alertsList" class="alerts"></ul>
    </section>
</main>

<script src="<%=request.getContextPath()%>/js/dashboard.js"></script>
</body>
</html>
