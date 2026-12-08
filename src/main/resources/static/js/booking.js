(() => {
    const form = document.querySelector('#booking-form');
    const suggestion = document.querySelector('#use-slot');

    if (suggestion) {
        suggestion.addEventListener('click', () => {
            form.elements.bookingDate.value = suggestion.dataset.date;
            form.elements.startTime.value = suggestion.dataset.start;
            form.elements.endTime.value = suggestion.dataset.end;
        });
        // A suggestion is calculated for the selected facility only.
        form.elements.facilityId.addEventListener('change', () => {
            suggestion.disabled = true;
        });
    }
})();
