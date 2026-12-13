#!/usr/bin/env python3
"""Reverse engineer UML from the compiled Java classes using reflection."""
import json, subprocess, pathlib, shutil, html
root = pathlib.Path(__file__).resolve().parents[1]
model = json.loads((root / "model/domain.json").read_text())
build = root / "build"
diagrams = root / "diagrams"
names = [c["name"] for c in model["classes"]] + ["Main"]
raw = subprocess.check_output(["java","-cp",str(build),"ReverseEngineer",*names],text=True)
(diagrams/"class-members.tsv").write_text(raw)
data = {}
for row in raw.splitlines():
    k,n,*cols = row.split("\t")
    if k=="C": data[n]={"abstract":cols[0],"parent":cols[1],"fields":[],"methods":[]}
    else: data[n]["fields" if k=="F" else "methods"].append(cols)
p = ["@startuml","skinparam classAttributeIconSize 0","skinparam shadowing false","title Диаграмма классов — обратный инжиниринг"]
for n,d in data.items():
    p.append(("abstract class " if d["abstract"] else "class ")+n+" {")
    for f,t in d["fields"]: p.append(f"  {f} : {t}")
    p.append("  --")
    for m,t in d["methods"]: p.append("  "+m+(" : "+t if t else ""))
    p.append("}")
for n,d in data.items():
    if d["parent"]: p.append(f'{d["parent"]} <|-- {n}')
for a,b,kind,left,right,label in model["relationships"]:
    # Verify a corresponding actual field and target type before adding UML semantics.
    assert any(f.endswith(label) and b in t for f,t in data[a]["fields"]), (a,b,label)
    arrow={"composition":"*--","aggregation":"o--","association":"--"}[kind]
    p.append(f'{a} "{left}" {arrow} "{right}" {b} : {label}')
p += ["@enduml",""]
(diagrams/"class-reverse.puml").write_text("\n".join(p))
# Visual rendition uses Graphviz and the reflected signatures. UML multiplicities and
# whole-part semantics come from the model because Java's collection type alone cannot encode them.
g=['digraph UML {','graph [bgcolor="white", rankdir=TB, pad=0.25, nodesep=0.43, ranksep=0.78, splines=polyline, fontname="DejaVu Sans", fontsize=20, labelloc=t, label="Университетская информационная система — классы"];','node [shape=plain, fontname="DejaVu Sans"];','edge [fontname="DejaVu Sans",fontsize=10,color="#475569",fontcolor="#334155",arrowsize=0.8];']
def esc(s): return html.escape(s,quote=True)
for n,d in data.items():
    title = ("&lt;&lt;abstract&gt;&gt;<BR/>" if d["abstract"] else "")+"<B>"+n+"</B>"
    def compartment(items):
        return "".join('<TR><TD ALIGN="LEFT" BALIGN="LEFT">'+esc(x+(": "+t if t else ""))+'</TD></TR>' for x,t in items) or '<TR><TD> </TD></TR>'
    g.append(f'{n} [label=<<TABLE BORDER="1" CELLBORDER="0" CELLSPACING="0" CELLPADDING="5" COLOR="#64748b" BGCOLOR="#ffffff"><TR><TD BGCOLOR="#dbeafe">{title}</TD></TR><TR><TD><TABLE BORDER="0" CELLBORDER="0" CELLSPACING="0" CELLPADDING="2">{compartment(d["fields"])}</TABLE></TD></TR><HR/><TR><TD><TABLE BORDER="0" CELLBORDER="0" CELLSPACING="0" CELLPADDING="2">{compartment(d["methods"])}</TABLE></TD></TR></TABLE>>];')
for n,d in data.items():
    if d["parent"]: g.append(f'{n} -> {d["parent"]} [arrowhead=empty, constraint=false];')
for a,b,kind,left,right,label in model["relationships"]:
    extra = {"composition":"dir=both,arrowtail=diamond,arrowhead=none","aggregation":"dir=both,arrowtail=odiamond,arrowhead=none","association":"dir=none"}[kind]
    g.append(f'{a} -> {b} [{extra},taillabel="{left}",headlabel="{right}",label="{label}"];')
g+=['{rank=same; Faculty; Project; Course;}', '{rank=same; AdministrativeEmployee; ResearchAssociate;}', '}']
(diagrams/"class-reverse.dot").write_text("\n".join(g)+"\n")
if shutil.which("dot"):
    subprocess.run(["dot","-Tsvg",str(diagrams/"class-reverse.dot"),"-o",str(diagrams/"class-reverse.svg")],check=True)
print(f"Reverse engineered {len(data)} compiled classes; verified {len(model['relationships'])} associations.")
