// demo.mjs FIXTURES [SITE] : makes the exported site work on an address the app's server does not accept (CORS).
// The recorded answers of that server are copied into the site and given to the page; what was not recorded is a 503,
// so the app asks GitHub instead. Everything else stays live.
import { copyFileSync, existsSync, mkdirSync, readdirSync, readFileSync, writeFileSync } from 'node:fs';
import path from 'node:path';

const [fixtures, site = path.join(import.meta.dirname, '.kobweb/site')] = process.argv.slice(2);
const HOST = 'https://api.github-store.org';
const answers = {};
mkdirSync(path.join(site, 'recorded'), { recursive: true });
for (const file of readdirSync(fixtures).filter((name) => name.endsWith('.json'))) {
    const { url, status } = JSON.parse(readFileSync(path.join(fixtures, file), 'utf8'));
    const body = path.join(fixtures, file.replace('.json', ''));
    if (!url.startsWith(HOST) || status !== 200 || !existsSync(body)) continue;
    answers[url] = path.basename(body);
    copyFileSync(body, path.join(site, 'recorded', `${answers[url]}.json`));
}
writeFileSync(path.join(site, 'recorded', 'index.json'), JSON.stringify(answers));

const base = /^\s*basePath:\s*"?([^"\s]*)/m.exec(readFileSync(path.join(import.meta.dirname, '.kobweb/conf.yaml'), 'utf8'))?.[1] ?? '';
const root = `/${base}/recorded`.replace('//', '/');
const hook = `<script>(() => {
const real = window.fetch;
let index;
window.fetch = async (input, init) => {
    const url = new URL(input.url ?? input, location.href);
    if (url.origin !== '${HOST}') return real(input, init);
    const file = (await (index ??= real('${root}/index.json').then((r) => r.json())))[url.href];
    return file && (init?.method ?? 'GET') === 'GET' ? real('${root}/' + file + '.json') : new Response('', { status: 503 });
};
})();</script>`;
for (const page of readdirSync(site, { recursive: true }).filter((name) => name.endsWith('.html'))) {
    const file = path.join(site, page);
    const html = readFileSync(file, 'utf8');
    if (!html.includes("'/recorded") && !html.includes(root)) writeFileSync(file, html.replace(/<head>/, (head) => head + hook));
}
console.log(`${Object.keys(answers).length} answers`);
