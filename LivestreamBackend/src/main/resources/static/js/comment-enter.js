// Comments under a video: Enter sends the comment (or reply), Shift+Enter makes a new line, like in a chat.
// Without JavaScript the "Kommentér"/"Svar" buttons still work.
(function () {
    document.addEventListener('keydown', function (event) {
        var field = event.target;
        if (event.key !== 'Enter' || event.shiftKey || event.isComposing
                || !field.matches || !field.matches('.comments textarea[name="text"]')) {
            return;
        }
        event.preventDefault();
        // Nothing to send: do nothing instead of showing an error
        if (field.value.trim() === '') {
            return;
        }
        // requestSubmit runs the same checks as clicking the button (e.g. maxlength)
        field.form.requestSubmit();
    });
})();
