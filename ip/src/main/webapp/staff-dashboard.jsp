<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    if (session.getAttribute("userId") == null) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }
%>
<!DOCTYPE html>
<html>
<head>
    <title>Staff Dashboard - Smart Waste Monitoring</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link rel="stylesheet" href="<%=request.getContextPath()%>/css/styles.css">
</head>
<body data-context-path="<%=request.getContextPath()%>" data-role="<%=session.getAttribute("role")%>">
<header class="topbar">
    <div>
        <h2>Staff Dashboard</h2>
        <p>Welcome, <%=session.getAttribute("fullName")%> (<%=session.getAttribute("role")%>)</p>
    </div>
    <button id="logoutBtn" class="danger">Logout</button>
</header>

<main class="container">
    <section class="panel">
        <h3>New Waste Entry</h3>
        <form id="wasteEntryForm" class="grid-form">
            <div>
                <label for="binId">Bin</label>
                <select id="binId" name="binId" required></select>
            </div>
            <div>
                <label for="category">Category</label>
                <select id="category" name="category" required>
                    <option value="BIO_DEGRADABLE">Bio-degradable</option>
                    <option value="PLASTIC">Plastic</option>
                    <option value="PAPER">Paper</option>
                    <option value="METAL">Metal</option>
                </select>
            </div>
            <div>
                <label for="weightKg">Weight (kg)</label>
                <input id="weightKg" name="weightKg" type="number" step="0.01" min="0.01" required>
            </div>
            <div>
                <label for="fillPercent">Bin Fill After Entry (%)</label>
                <input id="fillPercent" name="fillPercent" type="number" step="0.01" min="0" max="100" required>
            </div>
            <div class="full">
                <label for="notes">Notes</label>
                <input id="notes" name="notes" type="text" maxlength="255">
            </div>
            <div class="full">
                <button type="submit">Submit Entry</button>
                <p id="entryMessage" class="message"></p>
            </div>
        </form>
    </section>

    <section class="panel stats">
        <h3>Live Status</h3>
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
        <table id="binTable">
            <thead>
            <tr>
                <th>Bin</th><th>Location</th><th>Category</th><th>Fill %</th><th>Limit %</th><th>Status</th>
            </tr>
            </thead>
            <tbody></tbody>
        </table>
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
