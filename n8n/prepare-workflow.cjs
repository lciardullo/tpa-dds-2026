const fs = require('node:fs');

// Render the secret only inside the container, never in the versioned workflow.
const url = process.env.DISCORD_WEBHOOK_URL;
if (!url || !/^https:\/\/(?:discord\.com|discordapp\.com)\/api\/webhooks\/\d+\/[\w-]+$/.test(url)) {
  console.error('Configurar DISCORD_WEBHOOK_URL con un webhook de Discord valido en .env');
  process.exit(1);
}
const workflow = JSON.parse(fs.readFileSync('/bootstrap/n8nWebhook.json', 'utf8'));
workflow.nodes.find(node => node.name === 'HTTP Request').parameters.url = `${url}?wait=true`;
fs.writeFileSync('/tmp/discord-workflow.json', JSON.stringify(workflow), { mode: 0o600 });
