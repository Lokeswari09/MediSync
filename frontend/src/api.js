const API_BASE = (import.meta.env?.VITE_API_BASE_URL ?? '').replace(/\/$/, '');

/**
 * Builds the Basic auth token from UTF-8 credentials. Browser `btoa` only
 * accepts Latin-1, so multi-byte passwords would otherwise throw.
 */
export function basicAuthToken(username,password) {
 const bytes=new TextEncoder().encode(`${username}:${password}`);
 let binary='';
 for(const byte of bytes) binary+=String.fromCharCode(byte);
 return btoa(binary);
}

export async function request(auth,path,method='GET',body) {
 const response=await fetch(API_BASE+'/api/'+path,{method,headers:{Authorization:'Basic '+auth,'Content-Type':'application/json'},body:body===undefined?undefined:JSON.stringify(body)});
 if(!response.ok) {
  let message=`Request failed (${response.status})`;
  try {
   const payload=await response.json();
   if(payload?.message) message=`${payload.message} (${response.status})`;
  } catch {
   // Non-JSON error bodies fall back to the status-based message.
  }
  const error=new Error(message);
  error.status=response.status;
  throw error;
 }
 if(response.status===204) return null;
 const text=await response.text();
 if(!text) return null;
 try { return JSON.parse(text); }
 catch { return text; }
}
export function filterRows(rows,query) {
 const term=(query??'').toString().toLowerCase();
 return rows.filter(row=>Object.values(row).some(value=>String(value??'').toLowerCase().includes(term)));
}
