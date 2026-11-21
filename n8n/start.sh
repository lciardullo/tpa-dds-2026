#!/bin/sh
set -eu
umask 077
node /bootstrap/prepare-workflow.cjs
n8n import:workflow --input=/tmp/discord-workflow.json
rm /tmp/discord-workflow.json
n8n publish:workflow --id=PlmmfGxlBSwpQJ6x
exec n8n start
