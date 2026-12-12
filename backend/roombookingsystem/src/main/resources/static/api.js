const Api = (() => {
    async function request(method, url, body) {
        const options = { method };
        if (body !== undefined) {
            options.headers = { "Content-Type": "application/json" };
            options.body = JSON.stringify(body);
        }

        let response;
        try {
            response = await fetch(url, options);
        } catch {
            throw new Error("Cannot reach the server.");
        }

        if (!response.ok) {
            const data = await response.json().catch(() => null);
            const message = data?.error?.message;
            throw new Error(typeof message === "string" && message
                ? message
                : `Something went wrong (HTTP ${response.status}).`);
        }

        return response.status === 204 ? null : await response.json();
    }

    function withQuery(path, values) {
        const params = new URLSearchParams();
        for (const [name, value] of Object.entries(values)) {
            if (value !== undefined && value !== null && value !== "") {
                params.set(name, value);
            }
        }
        const query = params.toString();
        return query ? `${path}?${query}` : path;
    }

    async function getRooms() {
        return request("GET", "/api/rooms");
    }

    async function createRoom(name, capacity) {
        return request("POST", "/api/rooms", { name, capacity });
    }

    async function deleteRoom(id) {
        return request("DELETE", `/api/rooms/${id}`);
    }

    async function findFreeRooms(date, startTime, endTime, minCapacity) {
        return request("GET", withQuery("/api/rooms/free", { date, startTime, endTime, minCapacity }));
    }

    async function getBookings(roomId, date) {
        return request("GET", withQuery("/api/bookings", { roomId, date }));
    }

    async function createBooking(booking) {
        return request("POST", "/api/bookings", booking);
    }

    async function cancelBooking(id) {
        return request("DELETE", `/api/bookings/${id}`);
    }

    return { getRooms, createRoom, deleteRoom, findFreeRooms, getBookings, createBooking, cancelBooking };
})();
