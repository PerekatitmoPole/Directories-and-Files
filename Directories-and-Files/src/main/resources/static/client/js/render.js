function escapeHtml(value) {
    return String(value)
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;");
}

function formatDateTime(value) {
    if (!value) {
        return "-";
    }

    return new Date(value).toLocaleString("ru-RU");
}

export function ensureMessageBlock(toolbarElement) {
    let messageElement = document.getElementById("message");

    if (!messageElement) {
        messageElement = document.createElement("div");
        messageElement.id = "message";
        messageElement.className = "muted";
        messageElement.style.marginBottom = "16px";
        toolbarElement.insertAdjacentElement("afterend", messageElement);
    }

    return messageElement;
}

export function ensureEntriesSection(tableElement) {
    let section = document.getElementById("entriesSection");
    if (section) {
        return {
            section,
            pathLabel: document.getElementById("selectedSnapshotPath"),
            tbody: document.getElementById("entriesBody")
        };
    }

    section = document.createElement("section");
    section.id = "entriesSection";
    section.style.marginTop = "32px";

    const title = document.createElement("h2");
    title.textContent = "Содержимое";
    title.style.marginBottom = "8px";

    const pathLabel = document.createElement("div");
    pathLabel.id = "selectedSnapshotPath";
    pathLabel.className = "muted";
    pathLabel.style.marginBottom = "12px";
    pathLabel.textContent = "Директория не выбрана";

    const entriesTable = document.createElement("table");
    entriesTable.innerHTML = `
        <thead>
            <tr>
                <th>Тип</th>
                <th>Имя</th>
                <th>Полный путь</th>
                <th>Размер</th>
            </tr>
        </thead>
        <tbody id="entriesBody">
            <tr>
                <td colspan="4" class="muted">Выберите содержимое директории кнопкой "Файлы"</td>
            </tr>
        </tbody>
    `;

    section.appendChild(title);
    section.appendChild(pathLabel);
    section.appendChild(entriesTable);

    tableElement.insertAdjacentElement("afterend", section);

    return {
        section,
        pathLabel,
        tbody: entriesTable.querySelector("#entriesBody")
    };
}

export function showMessage(messageElement, text, isError = false) {
    messageElement.textContent = text;
    messageElement.className = isError ? "error-text" : "success-text";
    messageElement.style.color = isError ? "#b42318" : "#027a48";
}

export function clearMessage(messageElement) {
    messageElement.textContent = "";
    messageElement.className = "muted";
    messageElement.style.color = "#777";
}

export function renderSnapshots(tbody, snapshots, onOpenEntries, onDelete) {
    if (!snapshots || snapshots.length === 0) {
        tbody.innerHTML = `
            <tr>
                <td colspan="6" class="muted">Пока данных нет</td>
            </tr>
        `;
        return;
    }

    tbody.innerHTML = snapshots.map(snapshot => `
        <tr>
            <td>${formatDateTime(snapshot.createdAt)}</td>
            <td>${escapeHtml(snapshot.directoryPath)}</td>
            <td>${snapshot.directoriesCount}</td>
            <td>${snapshot.filesCount}</td>
            <td>${snapshot.totalFilesSize}</td>
            <td>
                <button type="button" data-action="entries" data-id="${snapshot.id}" data-path="${encodeURIComponent(snapshot.directoryPath)}">
                    Файлы
                </button>
                <button type="button" data-action="delete" data-id="${snapshot.id}">
                    Удалить
                </button>
            </td>
        </tr>
    `).join("");

    tbody.querySelectorAll('[data-action="entries"]').forEach(button => {
        button.addEventListener("click", () => {
            onOpenEntries(button.dataset.id, decodeURIComponent(button.dataset.path));
        });
    });

    tbody.querySelectorAll('[data-action="delete"]').forEach(button => {
        button.addEventListener("click", () => {
            onDelete(button.dataset.id);
        });
    });
}

export function renderEntries(tbody, pathLabel, path, entries) {
    pathLabel.textContent = path || "Папка не была выбрана";

    if (!entries || entries.length === 0) {
        tbody.innerHTML = `
            <tr>
                <td colspan="4" class="muted">Элементов нет</td>
            </tr>
        `;
        return;
    }

    tbody.innerHTML = entries.map(entry => `
        <tr>
            <td>${entry.entryType}</td>
            <td>${escapeHtml(entry.entryName)}</td>
            <td>${escapeHtml(entry.fullPath)}</td>
            <td>${entry.sizeBytes == null ? "-" : entry.sizeBytes}</td>
        </tr>
    `).join("");
}
