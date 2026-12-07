// Hover card for speaker names (inspired by the player cards on HLTV).
// When the mouse is over a speaker link (or it gets keyboard focus), a small card with picture, name,
// title and numbers is shown under the name. The server renders the card (GET /speakers/{id}?card,
// fragments/speaker-hovercard.html), so this file only fetches, caches and positions it.
// Without JavaScript the names are still plain links to the profile.
document.addEventListener('DOMContentLoaded', () => {
    const LINK_SELECTOR = '.speaker-link, .admin-speaker-link';
    const SHOW_DELAY = 300;
    const HIDE_DELAY = 150;

    // Touch screens have no hover: a tap should just open the profile
    if (!window.matchMedia('(hover: hover)').matches) {
        return;
    }

    const card = document.createElement('div');
    card.className = 'speaker-hovercard';
    card.setAttribute('role', 'tooltip');
    card.id = 'speaker-hovercard';
    card.hidden = true;
    document.body.appendChild(card);

    const cache = new Map();
    let currentLink = null;
    let showTimer;
    let hideTimer;

    function load(url) {
        if (!cache.has(url)) {
            const request = fetch(url + '?card', {headers: {'X-Requested-With': 'fetch'}})
                .then(response => response.ok ? response.text() : Promise.reject(response.status))
                .catch(error => {
                    cache.delete(url); // try again next time
                    throw error;
                });
            cache.set(url, request);
        }
        return cache.get(url);
    }

    function position(link) {
        const rect = link.getBoundingClientRect();
        const margin = 8;
        const width = card.offsetWidth;
        const height = card.offsetHeight;
        let left = rect.left + window.scrollX;
        left = Math.min(left, window.scrollX + document.documentElement.clientWidth - width - margin);
        left = Math.max(left, window.scrollX + margin);
        // Under the name, or above it if there is no room below
        let top = rect.bottom + window.scrollY + 6;
        if (rect.bottom + height + 6 > window.innerHeight && rect.top > height + 6) {
            top = rect.top + window.scrollY - height - 6;
        }
        card.style.left = left + 'px';
        card.style.top = top + 'px';
    }

    function show(link) {
        const url = link.getAttribute('href');
        load(url).then(html => {
            if (currentLink !== link) {
                return; // the mouse has already moved on
            }
            card.innerHTML = html;
            card.hidden = false;
            position(link);
            link.setAttribute('aria-describedby', card.id);
        }).catch(() => { /* no card – the link still works */ });
    }

    function hide() {
        card.hidden = true;
        if (currentLink) {
            currentLink.removeAttribute('aria-describedby');
        }
        currentLink = null;
    }

    function enter(link) {
        clearTimeout(hideTimer);
        if (currentLink === link) {
            return;
        }
        clearTimeout(showTimer);
        if (currentLink) {
            hide();
        }
        currentLink = link;
        showTimer = setTimeout(() => show(link), SHOW_DELAY);
    }

    function leave() {
        clearTimeout(showTimer);
        hideTimer = setTimeout(hide, HIDE_DELAY);
    }

    document.addEventListener('mouseover', event => {
        const link = event.target.closest(LINK_SELECTOR);
        if (link) {
            enter(link);
        } else if (card.contains(event.target)) {
            clearTimeout(hideTimer); // the mouse moved onto the card itself
        }
    });
    // Leaving the name or the card starts a short timer, so the mouse can move from the name onto the card
    document.addEventListener('mouseout', event => {
        const fromLink = event.target.closest(LINK_SELECTOR) === currentLink;
        if (!currentLink || !(fromLink || card.contains(event.target))) {
            return;
        }
        const to = event.relatedTarget;
        if (to && (card.contains(to) || currentLink.contains(to))) {
            return;
        }
        leave();
    });
    document.addEventListener('focusin', event => {
        const link = event.target.closest(LINK_SELECTOR);
        if (link) {
            enter(link);
        }
    });
    document.addEventListener('focusout', event => {
        if (event.target.closest(LINK_SELECTOR)) {
            leave();
        }
    });
    document.addEventListener('keydown', event => {
        if (event.key === 'Escape' && !card.hidden) {
            clearTimeout(showTimer);
            hide();
        }
    });
    // A click on the card opens the profile, like the name
    card.addEventListener('click', () => {
        if (currentLink) {
            window.location.href = currentLink.href;
        }
    });
    window.addEventListener('scroll', () => {
        if (!card.hidden && currentLink) {
            position(currentLink);
        }
    }, {passive: true});
});
