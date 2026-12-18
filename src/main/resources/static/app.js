
const API = "/api";

const msg = document.getElementById("message");
const welcome = document.getElementById("welcome");

function showMessage(message) {
    if (msg) {
        msg.textContent = message;
    }
}

async function readResponse(response) {
    const text = await response.text();

    try {
        return text ? JSON.parse(text) : {};
    } catch {
        return { message: text };
    }
}

// STUDENT REGISTRATION

const registerForm = document.getElementById("register");

if (registerForm) {
    registerForm.addEventListener("submit", async e => {
        e.preventDefault();

        const body = {
            fullName: document.getElementById("name").value,
            email: document.getElementById("email").value,
            password: document.getElementById("password").value,
            role: "STUDENT",
            branch: document.getElementById("branch").value,
            cgpa: Number(document.getElementById("cgpa").value),
            activeBacklogs: Number(document.getElementById("backlogs").value || 0),
            graduationYear: Number(document.getElementById("year").value)
        };

        try {
            const r = await fetch(API + "/auth/register", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(body)
            });

            const data = await readResponse(r);

            if (!r.ok) {
                throw Error(data.message || "Registration failed");
            }

            showMessage("Registration successful! Please login.");
            registerForm.reset();

        } catch (err) {
            showMessage("Registration failed: " + err.message);
        }
    });
}

// STUDENT LOGIN

const loginForm = document.getElementById("login");

if (loginForm) {
    loginForm.addEventListener("submit", async e => {
        e.preventDefault();

        const body = {
            email: document.getElementById("loginEmail").value,
            password: document.getElementById("loginPassword").value
        };

        try {
            const r = await fetch(API + "/auth/login", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(body)
            });

            const data = await readResponse(r);

            if (!r.ok) {
                throw Error(data.message || "Invalid login");
            }

            sessionStorage.setItem("student", JSON.stringify(data));
            window.location.href = "dashboard.html";

        } catch (err) {
            showMessage("Login failed: " + err.message);
        }
    });
}

// PUBLIC JOBS ON REGISTRATION PAGE

const publicLoadButton = document.getElementById("load");

if (publicLoadButton && !welcome) {
    publicLoadButton.addEventListener("click", loadPublicJobs);
}

async function loadPublicJobs() {
    try {
        const r = await fetch(API + "/jobs");
        const jobs = await readResponse(r);

        if (!r.ok) {
            throw Error(jobs.message || "Unable to load jobs");
        }

        const box = document.getElementById("jobs");
        box.replaceChildren();

        jobs.forEach(j => {
            const d = document.createElement("div");
            d.className = "job";

            d.textContent =
                j.title + " | " +
                (j.company?.name || "Company") +
                " | Minimum CGPA: " + j.minimumCgpa +
                " | Branches: " + j.eligibleBranches;

            box.appendChild(d);
        });

        if (jobs.length === 0) {
            box.textContent = "No job openings available.";
        }

    } catch (err) {
        showMessage(err.message);
    }
}

// DASHBOARD LOGIN CHECK

if (welcome) {
    const student = JSON.parse(
        sessionStorage.getItem("student") || "null"
    );

    if (!student) {
        window.location.href = "login.html";
    } else {
        welcome.textContent = "Welcome, " + student.fullName;
        loadProfile();
    }
}

// LOAD STUDENT PROFILE

async function loadProfile() {
    try {
        const r = await fetch(API + "/student/profile");
        const data = await readResponse(r);

        if (!r.ok) {
            throw Error(data.message || "Unable to load profile");
        }

        const profile = document.getElementById("profile");

        if (profile) {
            profile.replaceChildren();

            const fields = [
                ["Name", data.fullName],
                ["Email", data.email],
                ["Branch", data.branch],
                ["CGPA", data.cgpa],
                ["Active Backlogs", data.activeBacklogs],
                ["Graduation Year", data.graduationYear]
            ];

            fields.forEach(([label, value]) => {
                const p = document.createElement("p");
                const b = document.createElement("b");

                b.textContent = label + ": ";
                p.append(b, document.createTextNode(value ?? "Not available"));

                profile.appendChild(p);
            });
        }

    } catch (err) {
        showMessage("Profile: " + err.message);
    }
}

// AVAILABLE JOBS ON DASHBOARD

const studentLoadButton = document.getElementById("load");

if (studentLoadButton && welcome) {
    studentLoadButton.addEventListener("click", loadStudentJobs);
}

async function loadStudentJobs() {
    try {
        const r = await fetch(API + "/student/jobs");
        const data = await readResponse(r);

        if (!r.ok) {
            throw Error(data.message || "Unable to load jobs");
        }

        const box = document.getElementById("jobs");
        box.replaceChildren();

        data.forEach(item => {
            const j = item.job;
            const d = document.createElement("div");

            d.className = "job";

            const title = document.createElement("h3");
            title.textContent = j.title;

            const details = document.createElement("p");
            details.textContent =
                (j.company?.name || "Company") +
                " | Minimum CGPA: " + j.minimumCgpa +
                " | Branches: " + j.eligibleBranches;

            const status = document.createElement("p");
            status.textContent = item.eligible
                ? "You are eligible"
                : "You are not eligible";

            const applyButton = document.createElement("button");
            applyButton.textContent = "Apply Now";
            applyButton.disabled = !item.eligible;

            applyButton.addEventListener("click", () => {
                applyForJob(j.id);
            });

            d.append(title, details, status, applyButton);
            box.appendChild(d);
        });

        if (data.length === 0) {
            box.textContent = "No job openings available.";
        }

    } catch (err) {
        showMessage("Jobs: " + err.message);
    }
}

// APPLY FOR JOB

async function applyForJob(jobId) {
    try {
        const r = await fetch(
            API + "/student/jobs/" + jobId + "/apply",
            { method: "POST" }
        );

        const data = await readResponse(r);

        if (!r.ok) {
            throw Error(data.message || "Application failed");
        }

        showMessage("Successfully applied for this job!");
        loadApplications();

    } catch (err) {
        showMessage("Application error: " + err.message);
    }
}

// MY APPLICATIONS

const applicationsButton = document.getElementById("myApplications");

if (applicationsButton) {
    applicationsButton.addEventListener("click", loadApplications);
}

async function loadApplications() {
    try {
        const r = await fetch(API + "/student/applications");
        const data = await readResponse(r);

        if (!r.ok) {
            throw Error(data.message || "Unable to load applications");
        }

        const box = document.getElementById("applications");
        box.replaceChildren();

        data.forEach(a => {
            const d = document.createElement("div");
            d.className = "job";

            d.textContent =
                (a.job?.title || "Job") +
                " | " +
                (a.job?.company?.name || "Company") +
                " | Status: " + a.status;

            box.appendChild(d);
        });

        if (data.length === 0) {
            box.textContent = "You have not applied for any jobs yet.";
        }

    } catch (err) {
        showMessage("Applications: " + err.message);
    }
}

// LOGOUT

const logoutButton = document.getElementById("logout");

if (logoutButton) {
    logoutButton.addEventListener("click", async () => {
        try {
            await fetch(API + "/auth/logout", {
                method: "POST"
            });
        } finally {
            sessionStorage.removeItem("student");
            window.location.href = "login.html";
        }
    });
}
// =====================================

// AI RESUME ANALYZER

// =====================================

const resumeForm = document.getElementById("resumeUploadForm");

if (resumeForm) {

    resumeForm.addEventListener("submit", async (e) => {

        e.preventDefault();

        const fileInput = document.getElementById("resumeFile");

        const messageBox = document.getElementById("resumeMessage");

        const resultBox = document.getElementById("resumeResult");

        const file = fileInput.files[0];

        if (!file) {

            messageBox.textContent = "Please select a PDF file.";

            return;

        }

        if (!file.name.toLowerCase().endsWith(".pdf")) {

            messageBox.textContent = "Only PDF files are allowed.";

            return;

        }

        if (file.size > 5 * 1024 * 1024) {

            messageBox.textContent = "File size must be less than 5 MB.";

            return;

        }

        const formData = new FormData();

        formData.append("file", file);

        messageBox.textContent = "Analyzing your resume... Please wait.";

        resultBox.replaceChildren();

        try {

            const response = await fetch(API + "/resume/upload", {

                method: "POST",

                credentials: "same-origin",

                body: formData

            });

            const data = await readResponse(response);

            if (!response.ok) {

                throw Error(data.message || "Resume analysis failed");

            }

            messageBox.textContent = data.message;

            const heading = document.createElement("h3");

            heading.textContent = "Your AI Resume Analysis";

            const analysis = document.createElement("pre");

            analysis.textContent = data.analysis;

            analysis.style.whiteSpace = "pre-wrap";

            resultBox.append(heading, analysis);

            fileInput.value = "";

            loadResumeHistory();

        } catch (error) {

            messageBox.textContent =

                "Error: " + error.message;

        }

    });

}


// =====================================

// RESUME ANALYSIS HISTORY

// =====================================

const historyButton =

    document.getElementById("loadResumeHistory");

if (historyButton) {

    historyButton.addEventListener("click", loadResumeHistory);

}


async function loadResumeHistory() {

    const historyBox =

        document.getElementById("resumeHistory");

    if (!historyBox) return;

    historyBox.textContent = "Loading history...";

    try {

        const response = await fetch(API + "/resume/history", {

            method: "GET",

            credentials: "same-origin"

        });

        const data = await readResponse(response);

        if (!response.ok) {

            throw Error(data.message || "Unable to load history");

        }

        historyBox.replaceChildren();

        if (data.length === 0) {

            historyBox.textContent =

                "No previous resume analyses found.";

            return;

        }

        data.forEach(item => {

            const container = document.createElement("div");

            container.className = "job";

            const title = document.createElement("h3");

            title.textContent = item.fileName;

            const date = document.createElement("p");

            date.textContent =

                "Analyzed on: " +

                new Date(item.analyzedAt).toLocaleString();

            const analysis = document.createElement("pre");

            analysis.textContent = item.analysis;

            analysis.style.whiteSpace = "pre-wrap";

            container.append(title, date, analysis);

            historyBox.appendChild(container);

        });

    } catch (error) {

        historyBox.textContent =

            "History error: " + error.message;

    }

}
