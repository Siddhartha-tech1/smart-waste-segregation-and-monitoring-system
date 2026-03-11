<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>Smart Waste Monitoring - Login</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link rel="stylesheet" href="<%=request.getContextPath()%>/css/styles.css">
</head>
<body class="login-body" data-context-path="<%=request.getContextPath()%>">
<div class="login-card">
    <h1>Smart Waste Segregation</h1>
    <p>College Campus Monitoring System</p>

    <form id="loginForm">
        <label for="username">Username</label>
        <input id="username" name="username" type="text" required>

        <label for="password">Password</label>
        <input id="password" name="password" type="password" required>

        <button type="submit">Login</button>
        <p id="loginMessage" class="message"></p>
    </form>

    <div class="hint">
        <strong>Sample Users:</strong><br>
        admin1/admin123, staff1/staff123
    </div>
</div>
<script src="<%=request.getContextPath()%>/js/login.js"></script>
</body>
</html>
