// Small progressive enhancements — the app works fine without this file.

// Auto-hide the success notification after a few seconds.
document.querySelectorAll('[data-autohide]').forEach(function (banner) {
    setTimeout(function () {
        banner.classList.add('toast-hide');
        setTimeout(function () {
            banner.remove();
        }, 250);
    }, 3500);
});
