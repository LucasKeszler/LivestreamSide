// Profile menu in the header (fragments/auth.html).
// The menu is a <details> element, so it opens and closes without JavaScript.
// This script only closes it on a click outside the menu or on Escape.
(function () {
    const menu = document.querySelector('.profile-menu');
    if (!menu) {
        return;
    }

    document.addEventListener('click', function (event) {
        if (menu.open && !menu.contains(event.target)) {
            menu.open = false;
        }
    });

    document.addEventListener('keydown', function (event) {
        if (event.key === 'Escape' && menu.open) {
            menu.open = false;
            menu.querySelector('summary').focus();
        }
    });
})();
