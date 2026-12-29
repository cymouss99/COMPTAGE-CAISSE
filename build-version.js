// Version officielle de référence de Comptage caisse.
const fs = require('node:fs');
const version = 'V.1.0';
const html = fs.readFileSync('index.html', 'utf8');
const updated = html.replace(/<small id="appVersion">[^<]*<\/small>/, `<small id="appVersion">${version}</small>`);
if (updated === html && !html.includes(`<small id="appVersion">${version}</small>`)) {
  throw new Error('Emplacement du numéro de version introuvable dans index.html');
}
fs.writeFileSync('index.html', updated);
console.log(`Version de déploiement : ${version}`);
