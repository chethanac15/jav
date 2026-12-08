(() => {
    const element = document.querySelector('#calendar');
    const rejected = document.querySelector('#show-rejected');
    const error = document.querySelector('#calendar-error');

    function showError(message) {
        error.textContent = message;
        error.hidden = false;
    }

    if (!window.FullCalendar) {
        showError('The calendar could not load. Check your connection and reload the page.');
        return;
    }

    function bookSlot(info) {
        const date = info.dateStr.slice(0, 10);
        const start = info.allDay ? element.dataset.open : info.dateStr.slice(11, 19);
        const [hours, minutes, seconds = 0] = start.split(':').map(Number);
        const endSeconds = hours * 3600 + minutes * 60 + seconds + Number(element.dataset.minutes) * 60;
        const end = [Math.floor(endSeconds / 3600), Math.floor(endSeconds / 60) % 60, endSeconds % 60]
            .map(part => String(part).padStart(2, '0')).join(':');
        if (end.slice(0, 5) > element.dataset.close.slice(0, 5)
                || new Date(date + 'T' + start) <= new Date()) {
            showError('Choose a future slot with enough time before the facility closes.');
            return;
        }
        const url = new URL(element.dataset.booking, window.location.origin);
        url.searchParams.set('bookingDate', date);
        url.searchParams.set('startTime', start);
        url.searchParams.set('endTime', end);
        window.location.assign(url);
    }

    const calendar = new FullCalendar.Calendar(element, {
        initialView: window.matchMedia('(max-width: 620px)').matches ? 'listWeek' : 'timeGridWeek',
        headerToolbar: { left: 'prev,next today', center: 'title', right: 'dayGridMonth,timeGridWeek,timeGridDay,listWeek' },
        buttonText: { dayGridMonth: 'Month', timeGridWeek: 'Week', timeGridDay: 'Day', listWeek: 'List' },
        height: 'auto',
        nowIndicator: true,
        allDaySlot: false,
        slotMinTime: element.dataset.open,
        slotMaxTime: element.dataset.close,
        dateClick: element.dataset.booking ? bookSlot : undefined,
        events(info, success, failure) {
            error.hidden = true;
            const url = new URL(element.dataset.events, window.location.origin);
            url.searchParams.set('start', info.startStr);
            url.searchParams.set('end', info.endStr);
            url.searchParams.set('rejected', rejected.checked);
            const headers = { Accept: 'application/json' };
            const token = document.querySelector('meta[name="csrf-token"]');
            const header = document.querySelector('meta[name="csrf-header"]');
            if (token && header) headers[header.content] = token.content;

            fetch(url, { headers, credentials: 'same-origin' })
                .then(response => {
                    if (!response.ok || response.redirected) throw new Error('Calendar request failed');
                    return response.json();
                })
                .then(success)
                .catch(cause => {
                    showError('Could not load bookings. Refresh the page or sign in again.');
                    failure(cause);
                });
        }
    });
    rejected.addEventListener('change', () => calendar.refetchEvents());
    calendar.render();
})();
