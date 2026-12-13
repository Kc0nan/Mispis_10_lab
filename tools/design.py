#!/usr/bin/env python3
"""Exports the initial domain model to editable PlantUML before Java generation."""
import json,re
from pathlib import Path
root=Path(__file__).resolve().parents[1]
model=json.loads((root/'model/domain.json').read_text())
p=['@startuml','skinparam classAttributeIconSize 0','skinparam shadowing false','title Первичная модель предметной области']
prefix={'public':'+','private':'-','protected':'#'}
for c in model['classes']:
    p.append(('abstract class ' if c['abstract'] else 'class ')+c['name']+' {')
    for f in c['fields']:
        definition=f.split(' = ')[0].split()
        access=prefix.get(definition[0],'~')
        definition=[v for v in definition if v not in ('public','private','protected','final','static')]
        p.append(f'  {access}{definition[-1]} : {" ".join(definition[:-1])}')
    p.append('  --')
    for m in c['methods']:
        sign=m['signature']; before,params=sign.split('(',1)
        parts=before.split()
        name=parts[-1]
        access=prefix.get(parts[0],'~')
        ret=[v for v in parts[:-1] if v not in ('public','private','protected','static')]
        p.append('  '+access+name+'('+params+(' : '+' '.join(ret) if ret else ''))
    p.append('}')
for c in model['classes']:
    if c['extends']: p.append(f'{c["extends"]} <|-- {c["name"]}')
for a,b,kind,left,right,label in model['relationships']:
    if a=='Main':continue
    arrow={'composition':'*--','aggregation':'o--','association':'--'}[kind]
    p.append(f'{a} "{left}" {arrow} "{right}" {b} : {label}')
p+=['@enduml','']
(root/'diagrams/class-design.puml').write_text('\n'.join(p))

# Compact overview drawn directly from the initial model. The .puml above retains every operation.
import html,shutil,subprocess
g=['digraph UML {','graph [bgcolor="white", rankdir=TB, pad=.3, nodesep=.55, ranksep=.9, splines=polyline, fontname="DejaVu Sans", fontsize=20, labelloc=t, label="Первичная модель предметной области"];','node [shape=plain,fontname="DejaVu Sans"];','edge [fontname="DejaVu Sans",fontsize=10,color="#475569",fontcolor="#334155",arrowsize=.8];']
def cell(s):
    return '<TR><TD ALIGN="LEFT">'+html.escape(s)+'</TD></TR>'
for c in model['classes']:
    title=('&lt;&lt;abstract&gt;&gt;<BR/>' if c['abstract'] else '')+'<B>'+c['name']+'</B>'
    fields=[]
    for f in c['fields']:
        parts=f.split(' = ')[0].split()
        access=prefix.get(parts[0],'~')
        parts=[v for v in parts if v not in ('public','private','protected','final','static')]
        fields.append(access+parts[-1]+': '+' '.join(parts[:-1]))
    methods=[]
    for m in c['methods']:
        sign=m['signature']; before,args=sign.split('(',1)
        name=before.split()[-1]
        if name.startswith(('get','is','find','require')) or name==c['name'] or before.startswith('private'):continue
        methods.append(prefix.get(before.split()[0],'~')+name+'(…)')
    rows=''.join(cell(x) for x in fields) or '<TR><TD> </TD></TR>'
    ops=''.join(cell(x) for x in methods)
    if ops: rows+='<HR/>'+ops
    g.append(f'{c["name"]} [label=<<TABLE BORDER="1" CELLBORDER="0" CELLSPACING="0" CELLPADDING="5" COLOR="#64748b"><TR><TD BGCOLOR="#dbeafe">{title}</TD></TR><HR/>{rows}</TABLE>>];')
    if c['extends']:g.append(f'{c["name"]} -> {c["extends"]} [arrowhead=empty,constraint=false];')
for a,b,kind,left,right,label in model['relationships']:
    if a=='Main':continue
    extra={"composition":"dir=both,arrowtail=diamond,arrowhead=none","aggregation":"dir=both,arrowtail=odiamond,arrowhead=none","association":"dir=none"}[kind]
    g.append(f'{a} -> {b} [{extra},taillabel="{left}",headlabel="{right}",label="{label}"];')
g+=['{rank=same; Faculty; Project; Course;}', '{rank=same; AdministrativeEmployee; ResearchAssociate;}', '}']
dot=root/'diagrams/class-design.dot'
dot.write_text('\n'.join(g)+'\n')
if shutil.which('dot'):
    subprocess.run(['dot','-Tsvg',str(dot),'-o',str(root/'diagrams/class-design.svg')],check=True)
