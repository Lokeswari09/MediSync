export async function request(auth,path,method='GET',body) {
 const response=await fetch('/api/'+path,{method,headers:{Authorization:'Basic '+auth,'Content-Type':'application/json'},body:body===undefined?undefined:JSON.stringify(body)});
 if(!response.ok) throw new Error(`Request failed (${response.status})`);
 return response.json();
}
export function filterRows(rows,query) {
 return rows.filter(row=>Object.values(row).some(value=>String(value??'').toLowerCase().includes(query.toLowerCase())));
}
