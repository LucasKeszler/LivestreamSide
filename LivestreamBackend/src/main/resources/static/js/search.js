// Live search: updates the result list while the user types, without reloading the page.
// The server renders the list (search.html, fragment "results"), so this file only fetches and swaps it.
// Without JavaScript the normal search form still works.
document.addEventListener('DOMContentLoaded', () => {
    const form = document.querySelector('.search-form');
    const input = document.getElementById('q');
    const yearSelect = document.getElementById('year');
    if (!form || !input) {
        return;
    }

    let timer;
    let controller;

    function update() {
        const params = new URLSearchParams();
        if (input.value.trim()) {
            params.set('q', input.value.trim());
        }
        if (yearSelect && yearSelect.value) {
            params.set('year', yearSelect.value);
        }

        // Only the newest search counts: stop the previous request if it is still running
        if (controller) {
            controller.abort();
        }
        controller = new AbortController();

        fetch(form.action + '?partial&' + params, {signal: controller.signal})
            .then(response => response.ok ? response.text() : Promise.reject(new Error('HTTP ' + response.status)))
            .then(html => {
                // Looked up every time, because the old list is replaced by the new one
                document.getElementById('search-results').outerHTML = html;
                // Keep the search in the address bar, so it can still be shared as a link
                const query = params.toString();
                history.replaceState(null, '', form.action + (query ? '?' + query : ''));
            })
            .catch(error => {
                if (error.name !== 'AbortError') {
                    console.warn('Live search failed', error);
                }
            });
    }

    // Wait a moment after the last key press, so a fast typist does not trigger a search per letter
    input.addEventListener('input', () => {
        clearTimeout(timer);
        timer = setTimeout(update, 200);
    });
    if (yearSelect) {
        yearSelect.addEventListener('change', update);
    }
});
