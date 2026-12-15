export function tap(ms = 12) {
  try { if (navigator.vibrate) navigator.vibrate(ms) } catch (e) { /* ignore */ }
}

export function buzz(pattern) {
  try { if (navigator.vibrate) navigator.vibrate(pattern) } catch (e) { /* ignore */ }
}
