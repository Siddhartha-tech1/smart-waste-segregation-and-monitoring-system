(function () {
    const ctx = document.body.dataset.contextPath || "";
    const form = document.getElementById("loginForm");
    const msg = document.getElementById("loginMessage");

    form.addEventListener("submit", async (e) => {
        e.preventDefault();
        msg.textContent = "";

        const payload = new URLSearchParams(new FormData(form));
        const res = await fetch(`${ctx}/api/login`, {
            method: "POST",
            headers: {"Content-Type": "application/x-www-form-urlencoded"},
            body: payload.toString()
        });
        const data = await res.json();
        if (!res.ok || !data.success) {
            msg.textContent = data.message || "Login failed.";
            return;
        }

        if (data.role === "ADMIN") {
            window.location.href = `${ctx}/admin-dashboard.jsp`;
        } else {
            window.location.href = `${ctx}/staff-dashboard.jsp`;
        }
    });
})();
