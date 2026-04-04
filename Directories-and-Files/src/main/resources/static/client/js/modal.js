export function openModal(modalElement, pathElement, path) {
    pathElement.textContent = decodeURIComponent(path);
    modalElement.classList.remove("hidden");
}

export function closeModal(modalElement) {
    modalElement.classList.add("hidden");
}

export function bindModalClose(modalElement, closeButton) {
    closeButton.addEventListener("click", () => closeModal(modalElement));

    modalElement.addEventListener("click", (event) => {
        if (event.target.classList.contains("modal-backdrop")) {
            closeModal(modalElement);
        }
    });

    document.addEventListener("keydown", (event) => {
        if (event.key === "Escape") {
            closeModal(modalElement);
        }
    });
}
