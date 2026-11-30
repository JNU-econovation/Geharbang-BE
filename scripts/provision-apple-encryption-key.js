// Create a stable encryption key without printing credentials or replacing existing keys.
const fs = require('node:fs');
const crypto = require('node:crypto');
const file = process.argv[2];
if (file !== '/Users/brains/guesthouse/jeju/.env') throw new Error('Unexpected configuration target');
const existing = fs.readFileSync(file, 'utf8');
const matches = existing.match(/^APPLE_TOKEN_ENCRYPTION_KEY=(.*)$/gm) || [];
if (matches.length > 1) throw new Error('Duplicate encryption keys; manual inspection required');
if (matches.length) {
  const value = matches[0].split('=').slice(1).join('=').trim().replace(/^(['"])(.*)\1$/, '$2');
  if (Buffer.from(value, 'base64').length !== 32) throw new Error('Existing encryption key is invalid; refusing replacement');
  console.log('Encryption key already configured; preserved');
} else {
  const key = crypto.randomBytes(32).toString('base64');
  fs.appendFileSync(file, `${existing.endsWith('\n') ? '' : '\n'}APPLE_TOKEN_ENCRYPTION_KEY=${key}\n`);
  console.log('Encryption key configured');
}
fs.chmodSync(file, 0o600);
