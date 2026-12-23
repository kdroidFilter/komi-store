// Kobweb reads this script as XML: no ampersand nor less-than sign in it
// Before the first paint: the look the visitor chose, written here by the app at each change
(() => {
    const root = document.documentElement;
    const [personality = 'manga', paper = 'day', accent = 'crimson', language] = (localStorage.getItem('look') ?? '').split('|').filter(Boolean);
    const dark = ['night', 'nord', 'dark', 'amoled'].includes(paper);
    Object.assign(root.dataset, { personality, paper, accent });
    root.classList.remove('silk-light', 'silk-dark');
    root.classList.add(dark ? 'silk-dark' : 'silk-light');
    if (language) root.lang = language;
})();
// Ktor looks for these on Node.js
window.process = { env: {}, release: {} };
