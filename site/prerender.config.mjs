const languages = ['en', 'ar', 'bn', 'es', 'fr', 'hi', 'it', 'ja', 'ko', 'pl', 'ru', 'tr', 'zh-CN', 'zh-TW'];

// As Platform.js.kt: the lists show the apps of the visitor's system
const agent = (system) => `Mozilla/5.0 (${system}) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/144.0.0.0 Safari/537.36`;
const phones = [{ name: 'android', test: 'Android|iPhone|iPad', agent: agent('Linux; Android 16; Pixel 9') }];
const computers = [
    { name: 'windows', test: 'Windows', agent: agent('Windows NT 10.0; Win64; x64') },
    { name: 'macos', test: 'Mac OS(?!.*Mobile)', agent: agent('Macintosh; Intel Mac OS X 10_15_7') },
    { name: 'linux', test: 'X11', agent: agent('X11; Linux x86_64') },
];

export default {
    pages: [
        { name: 'explore', address: '/', minimum: 1500 },
        { name: 'charts', address: '/charts', minimum: 1500 },
        { name: 'about', address: '/about', minimum: 80 },
    ],
    // As WindowSize.kt: the first whose query matches
    sizes: [
        { name: 'panes', query: '(min-width: 1296px)', width: 1440, height: 900, systems: computers },
        { name: 'desktop', query: '(min-width: 600.02px)', width: 1024, height: 900, systems: computers },
        { name: 'phone', width: 390, height: 844, systems: phones },
    ],
    languages,
    // The shots have the look of a first visit: null for a visitor who chose another. The language, as SiteTexts.kt
    language: `() => {
        const look = (localStorage.getItem('look') ?? 'manga|day|crimson').split('|');
        if (look.slice(0, 3).join() !== 'manga,day,crimson') return null;
        const known = ${JSON.stringify(languages)};
        const of = (tag) => {
            const parts = tag.replace('_', '-').split('-');
            if (parts[0] === 'zh') return parts.slice(1).some((p) => ['TW', 'HK', 'MO', 'Hant'].includes(p)) ? 'zh-TW' : 'zh-CN';
            return known.find((l) => l === parts[0]);
        };
        return look[3] ?? navigator.languages.map(of).find(Boolean) ?? 'en';
    }`,
    ahead: `(language) => ['/texts/' + language + '.json']`,
    fonts: ['/fonts/noto_sans-0.woff2', '/fonts/anton_regular-0.woff2'],
    // The grid of cards for the visitor's width, as StaggeredGrid.kt
    placed: `(shot) => shot.querySelectorAll('.staggered-grid').forEach((grid) => {
        const columns = grid.style.gridTemplateColumns.match(/repeat\\((\\d+)/)?.[1] ?? 1;
        const ends = Array(Number(columns)).fill(1);
        const heights = [...grid.children].map((card) => Math.ceil(card.getBoundingClientRect().height + 10));
        [...grid.children].forEach((card, index) => {
            const column = ends.indexOf(Math.min(...ends));
            card.style.gridArea = ends[column] + ' / ' + (column + 1) + ' / span ' + heights[index];
            ends[column] += heights[index];
        });
    })`,
    shown: [
        { files: ['index.html'], pick: `'explore'` },
        { files: ['charts.html'], pick: `'charts'` },
        { files: ['about.html'], pick: `'about'` },
    ],
};
