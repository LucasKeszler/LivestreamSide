// Search field in the header (fragments/header.html), on every page.
// While the user types, suggestions are shown under the field. The server renders them
// (GET /search?suggest&q=..., fragments/search-suggestions.html), so this file only fetches and inserts them.
// Enter (or the button) opens the page with all results. Without JavaScript the form still works.
document.addEventListener('DOMContentLoaded', () => {
    const form = document.querySelector('.header-search');
    const input = document.getElementById('header-search-input');
    const box = document.getElementById('search-suggestions');

    // On the search page: changing the year filter shows the results at once
    const yearSelect = document.querySelector('.search-filter select');
    if (yearSelect) {
        yearSelect.addEventListener('change', () => yearSelect.form.submit());
    }

    if (!form || !input || !box) {
        return;
    }

    let timer;
    let controller;
    let activeIndex = -1;

    function options() {
        return [...box.querySelectorAll('.search-suggestion')];
    }

    function open() {
        box.hidden = false;
        input.setAttribute('aria-expanded', 'true');
    }

    function close() {
        box.hidden = true;
        input.setAttribute('aria-expanded', 'false');
        setActive(-1);
    }

    // Marks one suggestion as chosen with the arrow keys (shown with the same grey as hover)
    function setActive(index) {
        const all = options();
        all.forEach(option => option.classList.remove('is-active'));
        activeIndex = index;
        if (index >= 0 && index < all.length) {
            all[index].classList.add('is-active');
            all[index].scrollIntoView({block: 'nearest'});
        }
    }

    function update() {
        const query = input.value.trim();
        if (!query) {
            close();
            return;
        }

        // Only the newest search counts: stop the previous request if it is still running
        if (controller) {
            controller.abort();
        }
        controller = new AbortController();

        fetch(form.action + '?suggest&q=' + encodeURIComponent(query), {signal: controller.signal})
            .then(response => response.ok ? response.text() : Promise.reject(new Error('HTTP ' + response.status)))
            .then(html => {
                box.innerHTML = html;
                activeIndex = -1;
                open();
            })
            .catch(error => {
                if (error.name !== 'AbortError') {
                    console.warn('Search suggestions failed', error);
                }
            });
    }

    // Wait a moment after the last key press, so a fast typist does not trigger a search per letter
    input.addEventListener('input', () => {
        clearTimeout(timer);
        timer = setTimeout(update, 200);
    });

    // Show the suggestions again when coming back to a field that already has text
    input.addEventListener('focus', () => {
        if (input.value.trim() && box.innerHTML.trim()) {
            open();
        }
    });

    input.addEventListener('keydown', event => {
        const all = options();
        if (event.key === 'ArrowDown' && all.length) {
            event.preventDefault();
            if (box.hidden) {
                open();
            }
            setActive((activeIndex + 1) % all.length);
        } else if (event.key === 'ArrowUp' && all.length) {
            event.preventDefault();
            setActive(activeIndex <= 0 ? all.length - 1 : activeIndex - 1);
        } else if (event.key === 'Enter' && !box.hidden && activeIndex >= 0) {
            // A suggestion is chosen with the arrow keys: open it instead of the result page
            event.preventDefault();
            all[activeIndex].click();
        } else if (event.key === 'Escape' && !box.hidden) {
            // First Escape only closes the suggestions and keeps the text
            // (the browser would otherwise empty a search field); a second Escape empties it as usual
            event.preventDefault();
            close();
        }
    });

    // Close when clicking anywhere outside the search field
    document.addEventListener('click', event => {
        if (!form.contains(event.target)) {
            close();
        }
    });
});
