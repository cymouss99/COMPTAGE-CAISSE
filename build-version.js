// Génère un numéro croissant à chaque build Cloudflare Pages.
// Le nombre correspond au nombre de commits présents sur la branche de production.
const fs = require('node:fs');

async function main() {
  let page = 1;
  let total = 0;
  while (true) {
    const url = `https://api.github.com/repos/cymouss99/COMPTAGE-CAISSE/commits?sha=web-pwa&per_page=100&page=${page}`;
    const response = await fetch(url, {
      headers: { 'Accept': 'application/vnd.github+json', 'User-Agent': 'comptage-caisse-pages-build' }
    });
    if (!response.ok) throw new Error(`GitHub API: HTTP ${response.status}`);
    const commits = await response.json();
    if (!Array.isArray(commits)) throw new Error('Réponse GitHub invalide');
    total += commits.length;
    if (commits.length < 100) break;
    page += 1;
  }

  const version = `v.0.${total}`;
  const html = fs.readFileSync('index.html', 'utf8');
  if (!html.includes('<small id="appVersion">v.0</small>')) {
    throw new Error('Emplacement du numéro de version introuvable dans index.html');
  }
  fs.writeFileSync('index.html', html.replace('<small id="appVersion">v.0</small>', `<small id="appVersion">${version}</small>`));
  console.log(`Version de déploiement : ${version}`);
}

main().catch(error => {
  console.error(error);
  process.exit(1);
});
