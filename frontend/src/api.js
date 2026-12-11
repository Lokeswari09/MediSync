const API_BASE = (import.meta.env?.VITE_API_BASE_URL ?? '').replace(/\/$/, '');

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
 return response.json();
}
export function filterRows(rows,query) {
 return rows.filter(row=>Object.values(row).some(value=>String(value??'').toLowerCase().includes(query.toLowerCase())));
}
