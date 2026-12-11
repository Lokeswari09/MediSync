import React,{useState,useEffect} from 'react';
import {createRoot} from 'react-dom/client';
import {modules} from './modules';
import {request,filterRows,basicAuthToken} from './api';
import {readSession,writeSession} from './session';
import {formatCell} from './format';
import './style.css';
function Login({onLogin}) {
 const [password,setPassword]=useState(''),[error,setError]=useState('');
 async function submit(e){e.preventDefault();try{const token=basicAuthToken('admin',password);await request(token,'session');onLogin(token);}catch(e){setError(e.message);}}
 return <main className="login"><form onSubmit={submit}><h1>MediSync</h1><p>Hospital administration workspace</p><label>Admin password<input type="password" required value={password} onChange={e=>setPassword(e.target.value)}/></label><button>Sign in</button><p role="alert">{error}</p></form></main>;
}
function Dashboard({auth,open}) {
 const [counts,setCounts]=useState({}),[error,setError]=useState(''),[loading,setLoading]=useState(true);
 useEffect(()=>{let active=true;setLoading(true);Promise.all(modules.map(async m=>[m.name,(await request(auth,m.path)).length])).then(data=>{if(active)setCounts(Object.fromEntries(data));}).catch(e=>{if(active)setError(e.message)}).finally(()=>{if(active)setLoading(false)});return()=>{active=false}},[auth]);
 return <><h1>Hospital overview</h1><p>Manage operational records from one workspace.</p><p role="alert">{error}</p>{loading?<p aria-live="polite">Loading overview…</p>:<div className="cards">{modules.map(m=><button className="tile" key={m.path} onClick={()=>open(m.path)}><span>{m.name} records</span><strong>{counts[m.name]??0}</strong></button>)}</div>}</>;
}
function Records({auth,module:m}) {
 const [rows,setRows]=useState([]),[query,setQuery]=useState(''),[draft,setDraft]=useState(null),[error,setError]=useState(''),[busy,setBusy]=useState(false),[loading,setLoading]=useState(true);
 async function load(){setLoading(true);setError('');try{setRows(await request(auth,m.path));}catch(e){setError(e.message);}finally{setLoading(false);}}
 useEffect(()=>{load()},[]);
 function create(){setDraft(Object.fromEntries(m.fields.map(f=>[f.name,f.options?.[0]??''])));}
 async function save(e){e.preventDefault();setBusy(true);setError('');try{const payload=Object.fromEntries(m.fields.map(f=>[f.name,f.numeric?Number(draft[f.name]):draft[f.name]]));await request(auth,m.path+(draft.id?'/'+draft.id:''),draft.id?'PUT':'POST',payload);setDraft(null);await load();}catch(e){setError(e.message)}finally{setBusy(false)}}
 const visible=filterRows(rows,query);
 return <><div className="heading"><h1>{m.name} management</h1><div className="actions"><button type="button" onClick={()=>setQuery('')} disabled={!query}>Clear search</button><button type="button" onClick={load} disabled={loading}>Refresh</button><button onClick={create}>Add record</button></div></div><p role="alert">{error}</p><input aria-label="Search records" placeholder="Search records" value={query} onChange={e=>setQuery(e.target.value)}/>{draft&&<form className="editor" onSubmit={save}><h2>{draft.id?'Edit':'New'} record</h2>{m.fields.map(f=><label key={f.name}>{f.name}{f.options?<select value={draft[f.name]} onChange={e=>setDraft({...draft,[f.name]:e.target.value})}>{f.options.map(o=><option key={o}>{o}</option>)}</select>:<input required={f.required} type={f.type} step={f.name==='amount'||f.name==='unitPrice'?'0.01':undefined} value={draft[f.name]??''} onChange={e=>setDraft({...draft,[f.name]:e.target.value})}/>}</label>)}<div><button disabled={busy}>Save</button> <button type="button" onClick={()=>setDraft(null)}>Cancel</button></div></form>}{loading?<p aria-live="polite">Loading records…</p>:<div className="tablewrap"><p className="rowcount">{visible.length} of {rows.length} records</p><table><thead><tr><th>ID</th>{m.fields.map(f=><th key={f.name}>{f.name}</th>)}<th>Action</th></tr></thead><tbody>{visible.map(row=><tr key={row.id}><td>{row.id}</td>{m.fields.map(f=><td key={f.name}>{formatCell(f,row[f.name])}</td>)}<td><button onClick={()=>setDraft(row)}>Edit</button></td></tr>)}</tbody></table>{!visible.length&&<p>No matching records.</p>}</div>}</>;
}
function App(){const [auth,setAuth]=useState(()=>readSession(sessionStorage)),[page,setPage]=useState('home');function login(token){writeSession(sessionStorage,token);setAuth(token);}if(!auth)return <Login onLogin={login}/>;return <div className="shell"><aside><h2>MediSync</h2><button onClick={()=>setPage('home')}>Overview</button>{modules.map(m=><button key={m.path} onClick={()=>setPage(m.path)}>{m.name}</button>)}<button onClick={()=>{writeSession(sessionStorage,'');setAuth('');setPage('home')}}>Sign out</button></aside><main>{page==='home'?<Dashboard auth={auth} open={setPage}/>:<Records key={page} auth={auth} module={modules.find(m=>m.path===page)}/>}</main></div>}
createRoot(document.getElementById('root')).render(<App/>);
