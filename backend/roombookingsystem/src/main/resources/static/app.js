document.addEventListener("DOMContentLoaded", () => {
    const message = document.getElementById("message");
    const tabs = document.querySelectorAll("[data-section]");
    const roomForm = document.getElementById("room-form");
    const bookingForm = document.getElementById("booking-form");
    const freeForm = document.getElementById("free-form");
    const filterForm = document.getElementById("filter-form");
    const clearFilter = document.getElementById("clear-filter");
    const roomRows = document.getElementById("room-rows");
    const freeRows = document.getElementById("free-rows");
    const bookingRows = document.getElementById("booking-rows");
    const freeSlotLabel = document.getElementById("free-slot");
    const bookingRoom = document.getElementById("booking-room");
    const filterRoom = document.getElementById("filter-room");

    let messageTimer;
    let roomRequest = 0;
    let bookingRequest = 0;
    let freeRequest = 0;
    let activeFilters = {};
    let lastSearch;

    function showMessage(text, type) {
        clearTimeout(messageTimer);
        message.dataset.type = type;
        message.textContent = text;
        messageTimer = setTimeout(() => {
            message.textContent = "";
        }, 4000);
    }

    function showSection(id) {
        for (const tab of tabs) {
            const active = tab.dataset.section === id;
            tab.setAttribute("aria-pressed", String(active));
            document.getElementById(tab.dataset.section).hidden = !active;
        }
    }

    function enableKeyboardTableScrolling() {
        for (const region of document.querySelectorAll(".table-scroll")) {
            const observer = new ResizeObserver(() => {
                // Add a tab stop only when the region can scroll horizontally.
                if (region.scrollWidth > region.clientWidth) {
                    region.tabIndex = 0;
                } else {
                    region.removeAttribute("tabindex");
                }
            });
            observer.observe(region);
            observer.observe(region.querySelector("table"));
        }
    }

    function setMinimumDates() {
        const today = new Date();
        const month = String(today.getMonth() + 1).padStart(2, "0");
        const day = String(today.getDate()).padStart(2, "0");
        const date = `${today.getFullYear()}-${month}-${day}`;
        for (const input of document.querySelectorAll('input[type="date"]')) {
            input.min = date;
        }
    }

    function renderEmptyRow(body, columns, text) {
        const row = body.insertRow();
        const cell = row.insertCell();
        cell.colSpan = columns;
        cell.className = "empty";
        cell.textContent = text;
    }

    function renderRow(body, values) {
        const row = body.insertRow();
        for (const value of values) {
            row.insertCell().textContent = value;
        }
        return row;
    }

    function rowAction(row, text, label, style, onClick) {
        const button = document.createElement("button");
        button.type = "button";
        button.textContent = text;
        button.setAttribute("aria-label", label);
        button.className = style;
        button.addEventListener("click", () => onClick(button));
        row.insertCell().append(button);
    }

    function fillRoomSelects(rooms) {
        for (const select of [bookingRoom, filterRoom]) {
            const selected = select.value;
            select.options.length = 1;
            for (const room of rooms) {
                const text = select === bookingRoom ? `${room.name} (${room.capacity})` : room.name;
                select.add(new Option(text, room.id));
            }
            select.value = selected;
            if (select.selectedIndex < 0) {
                select.selectedIndex = 0;
            }
        }
    }

    async function renderRooms() {
        const request = ++roomRequest;
        try {
            const rooms = await Api.getRooms();
            if (request !== roomRequest) return;

            roomRows.replaceChildren();
            fillRoomSelects(rooms);
            if (!rooms.length) renderEmptyRow(roomRows, 3, "No rooms yet.");
            for (const room of rooms) {
                const row = renderRow(roomRows, [room.name, room.capacity]);
                rowAction(row, "Delete", `Delete ${room.name}`, "danger", (button) => removeRoom(room, button));
            }
        } catch (error) {
            if (request !== roomRequest) return;
            roomRows.replaceChildren();
            renderEmptyRow(roomRows, 3, "Could not load rooms.");
            throw error;
        }
    }

    async function renderBookings(filters = activeFilters) {
        const request = ++bookingRequest;
        activeFilters = filters;
        try {
            const bookings = await Api.getBookings(filters.roomId, filters.date);
            if (request !== bookingRequest) return false;

            bookingRows.replaceChildren();
            if (!bookings.length) renderEmptyRow(bookingRows, 6, "No bookings found.");
            for (const booking of bookings) {
                const row = renderRow(bookingRows, [
                    booking.date, `${booking.startTime}–${booking.endTime}`, booking.roomName,
                    booking.bookedBy, booking.purpose || "—"
                ]);
                rowAction(row, "Cancel", `Cancel booking for ${booking.roomName} on ${booking.date} at ${booking.startTime}`,
                    "danger", (button) => cancelBooking(booking, button));
            }
            return true;
        } catch (error) {
            if (request !== bookingRequest) return false;
            bookingRows.replaceChildren();
            renderEmptyRow(bookingRows, 6, "Could not load bookings.");
            throw error;
        }
    }

    function prefillBooking(room, slot) {
        if (!Array.from(bookingRoom.options).some((option) => option.value === String(room.id))) {
            bookingRoom.add(new Option(`${room.name} (${room.capacity})`, room.id));
        }
        bookingRoom.value = String(room.id);
        bookingForm.elements.date.value = slot.date;
        bookingForm.elements.startTime.value = slot.startTime;
        bookingForm.elements.endTime.value = slot.endTime;
        showSection("book-room");
        bookingForm.elements.bookedBy.focus();
    }

    function renderFreeRooms(rooms) {
        freeRows.replaceChildren();
        if (!rooms.length) renderEmptyRow(freeRows, 3, "No free rooms for this time.");
        for (const room of rooms) {
            const row = renderRow(freeRows, [room.name, room.capacity]);
            const slot = lastSearch;
            rowAction(row, "Book", `Book ${room.name}`, "secondary", () => prefillBooking(room, slot));
        }
    }

    async function searchFreeRooms(slot) {
        const request = ++freeRequest;
        lastSearch = slot;
        try {
            const rooms = await Api.findFreeRooms(slot.date, slot.startTime, slot.endTime, slot.minCapacity);
            if (request !== freeRequest) return false;

            freeSlotLabel.textContent = `${slot.date} · ${slot.startTime}–${slot.endTime}`;
            freeSlotLabel.hidden = false;
            renderFreeRooms(rooms);
            return true;
        } catch (error) {
            if (request !== freeRequest) return false;
            lastSearch = undefined;
            freeSlotLabel.hidden = true;
            freeRows.replaceChildren();
            renderEmptyRow(freeRows, 3, "Could not load availability.");
            throw error;
        }
    }

    async function refreshFreeRooms() {
        if (lastSearch) {
            await searchFreeRooms(lastSearch);
        }
    }

    async function runAction(button, action) {
        if (button.disabled) return;
        button.disabled = true;
        try {
            await action();
        } catch (error) {
            showMessage(error.message, "error");
        } finally {
            button.disabled = false;
        }
    }

    function validateForm(form) {
        for (const field of form.querySelectorAll("input, select")) {
            let error;
            if (field.name === "capacity" && !field.validity.valid) {
                error = "Capacity must be a whole number between 1 and 500.";
            } else if (field.name === "minCapacity" && !field.validity.valid) {
                error = "Minimum capacity must be a positive whole number.";
            } else if (field.validity.valueMissing || field.validity.badInput) {
                const messages = {
                    name: "Room name must not be empty.",
                    bookedBy: "Booked by must not be empty.",
                    roomId: "Choose a room.",
                    date: "Date must be a valid date in YYYY-MM-DD format.",
                    startTime: "Time must be in HH:mm format (24-hour).",
                    endTime: "Time must be in HH:mm format (24-hour)."
                };
                error = messages[field.name];
            }

            if (error) {
                showMessage(error, "error");
                field.focus();
                return false;
            }
        }

        return true;
    }

    function onSubmit(form, action) {
        // The server validates date/time rules, including times between picker steps.
        form.noValidate = true;
        const button = form.querySelector('button[type="submit"]');
        form.addEventListener("submit", (event) => {
            event.preventDefault();
            if (!button.disabled && validateForm(form)) {
                const values = Object.fromEntries(new FormData(form));
                void runAction(button, () => action(values));
            }
        });
    }

    async function addRoom(values) {
        const room = await Api.createRoom(values.name, Number(values.capacity));
        roomForm.reset();
        showMessage(`Room "${room.name}" added.`, "success");
        await Promise.all([renderRooms(), refreshFreeRooms()]);
    }

    async function removeRoom(room, button) {
        if (!confirm(`Delete room ${room.name}?`)) return;
        await runAction(button, async () => {
            await Api.deleteRoom(room.id);
            showMessage(`Room "${room.name}" deleted.`, "success");
            await renderRooms();
            if (String(room.id) === activeFilters.roomId) {
                await renderBookings({});
            }
            await refreshFreeRooms();
        });
    }

    async function bookRoom(values) {
        await Api.createBooking({ ...values, roomId: Number(values.roomId) });
        bookingForm.reset();
        showMessage("Booking created.", "success");
        await Promise.all([renderBookings(), refreshFreeRooms()]);
    }

    async function cancelBooking(booking, button) {
        if (!confirm(`Cancel booking for ${booking.roomName} on ${booking.date} at ${booking.startTime}?`)) return;
        await runAction(button, async () => {
            await Api.cancelBooking(booking.id);
            showMessage("Booking cancelled.", "success");
            await Promise.all([renderBookings(), refreshFreeRooms()]);
        });
    }

    for (const tab of tabs) {
        tab.addEventListener("click", () => showSection(tab.dataset.section));
    }

    onSubmit(roomForm, addRoom);
    onSubmit(bookingForm, bookRoom);
    onSubmit(freeForm, async (values) => {
        if (await searchFreeRooms(values)) showMessage("Search complete.", "success");
    });
    onSubmit(filterForm, async (values) => {
        if (await renderBookings(values)) showMessage("Filters applied.", "success");
    });
    clearFilter.addEventListener("click", () => runAction(clearFilter, async () => {
        filterForm.reset();
        if (await renderBookings({})) showMessage("Filters cleared.", "success");
    }));

    enableKeyboardTableScrolling();
    setMinimumDates();
    Promise.all([renderRooms(), renderBookings()]).catch((error) => showMessage(error.message, "error"));
});
