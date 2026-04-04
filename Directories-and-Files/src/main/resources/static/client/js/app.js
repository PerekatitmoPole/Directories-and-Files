import {
    getDirectories,
    createDirectorySnapshot,
    getDirectoryEntries,
    deleteDirectorySnapshot
} from "./api.js";
import {
    ensureMessageBlock,
    ensureEntriesSection,
    showMessage,
    clearMessage,
    renderSnapshots,
    renderEntries
} from "./render.js";

const pathInput = document.getElementById("directoryPath");
const createButton = document.querySelector(".toolbar button");
const toolbar = document.querySelector(".toolbar");
const mainTable = document.querySelector("table");
const snapshotsBody = document.querySelector("tbody");

const messageElement = ensureMessageBlock(toolbar);
const entriesSection = ensureEntriesSection(mainTable);

async function loadSnapshots() {
    const snapshots = await getDirectories();
    renderSnapshots(snapshotsBody, snapshots, handleOpenEntries, handleDeleteSnapshot);
}

async function handleCreateSnapshot() {
    clearMessage(messageElement);

    const path = pathInput.value.trim();
    if (!path) {
        showMessage(messageElement, "Введите путь к директории", true);
        return;
    }

    createButton.disabled = true;

    try {
        await createDirectorySnapshot(path);
        pathInput.value = "";
        showMessage(messageElement, "Snapshot успешно добавлен");
        await loadSnapshots();
    } catch (error) {
        showMessage(messageElement, error.message, true);
    } finally {
        createButton.disabled = false;
    }
}

async function handleOpenEntries(snapshotId, path) {
    clearMessage(messageElement);

    try {
        const entries = await getDirectoryEntries(snapshotId);
        renderEntries(entriesSection.tbody, entriesSection.pathLabel, path, entries);
    } catch (error) {
        showMessage(messageElement, error.message, true);
    }
}

async function handleDeleteSnapshot(snapshotId) {
    clearMessage(messageElement);

    if (!confirm("Удалить snapshot?")) {
        return;
    }

    try {
        await deleteDirectorySnapshot(snapshotId);
        renderEntries(
            entriesSection.tbody,
            entriesSection.pathLabel,
            "Snapshot не выбран",
            []
        );
        showMessage(messageElement, "Snapshot удален");
        await loadSnapshots();
    } catch (error) {
        showMessage(messageElement, error.message, true);
    }
}

createButton.addEventListener("click", handleCreateSnapshot);

pathInput.addEventListener("keydown", event => {
    if (event.key === "Enter") {
        handleCreateSnapshot();
    }
});

loadSnapshots().catch(error => {
    showMessage(messageElement, error.message, true);
});
