// Speaker picker in the admin video form (templates/admin/speaker-picker.html).
// The admin types part of a name, chooses a speaker profile from the list, and it is added as a "chip"
// with a hidden input name="speakerIds". All profiles are already in the page, so nothing is fetched.
document.addEventListener('DOMContentLoaded', () => {
    document.querySelectorAll('[data-speaker-picker]').forEach(picker => {
        const input = picker.querySelector('.speaker-picker-input');
        const list = picker.querySelector('.speaker-options');
        const chips = picker.querySelector('.speaker-chips');
        if (!input || !list || !chips) {
            return; // no profiles yet
        }
        const empty = list.querySelector('.speaker-options-empty');
        const options = [...list.querySelectorAll('.speaker-option')];
        let activeIndex = -1;

        function chosenIds() {
            return new Set([...chips.querySelectorAll('input[name="speakerIds"]')].map(field => field.value));
        }

        // The options that are shown right now (match the text and are not chosen yet)
        function visibleOptions() {
            return options.filter(option => !option.hidden);
        }

        function open() {
            list.hidden = false;
            input.setAttribute('aria-expanded', 'true');
        }

        function close() {
            list.hidden = true;
            input.setAttribute('aria-expanded', 'false');
            setActive(-1);
        }

        function setActive(index) {
            const shown = visibleOptions();
            options.forEach(option => option.classList.remove('is-active'));
            activeIndex = index;
            if (index >= 0 && index < shown.length) {
                shown[index].classList.add('is-active');
                shown[index].scrollIntoView({block: 'nearest'});
            }
        }

        function filter() {
            const text = input.value.trim().toLowerCase();
            const chosen = chosenIds();
            let count = 0;
            options.forEach(option => {
                const matches = option.dataset.name.toLowerCase().includes(text);
                option.hidden = !matches || chosen.has(option.dataset.id);
                if (!option.hidden) {
                    count++;
                }
            });
            empty.hidden = count > 0;
            setActive(-1);
            open();
        }

        function choose(option) {
            const chip = document.createElement('li');
            chip.className = 'speaker-chip';
            chip.dataset.id = option.dataset.id;

            const label = document.createElement('span');
            label.textContent = option.dataset.label;

            const hidden = document.createElement('input');
            hidden.type = 'hidden';
            hidden.name = 'speakerIds';
            hidden.value = option.dataset.id;

            const remove = document.createElement('button');
            remove.type = 'button';
            remove.className = 'speaker-chip-remove';
            remove.setAttribute('aria-label', 'Fjern ' + option.dataset.name);
            remove.textContent = '×';

            chip.append(label, hidden, remove);
            chips.append(chip);

            input.value = '';
            close();
            input.focus();
        }

        input.addEventListener('input', filter);
        input.addEventListener('focus', filter);

        input.addEventListener('keydown', event => {
            const shown = visibleOptions();
            if (event.key === 'ArrowDown') {
                event.preventDefault();
                if (list.hidden) {
                    filter();
                }
                if (shown.length) {
                    setActive((activeIndex + 1) % shown.length);
                }
            } else if (event.key === 'ArrowUp' && shown.length) {
                event.preventDefault();
                setActive(activeIndex <= 0 ? shown.length - 1 : activeIndex - 1);
            } else if (event.key === 'Enter') {
                // Enter chooses a speaker; it must never send the whole video form
                event.preventDefault();
                const option = activeIndex >= 0 ? shown[activeIndex] : (shown.length === 1 ? shown[0] : null);
                if (option && !list.hidden) {
                    choose(option);
                }
            } else if (event.key === 'Escape' && !list.hidden) {
                event.preventDefault();
                close();
            }
        });

        // mousedown (not click), so the choice happens before the field loses focus
        list.addEventListener('mousedown', event => {
            const option = event.target.closest('.speaker-option');
            if (option) {
                event.preventDefault();
                choose(option);
            }
        });

        chips.addEventListener('click', event => {
            const remove = event.target.closest('.speaker-chip-remove');
            if (remove) {
                remove.closest('.speaker-chip').remove();
                input.focus();
            }
        });

        document.addEventListener('click', event => {
            if (!picker.contains(event.target)) {
                close();
            }
        });
    });
});
