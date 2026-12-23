export default {
    // Written by prerender.mjs
    apart: [/^shots\//],
    // Kept from the first visit, beside the pages, the script and the styles. The rest is kept once seen
    core: [/^fonts\/(noto_sans|anton_regular|jetbrains_mono)-0\.woff2$/, /^(favicon|app_icon|icon-192)\.png$/, /^speed-lines\.svg$/, /^texts\/en\.json$/, /^recorded\/index\.json$/],
    // Data asked from the network first, given from the cache offline
    data: ['https://api.github.com/', 'https://raw.githubusercontent.com/'],
    // Pictures whose address has no extension
    pictures: ['https://avatars.githubusercontent.com/'],
};
