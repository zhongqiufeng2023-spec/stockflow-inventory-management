export async function upsert({ create, update, isAlreadyExists }) {
  try {
    await create();
    return false; // created
  } catch (e) {
    if (isAlreadyExists?.(e)) {
      await update();
      return true; // updated
    }
    throw e;
  }
}

export function defaultIsAlreadyExists(e) {
  const status = Number(e?.status || e?.code || 0);
  if (status === 409) return true;
  const msg = String(e?.message ?? '').toLowerCase();
  return msg.includes('already exists') || msg.includes('duplicate') || msg.includes('conflict');
}
