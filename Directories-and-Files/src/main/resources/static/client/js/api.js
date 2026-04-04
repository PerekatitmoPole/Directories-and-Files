const API_BASE = "/api/directories";

async function request(url, options = {}) {
    const response = await fetch(url, {
        headers: {
            "Content-Type": "application/json"
        },
        ...options
    });

    if (!response.ok) {
        let message = "Ошибка запроса";
        try {
            const body = await response.json();
            if (body.message) {
                message = body.message;
            }
        } catch (_) {
        }
        throw new Error(message);
    }

    if (response.status === 204) {
        return null;
    }

    return response.json();
}

export function getDirectories() {
    return request(API_BASE);
}

export function createDirectorySnapshot(path) {
    return request(API_BASE, {
        method: "POST",
        body: JSON.stringify({ path })
    });
}

export function getDirectoryEntries(id) {
    return request(`${API_BASE}/${id}/entries`);
}

export function deleteDirectorySnapshot(id) {
    return request(`${API_BASE}/${id}`, {
        method: "DELETE"
    });
}
