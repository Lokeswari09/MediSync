const KEY = 'medisync.auth';

/** Reads the stored Basic auth token, tolerating unavailable storage. */
export function readSession(storage) {
 try {
  return storage?.getItem(KEY) ?? '';
 } catch {
  return '';
 }
}

/** Stores the token for the current tab, or clears it when empty. */
export function writeSession(storage, token) {
 try {
  if (token) storage?.setItem(KEY, token);
  else storage?.removeItem(KEY);
 } catch {
  // Browsers can throw when storage is disabled; the app still works in-memory.
 }
}
