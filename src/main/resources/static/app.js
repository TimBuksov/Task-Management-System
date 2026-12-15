const byId = (id) => document.getElementById(id);
const tasksPath = "/api/tasks";
const statuses = ["TODO", "IN_PROGRESS", "DONE"];
const message = byId("message");

function authorization() {
  return "Basic " + btoa(byId("user").value + ":" + byId("password").value);
}

async function api(path, options = {}) {
  const response = await fetch(path, {
    ...options,
    headers: {
      Authorization: authorization(),
      "Content-Type": "application/json",
    },
  });
  if (!response.ok) {
    const details = await response.json().catch(() => null);
    throw new Error(
      details?.error || `HTTP ${response.status} — check credentials / data`,
    );
  }
  return response.status === 204 ? null : response.json();
}

function createTaskCard(task) {
  const card = document.createElement("article");
  card.className = "task";

  const heading = document.createElement("h3");
  heading.textContent = task.title;
  const details = document.createElement("p");
  details.textContent = task.details || "";
  const metadata = document.createElement("small");
  metadata.textContent =
    task.priority + (task.dueDate ? " · due " + task.dueDate : "");

  const statusSelect = document.createElement("select");
  statusSelect.setAttribute("aria-label", `Status for ${task.title}`);
  for (const status of statuses) {
    statusSelect.add(new Option(status, status));
  }
  statusSelect.value = task.status;

  const deleteButton = document.createElement("button");
  deleteButton.type = "button";
  deleteButton.textContent = "Delete";
  const taskPath = `${tasksPath}/${task.id}`;

  function setPending(pending) {
    statusSelect.disabled = pending;
    deleteButton.disabled = pending;
  }

  statusSelect.onchange = async () => {
    setPending(true);
    try {
      const updated = await api(`${taskPath}/status`, {
        method: "PATCH",
        body: JSON.stringify({ status: statusSelect.value }),
      });
      task.status = updated.status;
      await loadTasks();
    } catch (error) {
      statusSelect.value = task.status;
      message.textContent = error.message;
    } finally {
      setPending(false);
    }
  };

  deleteButton.onclick = async () => {
    setPending(true);
    try {
      await api(taskPath, { method: "DELETE" });
      card.remove();
      await loadTasks();
    } catch (error) {
      message.textContent = error.message;
    } finally {
      setPending(false);
    }
  };

  card.append(heading, details, metadata, statusSelect, deleteButton);
  return card;
}

function renderBoard(tasks) {
  const columns = statuses.map((status) => {
    const column = document.createElement("section");
    column.className = "column";
    const heading = document.createElement("h2");
    heading.textContent = status.replace("_", " ");
    column.append(heading);
    for (const task of tasks) {
      if (task.status === status) {
        column.append(createTaskCard(task));
      }
    }
    return column;
  });
  byId("board").replaceChildren(...columns);
}

let latestLoad = 0;
async function loadTasks() {
  const loadId = ++latestLoad;
  const tasks = await api(tasksPath);
  if (loadId !== latestLoad) return;

  renderBoard(tasks);
  message.textContent = `${tasks.length} tasks loaded`;
}

byId("load").onclick = async () => {
  try {
    await loadTasks();
  } catch (error) {
    message.textContent = error.message;
  }
};

const form = byId("add");
const addButton = form.querySelector("button");
form.onsubmit = async (event) => {
  event.preventDefault();
  if (addButton.disabled) return;

  const data = Object.fromEntries(new FormData(form));
  data.status = "TODO";
  if (!data.dueDate) data.dueDate = null;

  addButton.disabled = true;
  try {
    await api(tasksPath, { method: "POST", body: JSON.stringify(data) });
    form.reset();
    await loadTasks();
  } catch (error) {
    message.textContent = error.message;
  } finally {
    addButton.disabled = false;
  }
};
